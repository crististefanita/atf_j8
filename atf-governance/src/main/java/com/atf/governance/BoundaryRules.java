package com.atf.governance;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceRules;
import atf.governance.jvm.NamespaceOwnershipRules;
import java.util.ArrayList;
import java.util.List;

/** Stable native diagnostics adapt shared source facts and project ownership data. */
public final class BoundaryRules {
    public record Finding(String rule, String path, String observed, String hint) {
        @Override public String toString() { return rule + " " + path + ": " + observed + " | Repair hint: " + hint; }
    }
    private BoundaryRules() { }

    public static List<Finding> inspect(String module, String path, String code) throws Exception {
        final JavaSourceFacts source;
        try { source = JavaSourceFacts.parse(code); }
        catch (IllegalArgumentException invalid) {
            return List.of(new Finding("JAVA-SYNTAX", path, invalid.getMessage(),
                    "Repair Java syntax before assessing package, runner or maintainability rules; a partial tree is not accepted source."));
        }
        return inspect(module, path, code, source);
    }

    public static List<Finding> inspect(String module, String path, String code, JavaSourceFacts source) {
        var findings = new ArrayList<Finding>();
        for (var imported : source.importFacts()) if (imported.onDemand())
            findings.add(new Finding("IMPORT-EXPLICIT", path, imported.qualifiedName() + " at line " + imported.line(),
                    "Name each imported type or static member explicitly so dependencies remain reviewable."));
        for (String duplicate : JavaSourceRules.duplicateImports(source)) findings.add(new Finding("IMPORT-DUPLICATE", path, duplicate,
                "Retain one explicit declaration per import; static and ordinary imports keep their distinct identities."));
        String namespace = source.packageName();
        String family = ConsumerGovernancePolicy.PACKAGE_PREFIX + module.substring("atf-".length());
        String portable = path.replace('\\', '/');
        int marker = portable.indexOf("/java/");
        String suffix = marker < 0 ? "" : portable.substring(marker + 6);
        String expected = marker < 0 ? namespace : suffix.lastIndexOf('/') < 0 ? "" : suffix.substring(0, suffix.lastIndexOf('/')).replace('/', '.');
        if (!JavaSourceRules.observe(source, expected, List.of()).packageMatches())
            findings.add(new Finding("PACKAGE-PATH", path, namespace,
                    "Align the Java package and source directory together; update imports, service descriptors and relative documentation links in the same change."));
        if (!(namespace.equals(family) || namespace.startsWith(family + '.')))
            findings.add(new Finding("PACKAGE-OWNER", path, namespace, "Move the source below " + family + " and update its relative path and imports together."));
        if (namespace.equals("atf.reporting") || namespace.startsWith("atf.reporting."))
            findings.add(new Finding("LIBRARY-SOURCE", path, "Reporting implementation was copied", "Consume the pinned JAR/POM in lib; keep only the ATF consumer adapter here."));
        findings.addAll(JavaStructureRules.inspect(source, path, code));
        for (var declaration : source.declarations()) if (!declaration.kind().equals("METHOD") && !module.equals("atf-governance")
                && GovernanceOwnershipRules.ownsType(declaration.name())) findings.add(new Finding("GOVERNANCE-OWNER", path, declaration.name(),
                        "Move governance types and controls into atf-governance. Owner: atf-governance. Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
        String sourceSet = portable.contains("/src/main/") ? "main" : "test";
        for (var match : NamespaceOwnershipRules.inspect(source, module, sourceSet, GovernanceProfiles.namespaces()))
            findings.add(namespaceFinding(path, match));
        if (!JavaSourceRules.forbiddenCharacters(source.literalMasked(), value -> "ăâîșțĂÂÎȘȚ".indexOf(value) >= 0).isEmpty())
            findings.add(new Finding("CODE-ENGLISH", path, "Romanian-specific characters in identifiers or comments",
                    "Write identifiers, comments and technical diagnostics in English. Localized product strings remain data; this bounded guard complements human language review."));
        return List.copyOf(findings);
    }

    private static Finding namespaceFinding(String path, NamespaceOwnershipRules.Finding match) {
        if (match.rule().startsWith("SDK-OWNER:")) return new Finding("SDK-OWNER", path,
                match.prefix() + " is owned by " + ConsumerGovernancePolicy.SDK_OWNERS.get(match.prefix()),
                "Keep vendor types inside their adapter; tests and pages use the neutral UI API. Renderer assets stay in the published Reporting JAR.");
        String hint = switch (match.rule()) {
            case "RUNNER-JUPITER" -> "Migrate the annotation, assertion order and native lifecycle to JUnit Jupiter; fully qualified names obey the same rule as imports.";
            case "RUNNER-OWNER" -> "Keep the Jupiter lifecycle API in atf-junit; engine and launcher types belong to component tests, including fully qualified references.";
            default -> "Keep local governance and shared engines in atf-governance in every scope. Owner: atf-governance. Recheck: " + ConsumerGovernancePolicy.RECHECK + ".";
        };
        return new Finding(match.rule(), path, match.reference() + " at line " + match.line(), hint);
    }
}
