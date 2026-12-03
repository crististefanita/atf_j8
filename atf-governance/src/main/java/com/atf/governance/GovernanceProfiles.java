package com.atf.governance;

import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.documentation.profiled.DocumentationParityRules;
import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.jvm.NamespaceOwnershipRules;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Project identities and budgets configure the shared mechanisms; no scanner is implemented here. */
public final class GovernanceProfiles {
    public static final atf.governance.documentation.links.DocumentationLocalLinks.Profile DOCUMENT_LINKS =
            atf.governance.documentation.links.DocumentationLocalLinks.Profile.references();
    public static final DocumentationParityRules.Profile EDITIONS = new DocumentationParityRules.Profile(true, true, true, true);
    public static final DiagramSupportRules.FlowProfile FLOW = new DiagramSupportRules.FlowProfile(
            Set.of("flowchart", "graph"), Set.of("LR"), 3, 2, 3, false);
    public static final DiagramSupportRules.SupportProfile SUPPORT = new DiagramSupportRules.SupportProfile(
            Pattern.compile("(?iu)^(?:Legend|Legend\u0103)(?=\\s|[\u2014\u2013:-]|$)"),
            Pattern.compile("(?iu)^(?:References|Referin\u021be)(?=\\s|[\u2014\u2013:-]|$)"),
            ConsumerGovernancePolicy.LEGEND_MINIMUM, ConsumerGovernancePolicy.LEGEND_MAXIMUM,
            ConsumerGovernancePolicy.LEGEND_CHARACTERS, true, true);
    public static final FeedbackTableRules.Profile FEEDBACK = new FeedbackTableRules.Profile(4, 0, 1, 2, 3,
            Pattern.compile("F-\\d{3}"), Pattern.compile("^\\|\\s*ID\\s*\\|\\s*(?:Priority|Prioritate)\\s*\\|\\s*(?:Owner|Responsabil)\\s*\\|.*"),
            List.of("P1", "P2", "P3"), Pattern.compile("https?://|ATF[-_ ]?J\\d+|ATF[_-]AI|Whist|main_mcp", Pattern.CASE_INSENSITIVE),
            Pattern.compile("(?im)^\\s*#{1,6}\\s+.*\\b(?:comparativ\\p{L}*|review|history|istoric\\p{L}*|completed|results|rezultate|accepted)\\b|scorecard|1\\s*[–-]\\s*100|/\\s*100"),
            Set.of("CLOSED", "DONE", "VERIFIED", "COMPLETED", "ÎNCHIS", "REZOLVAT", "FINALIZAT"),
            Pattern.compile("(?i)^(?:done|closed|completed|implemented|verified|rezolvat|închis|finalizat)\\b.*"),
            Pattern.compile(".*\\[[^]]+\\]\\((?![A-Za-z][A-Za-z0-9+.-]*:|[/\\\\])[^)]+\\).*"), 25,
            List.of("No active findings.", "Nu există constatări active."), true, true);
    public static final TechnologyOverviewRules.Profile TECHNOLOGY = new TechnologyOverviewRules.Profile(
            "<a id=\"technology-stack\"></a>", List.of("## Technology stack", "## Tehnologii folosite"),
            List.of("<summary>Technology stack — runtime, reporting and verification</summary>",
                    "<summary>Tehnologii folosite — execuție, raportare și verificare</summary>"),
            Set.of("Technology", "Tehnologie"), Set.of("allure"), 4, 0, 1, 2, 3);
    public static final TechnologyOverviewRules.Orientation ORIENTATION = new TechnologyOverviewRules.Orientation(
            List.of("## At a glance", "## Privire de ansamblu"), List.of("JUnit", "Playwright", "Selenium", "Extent"));

    public static final Set<String> DOCUMENT_EXCLUSIONS = Set.of(".git", "target", "current", "runs");
    public static final atf.governance.documentation.profiled.EditionLanguageRules.Profile LANGUAGE =
            new atf.governance.documentation.profiled.EditionLanguageRules.Profile(EDITIONS, Pattern.compile("[ăâîșțĂÂÎȘȚ]"),
                    Pattern.compile("^(?:#|\\||<|mvn )"), 120,
                    List.of(Pattern.compile("(?m)^\\x60{3}[^\n]*"), Pattern.compile("(?m)^mvn .+"), Pattern.compile("\\]\\(([^)]+)\\)")));

