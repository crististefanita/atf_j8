package com.atf.governance;

import atf.governance.evidence.CanonicalFiles;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Physical owners complement Java import and Maven direction checks, including empty folders. */
public final class GovernanceOwnershipRules {
    private static final Pattern MODULES = Pattern.compile("atf-.*");
    private static final Set<String> OWNED_TYPES = Set.of("ReviewContract", "ReviewInputs", "ExecutionInputs", "PinnedSource",
                "BundleReview", "EvidencePolicy", "EngineParity", "ParityPolicy", "QualityReview", "ReleasePolicy", "RenderingReview",
                "EvidenceFiles", "DocumentationReceiptReview", "GenericNamingRules", "MarkdownAnchors", "BoundaryRules", "MavenRules", "TechnologyRules", "JavaStructureRules", "DocumentationRules",
                "MarkdownStructureRules", "TranslationRules", "FeedbackRules", "EditionParityRules", "DiagramSupportRules",
                "EvidenceInputRules", "HistoricalEvidenceRules", "ReportCatalogRules");

    private GovernanceOwnershipRules() { }

    public static boolean ownsType(String name) {
        return name.contains("Governance") || OWNED_TYPES.contains(name);
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws Exception {
        return CanonicalFiles.outsideOwners(root, MODULES, Set.of("atf-governance"), Set.of("target"),
                Set.of("governance", "evidence-contract.json", "reference-alignment.json")).stream().map(path ->
                new BoundaryRules.Finding("GOVERNANCE-OWNER", path, "Governance file or folder outside its module",
                        "Move policy data to atf-governance/contracts/<application>, helpers to src/main and annotated tests to src/test; remove empty legacy folders and update the selector and both editions. Owner: atf-governance. Recheck: " + ConsumerGovernancePolicy.RECHECK + ".")).toList();
    }
}
