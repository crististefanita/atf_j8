package com.atf.governance;

import atf.governance.jvm.JavaSourceFacts;
import java.util.ArrayList;
import java.util.List;

/** Structural source checks; literal examples never become SDK references. */
public final class BoundaryRules {
    public record Finding(String rule, String path, String observed, String hint) {
        @Override public String toString() { return rule + " " + path + ": " + observed + " | Repair hint: " + hint; }
    }
    private BoundaryRules() { }

    public static List<Finding> inspect(String module, String path, String code) throws Exception {
        var findings = new ArrayList<Finding>();
        final JavaSourceFacts source;
        try { source = JavaSourceFacts.parse(code); }
        catch (IllegalArgumentException invalid) {
            return List.of(new Finding("JAVA-SYNTAX", path, invalid.getMessage(),
                    "Repair Java syntax before assessing package, runner or maintainability rules; a partial tree is not accepted source."));
        }
        var observed = new java.util.HashSet<String>();
        for (String name : source.imports()) {
            long line = source.references().stream().filter(reference -> reference.name().equals(name))
                    .mapToLong(JavaSourceFacts.Reference::line).findFirst().orElse(1);
            if (name.endsWith(".*")) findings.add(new Finding("IMPORT-EXPLICIT", path, name + " at line " + line,
                    "Name each imported type or static member explicitly so dependencies remain reviewable."));
            runnerReference(module, path, name, findings, observed, line);
        }
        String namespace = source.packageName();
        String family = ConsumerGovernancePolicy.PACKAGE_PREFIX + module.substring("atf-".length());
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
        findings.addAll(JavaStructureRules.inspect(source, path, code));
        new com.sun.source.util.TreeScanner<Void,Void>() {
            @Override public Void visitClass(com.sun.source.tree.ClassTree node, Void unused) {
                if (!module.equals("atf-governance") && GovernanceOwnershipRules.ownsType(node.getSimpleName().toString()))
                    findings.add(new Finding("GOVERNANCE-OWNER", path, node.getSimpleName().toString(),
                            "Move governance types and controls into atf-governance. Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
                return super.visitClass(node, unused);
            }
        }.scan(source.tree(), null);
        for (var reference : source.references()) {
            String name = reference.name();
            if (name.matches(".*\\.[A-Z][\\w$]*(?:\\..*)?")) runnerReference(module, path, name, findings, observed, reference.line());
            ConsumerGovernancePolicy.SDK_OWNERS.forEach((sdk, owner) -> {
                if ((name.equals(sdk) || name.startsWith(sdk + '.')) && !module.equals(owner) && observed.add(sdk))
                    findings.add(new Finding("SDK-OWNER", path, sdk + " is owned by " + owner,
                            "Keep vendor types inside their adapter; tests and pages use the neutral UI API. Renderer assets stay in the published Reporting JAR."));
            });
        }
        if (source.literalMasked().matches("(?s).*[ăâîșțĂÂÎȘȚ].*"))
            findings.add(new Finding("CODE-ENGLISH", path, "Romanian-specific characters in identifiers or comments",
                    "Write identifiers, comments and technical diagnostics in English. Localized product strings remain data; this bounded guard complements human language review."));
        return List.copyOf(findings);
    }

    private static void runnerReference(String module, String path, String name, List<Finding> findings, java.util.Set<String> observed, long line) {
        if ((name.startsWith("com.atf.governance.") || name.startsWith("atf.governance."))
                && !module.equals("atf-governance") && observed.add("GOVERNANCE-DEPENDENCY"))
            findings.add(new Finding("GOVERNANCE-DEPENDENCY", path, name + " at line " + line,
                    "Keep local governance and shared engines in atf-governance in every scope. Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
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