    public static atf.governance.ownership.LegacyImplementationRules.Profile legacy() {
        return atf.governance.ownership.LegacyImplementationRules.Profile.consumer(List.of(
                facade("BoundaryRules", "atf.governance.jvm.JavaSourceRules", "atf.governance.jvm.NamespaceOwnershipRules",
                        "atf.governance.jvm.JavaDeclarationSpacing"),
                facade("MavenRules", "atf.governance.maven.MavenPolicyRules"),
                facade("TechnologyRules", "atf.governance.documentation.profiled.TechnologyOverviewRules", "atf.governance.maven.MavenDependencyRules"),
                facade("GenericNamingRules", "atf.governance.documentation.profiled.TextIdentityRules"),
                facade("TranslationRules", "atf.governance.documentation.profiled.EditionLanguageRules", "atf.governance.evidence.CanonicalFiles"),
                facade("DocumentationRules", "atf.governance.markdown.MarkdownChecks", "atf.governance.documentation.profiled.DiagramSupportRules",
                        "atf.governance.documentation.links.DocumentationLocalLinks"),
                facade("documentation.TestingDocumentationRules", "atf.governance.documentation.profiled.TechnologyOverviewRules"),
                facade("GovernanceOwnershipRules", "atf.governance.evidence.CanonicalFiles"),
                facade("documentation.MarkdownAnchors", "atf.governance.documentation.links.MarkdownAnchorIndex"),
                facade("documentation.EditionParityRules", "atf.governance.documentation.profiled.DocumentationParityRules"),
                facade("documentation.FeedbackRules", "atf.governance.documentation.profiled.FeedbackTableRules"),
                facade("documentation.DiagramSupportRules", "atf.governance.documentation.profiled.DiagramSupportRules"),
                facade("evidence.EvidenceInputRules", "atf.governance.evidence.CanonicalFiles"),
                facade("evidence.HistoricalEvidenceRules", "atf.governance.evidence.GitPinnedFiles"),
                facade("evidence.ReportCatalogRules", "atf.governance.evidence.CanonicalFiles", "atf.governance.evidence.CohortRules"),
                facade("review.EvidenceFiles", "atf.governance.evidence.CanonicalFiles"),
                facade("review.PinnedSource", "atf.governance.evidence.GitPinnedFiles"),
                facade("review.DocumentationReceiptReview", "atf.governance.evidence.CanonicalFiles"),
                facade("review.ReleasePolicy", "atf.governance.evidence.CohortRules")));
    }

    private static atf.governance.ownership.LegacyImplementationRules.Facade facade(String relativeType, String... targets) {
        return new atf.governance.ownership.LegacyImplementationRules.Facade(
                java.nio.file.Path.of("atf-governance/src/main/java/com/atf/governance/" + relativeType.replace('.', '/') + ".java"),
                "com.atf.governance." + relativeType, Set.of(targets));
    }

    private GovernanceProfiles() { }

    public static List<NamespaceOwnershipRules.Rule> namespaces() {
        var rules = new ArrayList<NamespaceOwnershipRules.Rule>();
        rules.add(new NamespaceOwnershipRules.Rule("RUNNER-JUPITER", List.of("org.testng", "junit.framework", "org.junit"), Set.of(),
                List.of(allow("org.junit.jupiter", Set.of(), Set.of()), allow("org.junit.platform", Set.of(), Set.of()))));
        rules.add(new NamespaceOwnershipRules.Rule("RUNNER-OWNER", List.of("org.junit"), Set.of("main"),
                List.of(allow("org.junit.jupiter.api", Set.of("atf-junit"), Set.of("main")))));
        rules.add(new NamespaceOwnershipRules.Rule("GOVERNANCE-DEPENDENCY", List.of("com.atf.governance", "atf.governance"), Set.of(),
                List.of(allow("com.atf.governance", Set.of("atf-governance"), Set.of()), allow("atf.governance", Set.of("atf-governance"), Set.of()))));
        ConsumerGovernancePolicy.SDK_OWNERS.forEach((prefix, owner) -> rules.add(new NamespaceOwnershipRules.Rule(
                "SDK-OWNER:" + prefix, List.of(prefix), Set.of(), List.of(allow(prefix, Set.of(owner), Set.of())))));
        return List.copyOf(rules);
    }

    private static NamespaceOwnershipRules.Allowance allow(String prefix, Set<String> owners, Set<String> sets) {
        return new NamespaceOwnershipRules.Allowance(prefix, owners, sets);
    }
}
