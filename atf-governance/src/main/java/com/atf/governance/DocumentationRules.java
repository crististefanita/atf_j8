package com.atf.governance;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.documentation.tables.EvidenceTableRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import com.atf.governance.documentation.TestingDocumentationRules;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Native adapter: shared mechanics execute against explicitly owned local documentation policy. */
public final class DocumentationRules {
    public static final String COMPACT_FLOW = "%%{init: {\"theme\":\"neutral\",\"themeVariables\":{\"fontSize\":\"15px\"},\"flowchart\":{\"curve\":\"linear\",\"nodeSpacing\":24,\"rankSpacing\":20,\"padding\":8}}}%%";
    private static final Pattern READING_LINK = Pattern.compile("\\[([^\\]]+)\\]\\([^\\n)]+\\)");
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|style|div|span|h[1-6])\\b|<[^>]*\\bstyle\\s*=");
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)", Pattern.CASE_INSENSITIVE);
    private static final String UI_GUIDE = "atf-ui/README.md";
    private static final EvidenceTableRules.Profile UI_OPERATIONS = new EvidenceTableRules.Profile(
            List.of(List.of("Task", "UiActions", "When to use it"), List.of("Acțiune", "UiActions", "Când o folosești")),
            1, List.of(), List.of(0, 2));
    private static final Pattern UI_METHOD = Pattern.compile(
            "(?m)^    public\\h+(?:async\\h+|<[^>]+>\\h+)?[\\w.<>,?\\h]+?\\h+(\\w+)(?:<[^>]+>)?\\h*\\(");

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
        if (relative.equals(UI_GUIDE)) append(findings, relative, uiOperations(root, document));
        if (relative.equals("docs/RAG.md")) append(findings, relative, ragSelection(root, relative, document));
        if (relative.equals("docs/testing/Results.md")) append(findings, relative, TestingDocumentationRules.lifecycleAdmission(document));
        append(findings, relative, MarkdownChecks.presentation(document, PRESENTATION));
        append(findings, relative, compactProse(document));
        append(findings, relative, MarkdownChecks.collapsedCommands(document, MAVEN,
                Set.of("mermaid", "java", "javascript", "json", "xml")));
        var links = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationLocalLinks.validate(root.resolve(relative), root, document.visibleLines(), GovernanceProfiles.DOCUMENT_LINKS, links);
        for (var link : links) findings.add(new BoundaryRules.Finding(
                link.code().equals("DOC-README-ANCHOR") ? "DOC-ANCHOR" : "DOC-LINK", relative,
                "line " + link.line() + ": " + link.finding(), link.fix()));
        append(findings, relative, JavaDocumentationLinks.inspect(root, relative, document));
        append(findings, relative, DiagramSupportRules.inspect(document, GovernanceProfiles.FLOW, GovernanceProfiles.SUPPORT));
        append(findings, relative, diagramBudgets(document, relative.equals("README.md") ? 18 : 24));
        if (relative.equals("README.md")) append(findings, relative, openingFlow(document));
        return List.copyOf(findings);
    }

    private static List<MarkdownChecks.Check> compactProse(MarkdownSource source) {
        var lines = source.lines().stream().map(line -> new MarkdownSource.Line(line.number(),
                line.text().stripLeading().startsWith(">") ? "" : READING_LINK.matcher(line.text()).replaceAll("$1"),
                line.depth())).toList();
        return MarkdownChecks.prose(new MarkdownSource(lines, List.of(), List.of(), List.of()), ConsumerGovernancePolicy.PROSE_CHARACTERS).stream()
                .map(check -> new MarkdownChecks.Check(check.code(), check.line(), check.observed(),
                        "Keep one decision per paragraph. Use a table for comparisons, a list for steps, and a horizontal diagram with a legend for flow.")).toList();
    }

    private static List<MarkdownChecks.Check> uiOperations(Path root, MarkdownSource source) {
        String hint = "List each public page operation from UiActions once in the visible UI catalog.";
        Set<String> methods;
        try {
            methods = UI_METHOD.matcher(Files.readString(root.resolve("atf-ui/src/main/java/com/atf/ui/UiActions.java")))
                    .results().map(match -> match.group(1)).filter(method -> !Set.of("browserAvailable", "releaseBrowser").contains(method))
                    .collect(java.util.stream.Collectors.toUnmodifiableSet());
        } catch (IOException error) {
            methods = Set.of();
        }
        if (methods.isEmpty()) return List.of(new MarkdownChecks.Check("DOC-UI-OPERATIONS", 1,
                "Cannot read the public UiActions operation declarations", "Check the UiActions source path and declarations."));
        var findings = new ArrayList<MarkdownChecks.Check>();
        for (var finding : EvidenceTableRules.inspect(root, UI_GUIDE, source, UI_OPERATIONS, methods))
            findings.add(new MarkdownChecks.Check("DOC-UI-OPERATIONS", finding.line(), finding.kind() + " " + finding.keys(), hint));
        var methodCells = methods.stream().map(method -> "`" + method + "`").collect(java.util.stream.Collectors.toSet());
        for (var table : source.tables()) {
            if (!UI_OPERATIONS.headings().contains(table.rows().getFirst())) continue;
            for (int row = 2; row < table.rows().size(); row++) {
                var cells = table.rows().get(row);
                if (cells.size() == 3 && !methodCells.contains(cells.get(1)))
                    findings.add(new MarkdownChecks.Check("DOC-UI-OPERATIONS", table.start() + row,
                            "Unsupported or combined operation " + cells.get(1), hint));
            }
        }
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

    private static List<MarkdownChecks.Check> openingFlow(MarkdownSource source) {
        return source.blocks().stream().filter(block -> block.language().equals("mermaid")).findFirst()
                .filter(block -> {
                    var graph = MermaidGraph.parse(block.body());
                    return Set.of("flowchart", "graph").contains(graph.type())
                            && (graph.nodes().size() > 6 || hasSixStageWalk(graph));
                }).map(block -> List.of(new MarkdownChecks.Check("DOC-DIAGRAM-OVERVIEW", block.start(),
                        "Opening flow has more than six nodes or spans six stages",
                        "Keep one question and at most five left-to-right stages. Combine sibling details in the legend; split a second question into its own diagram.")))
                .orElseGet(List::of);
    }

    private static boolean hasSixStageWalk(MermaidGraph graph) {
        var destinations = graph.nodes();
        for (int link = 0; link < 5; link++) {
            var previous = destinations;
            destinations = graph.edges().stream().filter(edge -> previous.contains(edge.from()))
                    .map(MermaidGraph.Edge::to).collect(java.util.stream.Collectors.toUnmodifiableSet());
            if (destinations.isEmpty()) return false;
        }
        return true;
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
