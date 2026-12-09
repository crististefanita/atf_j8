package com.atf.governance.application;

import com.atf.governance.ConsumerGovernancePolicy;
import com.atf.governance.GovernanceProfiles;
import com.atf.governance.BoundaryRules;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.NamespaceOwnershipRules;
import atf.governance.jvm.layers.JavaLayerRules;
import atf.governance.jvm.tests.ReviewedTestMethods;
import atf.governance.jvm.tests.ReviewedTestMethods.AnnotationUse;
import atf.governance.jvm.tests.ReviewedTestMethods.MethodDeclaration;
import atf.governance.jvm.tests.ReviewedTestMethods.Projection;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.lang.model.element.Modifier;

/** Qualifies Shop scenario identities, engine-neutral source and passive browser evidence. */
public final class ShopScenarioSources {
    static final String OWNER = "atf-shop";
    static final String MAIN_ROOT = OWNER + "/src/main/java";
    public static final String TEST_ROOT = OWNER + "/src/test/java";
    private static final String FIXTURE_BOOTSTRAP = MAIN_ROOT + "/com/atf/shop/service/ShopFixtureBootstrap.java";
    private static final List<NamespaceOwnershipRules.Rule> ACTIVE_HTTP = List.of(new NamespaceOwnershipRules.Rule(
            "BROWSER-PROVENANCE", List.of("com.atf.api.ApiClient", "java.net.http", "io.restassured"),
            Set.of("main", "test"), List.of()));
    private static final String JUPITER = "org.junit.jupiter.api.";
    private static final String TEST = JUPITER + "Test";
    private static final String DISABLED = JUPITER + "Disabled";
    private static final String DISPLAY_NAME = JUPITER + "DisplayName";
    private static final Set<String> SELECTABLE = Set.of(TEST, JUPITER + "TestFactory", JUPITER + "TestTemplate",
            JUPITER + "RepeatedTest", "org.junit.jupiter.params.ParameterizedTest");
    private static final Set<Tree.Kind> FORKS = Set.of(Tree.Kind.IF, Tree.Kind.SWITCH, Tree.Kind.SWITCH_EXPRESSION);
    private static final Set<String> UNSUPPORTED = Set.of(JUPITER + "Tag", JUPITER + "Tags", JUPITER + "Nested");
    private static final Set<String> KNOWN_ANNOTATIONS = knownAnnotations();

    private ShopScenarioSources() { }

