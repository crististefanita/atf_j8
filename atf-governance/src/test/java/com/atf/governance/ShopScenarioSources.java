package com.atf.governance;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaTestDeclarations;
import atf.governance.jvm.NamespaceOwnershipRules;
import atf.governance.jvm.layers.JavaLayerRules;
import com.sun.source.tree.AnnotationTree;
import com.sun.source.tree.AssignmentTree;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import javax.lang.model.element.Modifier;

/** Qualifies Shop scenario identities, engine-neutral source and passive browser evidence. */
final class ShopScenarioSources {
    static final String OWNER = "atf-shop";
    static final String MAIN_ROOT = OWNER + "/src/main/java";
    static final String TEST_ROOT = OWNER + "/src/test/java";
    private static final String FIXTURE_BOOTSTRAP = MAIN_ROOT + "/com/atf/shop/service/ShopFixtureBootstrap.java";
    private static final List<NamespaceOwnershipRules.Rule> ACTIVE_HTTP = List.of(new NamespaceOwnershipRules.Rule(
            "BROWSER-PROVENANCE", List.of("com.atf.api.ApiClient", "java.net.http", "io.restassured"),
            Set.of("main", "test"), List.of()));
    private static final String JUPITER = "org.junit.jupiter.api.";
    private static final Set<String> SELECTABLE = Set.of(JUPITER + "Test", JUPITER + "TestFactory",
            JUPITER + "TestTemplate", JUPITER + "RepeatedTest", "org.junit.jupiter.params.ParameterizedTest");
    private static final JavaLayerRules.ExecutionProfile EXECUTION = new JavaLayerRules.ExecutionProfile(
            Set.of(), Set.of("Test", "TestFactory", "TestTemplate", "RepeatedTest", "ParameterizedTest"), "Nested");
    private static final Set<Tree.Kind> FORKS = Set.of(Tree.Kind.IF, Tree.Kind.SWITCH, Tree.Kind.SWITCH_EXPRESSION);
    private static final Set<String> UNSUPPORTED = Set.of(JUPITER + "Tag", JUPITER + "Tags", JUPITER + "Nested");

    private ShopScenarioSources() { }

    static List<BoundaryRules.Finding> inspect(JavaLayerRules.Model model, Set<String> expected) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var observed = new TreeSet<String>();
        for (var entry : new TreeMap<>(model.facts()).entrySet()) {
            String path = entry.getKey();
            boolean main = path.startsWith(MAIN_ROOT + '/');
            inspectBrowserProvenance(path, entry.getValue(), main ? "main" : "test", findings);
            if (main) continue;
            var unit = model.unit(path);
            if (!model.concreteExecutable(path, EXECUTION))
                findings.add(identity(path, "No concrete executable declaration"));
            for (var declaration : entry.getValue().tree().getTypeDecls())
                if (declaration instanceof ClassTree type) collect(path, unit, type, observed, findings);
            inspectNeutrality(path, unit, entry.getValue(), findings);
        }
        if (expected.isEmpty() || !observed.equals(expected)) {
            var missing = new TreeSet<>(expected);
            missing.removeAll(observed);
            var extra = new TreeSet<>(observed);
            extra.removeAll(expected);
            findings.add(identity(TEST_ROOT, "Expected nonempty exact selection. Missing: " + missing + ". Extra: " + extra));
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

    private static void collect(String path, JavaTestDeclarations.Unit unit, ClassTree type, Set<String> observed,
                                List<BoundaryRules.Finding> findings) {
        String owner = unit.packageName() + '.' + type.getSimpleName();
        for (Tree member : type.getMembers()) {
            if (!(member instanceof MethodTree method)) continue;
            var selectors = method.getModifiers().getAnnotations().stream().map(annotation -> qualify(unit, annotation))
                    .filter(SELECTABLE::contains).toList();
            if (selectors.isEmpty()) continue;
            String test = owner + '#' + method.getName();
            boolean correctOwner = path.equals(TEST_ROOT + '/' + owner.replace('.', '/') + ".java")
                    && unit.types().stream().anyMatch(declared -> declared.name().contentEquals(type.getSimpleName()) && declared.concrete())
                    && !disabled(unit, type.getModifiers().getAnnotations());
            if (!correctOwner || !selectors.equals(List.of(JUPITER + "Test")) || !validMethod(unit, method))
                findings.add(identity(path, "Unqualified scenario " + test));
            else if (!observed.add(test)) findings.add(identity(path, "Repeated scenario " + test));
        }
    }

    private static boolean validMethod(JavaTestDeclarations.Unit unit, MethodTree method) {
        var modifiers = method.getModifiers().getFlags();
        return method.getBody() != null && method.getParameters().isEmpty()
                && method.getReturnType() != null && method.getReturnType().toString().equals("void")
                && !modifiers.contains(Modifier.PRIVATE) && !modifiers.contains(Modifier.STATIC)
                && !disabled(unit, method.getModifiers().getAnnotations())
                && method.getModifiers().getAnnotations().stream().anyMatch(annotation ->
                qualify(unit, annotation).equals(JUPITER + "DisplayName") && annotation.getArguments().size() == 1
                        && nonemptyTitle(annotation.getArguments().getFirst()));
    }

    private static boolean nonemptyTitle(ExpressionTree argument) {
        ExpressionTree value = argument instanceof AssignmentTree named && named.getVariable().toString().equals("value")
                ? named.getExpression() : argument;
        return value instanceof LiteralTree literal && literal.getValue() instanceof String title && !title.isBlank();
    }

    private static boolean disabled(JavaTestDeclarations.Unit unit, List<? extends AnnotationTree> annotations) {
        return annotations.stream().anyMatch(annotation -> qualify(unit, annotation).equals(JUPITER + "Disabled"));
    }

    private static String qualify(JavaTestDeclarations.Unit unit, AnnotationTree annotation) {
        return unit.qualified(annotation.getAnnotationType().toString(), Map.of());
    }

    private static void inspectNeutrality(String path, JavaTestDeclarations.Unit unit, JavaSourceFacts facts,
                                          List<BoundaryRules.Finding> findings) {
        NamespaceOwnershipRules.inspect(facts, OWNER, "test", GovernanceProfiles.namespaces()).stream()
                .filter(finding -> finding.rule().startsWith("SDK-OWNER:"))
                .forEach(finding -> findings.add(neutrality(path, finding.reference() + " at line " + finding.line())));
        new TreeScanner<Void, Void>() {
            @Override public Void scan(Tree tree, Void ignored) {
                if (tree != null && FORKS.contains(tree.getKind()))
                    findings.add(neutrality(path, "Scenario source branches with " + tree.getKind() + location(facts, tree)));
                return super.scan(tree, ignored);
            }

            @Override public Void visitAnnotation(AnnotationTree annotation, Void ignored) {
                String name = qualify(unit, annotation);
                if (UNSUPPORTED.contains(name))
                    findings.add(neutrality(path, "Scenario source declares " + name + location(facts, annotation)));
                return super.visitAnnotation(annotation, ignored);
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
