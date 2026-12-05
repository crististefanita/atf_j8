package com.atf.governance;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.documentation.tables.EvidenceTableRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Native adapter: shared mechanics execute against explicitly owned local documentation policy. */
public final class DocumentationRules {
    static final String COMPACT_FLOW = "%%{init: {\"theme\":\"neutral\",\"themeVariables\":{\"fontSize\":\"15px\"},\"flowchart\":{\"curve\":\"linear\",\"nodeSpacing\":24,\"rankSpacing\":20,\"padding\":8}}}%%";
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|style|div|span|h[1-6])\\b|<[^>]*\\bstyle\\s*=");
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)", Pattern.CASE_INSENSITIVE);
    private static final java.util.Map<String, Path> RAG_TESTS = java.util.Map.of(
            "node --test pilot.test.mjs", Path.of("atf-rag/pilot/pilot.test.mjs"),
            "SourceRetrievalTest", Path.of("atf-rag/src/test/java/com/atf/rag/SourceRetrievalTest.java"),
            "EvidenceAdmissionTest", Path.of("atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java"),
            "ReviewCliTest", Path.of("atf-governance/src/test/java/com/atf/governance/review/ReviewCliTest.java"),
            "ProjectGovernanceTest", Path.of("atf-governance/src/test/java/com/atf/governance/ProjectGovernanceTest.java"));
    private static final List<List<String>> RAG_HEADINGS = List.of(
            List.of("Review need", "Native selector", "Test source"),
            List.of("Ce verifici", "Selector nativ", "Sursa testului"));

    private DocumentationRules() { }

    public static List<CanonicalFiles.Entry> maintainedInventory(Path root) throws IOException {
        return CanonicalFiles.inventory(root, GovernanceProfiles.DOCUMENT_EXCLUSIONS).stream()
                .filter(entry -> entry.escaped() || !entry.directory() && entry.relative().endsWith(".md"))
                .toList();
    }

    public static List<BoundaryRules.Finding> inspect(Path root, String relative, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var document = MarkdownSource.parse(text);
        append(findings, relative, MarkdownChecks.typedFences(document));
        append(findings, relative, MarkdownChecks.disclosures(document));
        append(findings, relative, MarkdownChecks.tables(document));
        if (relative.equals("docs/RAG.md")) append(findings, relative, ragSelection(root, relative, document));
        append(findings, relative, MarkdownChecks.presentation(document, PRESENTATION));
        append(findings, relative, MarkdownChecks.prose(document, ConsumerGovernancePolicy.PROSE_CHARACTERS));
        append(findings, relative, MarkdownChecks.collapsedCommands(document, MAVEN,
                Set.of("mermaid", "java", "javascript", "json", "xml")));
        var links = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationLocalLinks.validate(root.resolve(relative), root, document.visibleLines(), GovernanceProfiles.DOCUMENT_LINKS, links);
        for (var link : links) findings.add(new BoundaryRules.Finding(
                link.code().equals("DOC-README-ANCHOR") ? "DOC-ANCHOR" : "DOC-LINK", relative,
                "line " + link.line() + ": " + link.finding(), link.fix()));
        append(findings, relative, DiagramSupportRules.inspect(document, GovernanceProfiles.FLOW, GovernanceProfiles.SUPPORT));
        append(findings, relative, diagramBudgets(document, relative.equals("README.md") ? 18 : 24));
        return List.copyOf(findings);
    }

    private static List<MarkdownChecks.Check> ragSelection(Path root, String path, MarkdownSource source) {
        return RAG_TESTS.keySet().stream().sorted().flatMap(selector -> {
            var selected = new EvidenceTableRules.Profile(RAG_HEADINGS, 1,
                    List.of(new EvidenceTableRules.LinkColumn(2, RAG_TESTS.get(selector)::equals)), List.of(0));
            return EvidenceTableRules.inspect(root, path, source, selected, Set.of(selector)).stream();
        }).distinct().map(finding -> new MarkdownChecks.Check("DOC-RAG-SELECTION", finding.line(),
                "RAG selection table has " + finding.kind() + " for " + finding.keys(),
                "Keep one visible row for each native selector and link its defining test source.")).toList();
    }

    private static List<MarkdownChecks.Check> diagramBudgets(MarkdownSource source, int labelBudget) {
        var findings = new ArrayList<MarkdownChecks.Check>();
        for (var block : source.blocks()) {
            if (!block.language().equals("mermaid")) continue;
            var graph = MermaidGraph.parse(block.body());
            if (!GovernanceProfiles.FLOW.types().contains(graph.type())) continue;
            if (!usesCompactFlow(block.body())) findings.add(new MarkdownChecks.Check("DOC-DIAGRAM-STYLE", block.start(),
                    "Flowchart lacks the compact Mermaid profile or overrides it",
                    "Use the compact init shown in the authoring guide as the first line below the Mermaid fence."));
            if (graph.nodes().size() > 8) findings.add(new MarkdownChecks.Check("DOC-DIAGRAM-SIZE", block.start(),
                    "Flowchart exceeds eight named concepts", "Keep the main reading path visible; move secondary details to the owner table."));
            for (var node : MermaidGraph.quotedNodeLabels(block.body())) {
                if (node.label().codePointCount(0, node.label().length()) > labelBudget || node.label().toLowerCase(java.util.Locale.ROOT).contains("<br"))
                    findings.add(new MarkdownChecks.Check("DOC-DIAGRAM-LABEL", block.start() + node.line(),
                            "Oversized label for " + node.id(), "Use a single short concept and explain details in the legend."));
            }
            if (graph.edges().stream().anyMatch(edge -> !edge.label().isBlank() && (edge.label().length() < 2 || edge.label().length() > 16)))
                findings.add(new MarkdownChecks.Check("DOC-DIAGRAM-EDGE", block.start(), "Relationship label falls outside 2–16 characters",
                        "Name the relationship with a short verb; explain its limits in the legend."));
        }
        return List.copyOf(findings);
    }

    private static boolean usesCompactFlow(String body) {
        return body.lines().findFirst().orElse("").strip().equals(COMPACT_FLOW)
                && body.lines().filter(line -> line.stripLeading().startsWith("%%{")).count() == 1;
    }

    private static void append(List<BoundaryRules.Finding> findings, String path, List<MarkdownChecks.Check> checks) {
        for (var check : checks) findings.add(new BoundaryRules.Finding(check.code(), path,
                "line " + check.line() + ": " + check.observed(), check.hint()
                        + " Owner: " + path + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
    }

}