    public static List<BoundaryRules.Finding> inspect(JavaLayerRules.Model model, Set<String> expected) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var observed = new TreeSet<String>();
        for (var entry : new TreeMap<>(model.facts()).entrySet()) {
            String path = entry.getKey();
            boolean main = path.startsWith(MAIN_ROOT + '/');
            inspectBrowserProvenance(path, entry.getValue(), main ? "main" : "test", findings);
            if (main) continue;
            var projection = ReviewedTestMethods.project(entry.getValue(), KNOWN_ANNOTATIONS);
            collect(path, projection, observed, findings);
            inspectNeutrality(path, projection, entry.getValue(), findings);
        }
        if (expected.isEmpty() || !observed.equals(expected)) {
            var difference = ReviewedTestMethods.compare(expected, observed);
            findings.add(identity(TEST_ROOT, "Expected nonempty exact selection. Missing: " + difference.removed()
                    + ". Extra: " + difference.unregistered()));
        }
        return List.copyOf(findings);
    }

    private static void inspectBrowserProvenance(String path, JavaSourceFacts facts, String sourceSet,
                                                 List<BoundaryRules.Finding> findings) {
        if (path.equals(FIXTURE_BOOTSTRAP) && facts.packageName().equals("com.atf.shop.service")) return;
        for (var finding : NamespaceOwnershipRules.inspect(facts, OWNER, sourceSet, ACTIVE_HTTP)) {
            findings.add(new BoundaryRules.Finding(finding.rule(), path, finding.reference() + " at line " + finding.line(),
                    "Use the same browser session's passive traffic for Shop scenario evidence. Keep direct fixture preparation in "
                            + FIXTURE_BOOTSTRAP + ". Owner: " + OWNER + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
        }
    }

    private static void collect(String path, Projection projection, Set<String> observed,
                                List<BoundaryRules.Finding> findings) {
        boolean concreteExecutable = false;
        for (var method : projection.methods()) {
            var owner = method.owner();
            if (!owner.topLevel()) continue;
            var selectors = method.annotations().stream().flatMap(annotation -> annotation.qualifiedName().stream())
                    .filter(SELECTABLE::contains).toList();
            if (selectors.isEmpty()) continue;
            concreteExecutable |= owner.concrete();
            String test = owner.qualifiedName() + '#' + method.name();
            boolean correctOwner = owner.concrete() && !disabled(owner.annotations())
                    && path.equals(TEST_ROOT + '/' + owner.qualifiedName().replace('.', '/') + ".java");
            if (!correctOwner || !selectors.equals(List.of(TEST)) || !validMethod(method)) {
                findings.add(identity(path, "Unqualified scenario " + test + " at line " + method.line()));
            } else if (!observed.add(test)) {
                findings.add(identity(path, "Repeated scenario " + test + " at line " + method.line()));
            }
        }
        if (!concreteExecutable) findings.add(identity(path, "No concrete executable declaration"));
    }

    private static boolean validMethod(MethodDeclaration method) {
        return method.hasBody() && method.parameterTypes().isEmpty() && method.returnType().equals("void")
                && !method.modifiers().contains(Modifier.PRIVATE) && !method.modifiers().contains(Modifier.STATIC)
                && !disabled(method.annotations()) && method.annotations().stream().anyMatch(annotation ->
                annotation.matches(DISPLAY_NAME) && annotation.arguments().size() == 1 && nonemptyTitle(annotation.arguments().getFirst()));
    }

    private static boolean nonemptyTitle(ExpressionTree argument) {
        ExpressionTree value = argument instanceof AssignmentTree named && named.getVariable().toString().equals("value")
                ? named.getExpression() : argument;
        return value instanceof LiteralTree literal && literal.getValue() instanceof String title && !title.isBlank();
    }

    private static boolean disabled(List<AnnotationUse> annotations) {
        return annotations.stream().anyMatch(annotation -> annotation.matches(DISABLED));
    }

    private static Set<String> knownAnnotations() {
        var names = new TreeSet<>(SELECTABLE);
        names.addAll(UNSUPPORTED);
        names.add(DISABLED);
        names.add(DISPLAY_NAME);
        return Set.copyOf(names);
    }

    private static void inspectNeutrality(String path, Projection projection, JavaSourceFacts facts,
                                          List<BoundaryRules.Finding> findings) {
        NamespaceOwnershipRules.inspect(facts, OWNER, "test", GovernanceProfiles.namespaces()).stream()
                .filter(finding -> finding.rule().startsWith("SDK-OWNER:"))
                .forEach(finding -> findings.add(neutrality(path, finding.reference() + " at line " + finding.line())));
        for (var annotation : projection.annotations()) {
            String name = annotation.qualifiedName().orElse("");
            if (UNSUPPORTED.contains(name))
                findings.add(neutrality(path, "Scenario source declares " + name + " at line " + annotation.line()));
        }
        new TreeScanner<Void, Void>() {
            @Override public Void scan(Tree tree, Void ignored) {
                if (tree != null && FORKS.contains(tree.getKind()))
                    findings.add(neutrality(path, "Scenario source branches with " + tree.getKind() + location(facts, tree)));
                return super.scan(tree, ignored);
            }
        }.scan(facts.tree(), null);
    }

    private static String location(JavaSourceFacts facts, Tree tree) {
        long start = facts.positions().getStartPosition(facts.tree(), tree);
        return " at line " + facts.tree().getLineMap().getLineNumber(start);
    }

    private static BoundaryRules.Finding identity(String path, String observed) {
        return new BoundaryRules.Finding("SCENARIO-IDENTITY", path, observed,
                "Keep one concrete source declaration for each contracted direct Jupiter @Test, with a nonempty business display name."
                        + " Owner: " + OWNER + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".");
    }

    private static BoundaryRules.Finding neutrality(String path, String observed) {
        return new BoundaryRules.Finding("SCENARIO-NEUTRAL", path, observed,
                "Keep engine selection in the UI provider and evidence policy in governance."
                        + " Owner: " + OWNER + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".");
    }
}
