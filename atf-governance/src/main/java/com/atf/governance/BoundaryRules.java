package com.atf.governance;

import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.LiteralTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.Trees;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/** Structural source checks; literal examples never become SDK references. */
public final class BoundaryRules {
    public record Finding(String rule, String path, String observed, String hint) {
        @Override public String toString() { return rule + " " + path + ": " + observed + " | Repair hint: " + hint; }
    }
    private static final Map<String,String> SDK_OWNERS = Map.of(
            "com.microsoft.playwright", "atf-playwright", "org.openqa.selenium", "atf-selenium",
            "com.aventstack", "published Reporting library");
    private BoundaryRules() { }

    public static List<Finding> inspect(String module, String path, String code) throws Exception {
        var findings = new ArrayList<Finding>();
        char[] meaningful = code.toCharArray();
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("Governance requires JDK 21, not a JRE");
        var input = new SimpleJavaFileObject(URI.create("string:///Source.java"), javax.tools.JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) { return code; }
        };
        try (var manager = compiler.getStandardFileManager(null, null, java.nio.charset.StandardCharsets.UTF_8)) {
            var diagnostics = new javax.tools.DiagnosticCollector<javax.tools.JavaFileObject>();
            var task = (JavacTask)compiler.getTask(null, manager, diagnostics, List.of("-proc:none"), null, List.of(input));
            CompilationUnitTree unit = task.parse().iterator().next();
            for (var diagnostic : diagnostics.getDiagnostics())
                if (diagnostic.getKind() == javax.tools.Diagnostic.Kind.ERROR)
                    findings.add(new Finding("JAVA-SYNTAX", path, "line " + diagnostic.getLineNumber() + ": " + diagnostic.getMessage(java.util.Locale.ROOT),
                            "Repair Java syntax before assessing package, runner or maintainability rules; a partial tree is not accepted source."));
            if (!findings.isEmpty()) return List.copyOf(findings);
            var observed = new java.util.HashSet<String>();
            var positions = Trees.instance(task).getSourcePositions();
            for (var declaration : unit.getImports()) {
                String name = declaration.getQualifiedIdentifier().toString();
                if (name.endsWith(".*")) findings.add(new Finding("IMPORT-EXPLICIT", path, name,
                        "Name each imported type or static member explicitly so dependencies remain reviewable."));
                runnerReference(module, path, name, findings, observed, unit.getLineMap().getLineNumber(positions.getStartPosition(unit, declaration)));
            }
            String namespace = unit.getPackageName() == null ? "" : unit.getPackageName().toString();
            String family = "com.atf." + module.substring("atf-".length());
            String portablePath = path.replace('\\', '/');
            int sourceRoot = portablePath.indexOf("/java/");
            if (sourceRoot >= 0 && !portablePath.substring(sourceRoot + 6).equals(namespace.replace('.', '/') + '/'
                    + portablePath.substring(portablePath.lastIndexOf('/') + 1)))
                findings.add(new Finding("PACKAGE-PATH", path, namespace,
                        "Align the Java package and source directory together; update imports, service descriptors and relative documentation links in the same change."));
            if (!(namespace.equals(family) || namespace.startsWith(family + '.')))
                findings.add(new Finding("PACKAGE-OWNER", path, namespace,
                        "Move the source below " + family + " and update its relative path and imports together."));
            if (namespace.equals("atf.reporting") || namespace.startsWith("atf.reporting."))
                findings.add(new Finding("LIBRARY-SOURCE", path, "Reporting implementation was copied",
                        "Consume the pinned JAR/POM in lib; keep only the ATF consumer adapter here."));
            findings.addAll(JavaStructureRules.inspect(unit, positions, path, code));
            new TreeScanner<Void,Void>() {
                @Override public Void visitClass(com.sun.source.tree.ClassTree node, Void unused) {
                    if (!module.equals("atf-governance") && GovernanceOwnershipRules.ownsType(node.getSimpleName().toString()))
                        findings.add(new Finding("GOVERNANCE-OWNER", path, node.getSimpleName().toString(),
                                "Move the governance type and its annotated controls to atf-governance; changing only the package does not change its owner. Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
                    return super.visitClass(node, unused);
                }

                @Override public Void visitLiteral(LiteralTree node, Void unused) {
                    long first = positions.getStartPosition(unit, node), last = positions.getEndPosition(unit, node);
                    if (first >= 0 && last >= first && last <= meaningful.length)
                        java.util.Arrays.fill(meaningful, (int)first, (int)last, ' ');
                    return null;
                }

                @Override public Void visitMemberSelect(MemberSelectTree node, Void unused) {
                    String name = node.toString();
                    if (name.matches(".*\\.[A-Z][\\w$]*(?:\\..*)?")) runnerReference(module, path, name, findings, observed,
                            unit.getLineMap().getLineNumber(positions.getStartPosition(unit, node)));
                    SDK_OWNERS.forEach((sdk, owner) -> {
                        if ((name.equals(sdk) || name.startsWith(sdk + '.')) && !module.equals(owner) && observed.add(sdk))
                            findings.add(new Finding("SDK-OWNER", path, sdk + " is owned by " + owner,
                                    "Keep vendor types inside their adapter; tests and pages use the neutral UI API. Renderer assets stay in the published Reporting JAR."));
                    });
                    return super.visitMemberSelect(node, unused);
                }
            }.scan(unit, null);
        }
        if (new String(meaningful).matches("(?s).*[ăâîșțĂÂÎȘȚ].*"))
            findings.add(new Finding("CODE-ENGLISH", path, "Romanian-specific characters in identifiers or comments",
                    "Write identifiers, comments and technical diagnostics in English. Localized product strings remain data; this bounded guard complements human language review."));
        return List.copyOf(findings);
    }

    private static void runnerReference(String module, String path, String name, List<Finding> findings, java.util.Set<String> observed, long line) {
        if (name.startsWith("com.atf.governance.") && !module.equals("atf-governance") && observed.add("GOVERNANCE-DEPENDENCY"))
            findings.add(new Finding("GOVERNANCE-DEPENDENCY", path, name + " at line " + line,
                    "Move governance checks and helpers into atf-governance, not into application or reusable runtime modules. Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
        boolean jupiter = name.equals("org.junit.jupiter") || name.startsWith("org.junit.jupiter.");
        boolean platform = name.equals("org.junit.platform") || name.startsWith("org.junit.platform.");
        if ((name.startsWith("org.testng.") || name.startsWith("junit.framework.")
                || name.startsWith("org.junit.") && !jupiter && !platform) && observed.add("RUNNER-JUPITER"))
            findings.add(new Finding("RUNNER-JUPITER", path, name + " at line " + line,
                    "Migrate the annotation, assertion order and native lifecycle to JUnit Jupiter; fully qualified names obey the same rule as imports."));
        if (path.replace('\\', '/').contains("/src/main/") && name.startsWith("org.junit.")
                && !(module.equals("atf-junit") && name.startsWith("org.junit.jupiter.api.")) && observed.add("RUNNER-OWNER"))
            findings.add(new Finding("RUNNER-OWNER", path, name + " at line " + line,
                    "Keep the Jupiter lifecycle API in atf-junit; engine and launcher types belong to component tests, including fully qualified references."));
    }
}
