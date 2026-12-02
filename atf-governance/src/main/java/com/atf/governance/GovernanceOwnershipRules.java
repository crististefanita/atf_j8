package com.atf.governance;

import java.nio.file.Path;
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
        return atf.governance.evidence.CanonicalFiles.outsideOwners(root, java.util.regex.Pattern.compile("atf-.*"),
                java.util.Set.of("atf-governance"), java.util.Set.of("target"),
                java.util.Set.of("governance", "evidence-contract.json", "reference-alignment.json")).stream().map(path ->
                new BoundaryRules.Finding("GOVERNANCE-OWNER", path, "Governance file or folder outside its module",
                        "Move policy data to atf-governance/contracts/<application>, helpers to src/main and annotated tests to src/test; remove empty legacy folders and update the selector and both editions. Owner: atf-governance. Recheck: " + ConsumerGovernancePolicy.RECHECK + ".")).toList();
    }

    public static List<BoundaryRules.Finding> inspectLegacy(String path, String text, atf.governance.jvm.JavaSourceFacts facts) {
        return atf.governance.ownership.LegacyImplementationRules.inspect(Path.of(path), text, facts, GovernanceProfiles.legacy()).stream()
                .map(finding -> new BoundaryRules.Finding(finding.code(), finding.file().toString(), "line " + finding.line() + ": " + finding.observed(), finding.hint())).toList();
    }

}
