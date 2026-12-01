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
            var task = (JavacTask)compiler.getTask(null, manager, null, List.of("-proc:none"), null, List.of(input));
            CompilationUnitTree unit = task.parse().iterator().next();
            for (var declaration : unit.getImports()) {
                String name = declaration.getQualifiedIdentifier().toString();
                if (name.endsWith(".*")) findings.add(new Finding("IMPORT-EXPLICIT", path, name,
                        "Name each imported type or static member explicitly so dependencies remain reviewable."));
                if (name.startsWith("org.testng.") || name.startsWith("org.junit.vintage.") || name.startsWith("org.junit.Test"))
                    findings.add(new Finding("RUNNER-JUPITER", path, name,
                            "Migrate the annotation, assertion order and native lifecycle to JUnit Jupiter."));
                if (path.replace('\\', '/').contains("/src/main/") && name.startsWith("org.junit.")
                        && !(module.equals("atf-junit") && name.startsWith("org.junit.jupiter.api.")))
                    findings.add(new Finding("RUNNER-OWNER", path, name,
                            "Keep the Jupiter lifecycle API in atf-junit; engine and launcher types belong to component tests."));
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
            var observed = new java.util.HashSet<String>();
            var positions = Trees.instance(task).getSourcePositions();
            new TreeScanner<Void,Void>() {
                @Override public Void visitLiteral(LiteralTree node, Void unused) {
                    long first = positions.getStartPosition(unit, node), last = positions.getEndPosition(unit, node);
                    if (first >= 0 && last >= first && last <= meaningful.length)
                        java.util.Arrays.fill(meaningful, (int)first, (int)last, ' ');
                    return null;
                }
                @Override public Void visitMemberSelect(MemberSelectTree node, Void unused) {
                    String name = node.toString();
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
}
