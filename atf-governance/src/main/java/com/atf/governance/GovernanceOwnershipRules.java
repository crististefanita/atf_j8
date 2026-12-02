package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Physical owners complement Java import and Maven direction checks, including empty folders. */
public final class GovernanceOwnershipRules {
    private GovernanceOwnershipRules() { }

    public static boolean ownsType(String name) {
        return name.contains("Governance") || java.util.Set.of("ReviewContract", "ReviewInputs", "ExecutionInputs", "PinnedSource",
                "BundleReview", "EvidencePolicy", "EngineParity", "ParityPolicy", "QualityReview", "ReleasePolicy", "RenderingReview",
                "EvidenceFiles", "DocumentationReceiptReview", "GenericNamingRules", "MarkdownAnchors", "BoundaryRules", "MavenRules", "TechnologyRules", "JavaStructureRules", "DocumentationRules",
                "MarkdownStructureRules", "TranslationRules", "FeedbackRules", "EditionParityRules", "DiagramSupportRules",
                "EvidenceInputRules", "HistoricalEvidenceRules", "ReportCatalogRules").contains(name);
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        try (var modules = Files.list(root)) {
            for (Path module : modules.filter(Files::isDirectory).filter(path -> path.getFileName().toString().startsWith("atf-"))
                    .filter(path -> !path.getFileName().toString().equals("atf-governance")).toList()) {
                try (var paths = Files.walk(module)) {
                    for (Path path : paths.toList()) {
                        String relative = root.relativize(path).toString().replace('\\', '/');
                        if (relative.contains("/target/")) continue;
                        String name = path.getFileName().toString();
                        if (name.equals("governance") || name.equals("evidence-contract.json") || name.equals("reference-alignment.json"))
                            findings.add(new BoundaryRules.Finding("GOVERNANCE-OWNER", relative, "Governance file or folder outside its module",
                                    "Move policy data to atf-governance/contracts/<application>, helpers to src/main and annotated tests to src/test; remove empty legacy folders and update the selector and both editions. "
                                    + "Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
                    }
                }
            }
        }
        return List.copyOf(findings);
    }
}
