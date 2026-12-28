package com.atf.governance.documentation;

import atf.governance.documentation.tables.EvidenceTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import com.atf.governance.ConsumerGovernancePolicy;
import com.atf.governance.review.selection.SelectionEvidenceRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Strategy owns test levels and proof matrices. The inventory owns the Shop selections. */
public final class TestingDocumentationRules {
    private static final String INVENTORY = "docs/testing/README.md";
    private static final String STRATEGY_FILE = "ATF_TestingStrategy.md";
    private static final String STRATEGY = "docs/testing/" + STRATEGY_FILE;
    private static final String RETIRED_GUIDE = "docs/testing/ATF_TestingGuide.md";
    private static final String LEVEL_ANCHOR = "choose-test-level";
    private static final Pattern LIFECYCLE_ADMISSION = Pattern.compile(
            "\\b(?:lifecycle schemas?|Schema de ciclu de viață) (.+?) (?:with|cere) `releaseStatus: RELEASED`");
    private static final Pattern SCHEMA_NUMBER = Pattern.compile("`([0-9]+)`");
    private static final EvidenceTableRules.Profile UI_PROOF = new EvidenceTableRules.Profile(
            List.of(List.of("Operation and source", "Component proof", "Existing E2E observation", "Owner"),
                    List.of("Operație și sursă", "Dovadă de componentă", "Observație E2E existentă", "Responsabil")),
            0, List.of(
                    new EvidenceTableRules.LinkColumn(1, path -> isTestSource(path, ConsumerGovernancePolicy.MODULES)),
                    new EvidenceTableRules.LinkColumn(2, path -> isTestSource(path, List.of("atf-shop")))),
            List.of(3));

    private TestingDocumentationRules() { }

    public static List<MarkdownChecks.Check> lifecycleAdmission(MarkdownSource results) {
        var schemas = results.visibleLines().stream().map(LIFECYCLE_ADMISSION::matcher).filter(Matcher::find)
                .map(statement -> SCHEMA_NUMBER.matcher(statement.group(1)).results().map(match -> match.group(1)).toList()).toList();
        var admitted = SelectionEvidenceRules.CURRENT_SCHEMAS.stream().map(String::valueOf).toList();
        boolean limits = results.visibleLines().stream().anyMatch(line -> line.contains("](Performance.md#qualification-limits)"));
        if (schemas.equals(List.of(admitted)) && limits) return List.of();
        return List.of(new MarkdownChecks.Check("DOC-LIFECYCLE-ADMISSION", 1,
                "Current lifecycle admission or qualification route is missing or stale",
                "List the admitted lifecycle schemas " + admitted + " with RELEASED invocations and link to Performance.md#qualification-limits."));
    }

    public static List<String> inspect(Map<String,String> documents) {
        var findings = new ArrayList<String>();
        for (String required : List.of(INVENTORY, STRATEGY, "docs/testing/Results.md"))
            if (!documents.containsKey(required)) findings.add("Restore " + required);
        if (documents.containsKey("docs/Testing.md")) findings.add("Remove the competing top-level strategy owner");
        if (documents.containsKey(RETIRED_GUIDE)) findings.add("Remove the competing guide " + RETIRED_GUIDE);
        for (String route : List.of("README.md", "docs/README.md")) {
            String target = route.equals("README.md") ? INVENTORY : "testing/README.md";
            route(findings, documents, route, target);
        }
        route(findings, documents, INVENTORY, STRATEGY_FILE);
        route(findings, documents, STRATEGY, "README.md");
        route(findings, documents, INVENTORY, STRATEGY_FILE + "#" + LEVEL_ANCHOR);
        route(findings, documents, INVENTORY, STRATEGY_FILE + "#ui-operation-proof");
        if (documents.containsKey(STRATEGY)) {
            String anchor = "<a id=\"" + LEVEL_ANCHOR + "\"></a>";
            long visibleAnchors = MarkdownSource.parse(documents.get(STRATEGY)).lines().stream()
                    .filter(line -> line.depth() == 0 && line.text().strip().equals(anchor)).count();
            if (visibleAnchors != 1) findings.add("Keep one visible " + LEVEL_ANCHOR + " anchor in " + STRATEGY);
        }
        String inventory = documents.getOrDefault(INVENTORY, "");
        route(findings, documents, INVENTORY, "Results.md");
        for (String required : List.of("Playwright", "Selenium", "UI_ONLY", "UI_API"))
            if (!inventory.contains(required)) findings.add("Explain the proof boundary of " + required);
        String results = documents.getOrDefault("docs/testing/Results.md", "");
        for (String required : List.of("PASS", "FAIL", "SKIP", "Extent", "GIVEN", "WHEN", "THEN", "RESULT"))
            if (!results.contains(required)) findings.add("Explain outcome or report stage " + required);
        for (var entry : documents.entrySet()) if (entry.getKey().startsWith("docs/testing/")
                && entry.getValue().matches("(?s).*\\b[0-9]+ (?:tests|de teste)\\b.*"))
            findings.add("Keep changing run counts in qualified evidence, not in " + entry.getKey());
        var result = new ArrayList<>(findings.stream().map(finding -> "DOC-TESTING-OWNER: Repair hint: " + finding
                + ". Keep strategy, evidence limits and result interpretation under docs/testing; commands remain collapsed. Owner: " + STRATEGY + ". Recheck: mvn -pl atf-governance -am verify.").toList());
        if (documents.containsKey(INVENTORY)) {
            var source = MarkdownSource.parse(inventory);
            result.addAll(evidenceDiagram(source));
            if (source.tables().stream().anyMatch(table -> UI_PROOF.headings().contains(table.rows().getFirst())))
                result.add("DOC-UI-PROOF-OWNER | Repair hint: keep the operation matrix in " + STRATEGY
                        + " and link to it from the inventory. Owner: " + INVENTORY
                        + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".");
        }
        return List.copyOf(result);
    }

    static List<String> evidenceDiagram(MarkdownSource inventory) {
        var diagram = inventory.blocks().stream()
                .filter(block -> block.closed() && block.language().equals("mermaid"))
                .findFirst().map(block -> MermaidGraph.parse(block.body()));
        if (diagram.isPresent() && followsEvidenceContract(diagram.get())) return List.of();

        return List.of("DOC-TEST-EVIDENCE-LANES | Repair hint: in the first inventory diagram, route UI_ONLY "
                + "to UI observations and UI_API to UI plus correlated browser exchanges. Compare both routes "
                + "before publishing one Extent verdict. Owner: " + INVENTORY
                + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".");
    }

    private static boolean followsEvidenceContract(MermaidGraph graph) {
        return destinations(graph, "Shop").equals(List.of("Mode"))
                && graph.edges().stream().filter(edge -> edge.from().equals("Mode")).toList().equals(List.of(
                        new MermaidGraph.Edge("Mode", "UiFacts", "UI_ONLY", "-->"),
                        new MermaidGraph.Edge("Mode", "ApiFacts", "UI_API", "-->")))
                && destinations(graph, "UiFacts").equals(List.of("Verdict"))
                && destinations(graph, "ApiFacts").equals(List.of("Verdict"))
                && destinations(graph, "Verdict").equals(List.of("Report"))
                && graph.edges().stream().filter(edge -> edge.to().equals("Report")).count() == 1;
    }

    private static List<String> destinations(MermaidGraph graph, String source) {
        return graph.edges().stream().filter(edge -> edge.from().equals(source))
                .map(MermaidGraph.Edge::to).toList();
    }

    private static void route(List<String> findings, Map<String,String> documents, String owner, String target) {
        var policy = new TechnologyOverviewRules.Route(target, null, "DOC-TESTING-OWNER", "Route " + owner + " to " + target,
                "Restore a visible local route outside examples, comments and disclosures.");
        TechnologyOverviewRules.routes(MarkdownSource.parse(documents.getOrDefault(owner, "")), List.of(policy))
                .forEach(check -> findings.add(check.observed()));
    }

    public static List<String> uiOperationProof(Path project, String strategy, Set<String> required) {
        return EvidenceTableRules.inspect(project, STRATEGY, MarkdownSource.parse(strategy), UI_PROOF, required).stream()
                .map(finding -> "DOC-UI-PROOF at " + STRATEGY + ":" + finding.line() + " | Repair hint: " + repair(finding)
                        + ". Owner: " + STRATEGY + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".").toList();
    }

    private static String repair(EvidenceTableRules.Finding finding) {
        String operations = String.join(", ", finding.keys());
        return switch (finding.kind()) {
            case MISSING_TABLE -> "Restore the visible UI proof matrix";
            case INVALID_SEPARATOR -> "Add a Markdown separator matching the proof matrix columns";
            case ROW_WIDTH -> "Match the operation, component, application and owner columns";
            case DUPLICATE_KEY -> "Remove the duplicate proof for " + operations;
            case MISSING_KEY -> "Document " + operations + " in the UI proof matrix";
            case SOURCE_LINK -> finding.column() == 1
                    ? "Link a component test source for " + operations
                    : "Link an existing Shop E2E test source for " + operations;
            case BLANK_FIELD -> "Name the owner for " + operations;
        };
    }

    private static boolean isTestSource(Path relative, List<String> owners) {
        return relative.getNameCount() > 4 && owners.contains(relative.getName(0).toString())
                && relative.subpath(1, 4).equals(Path.of("src", "test", "java"))
                && relative.getFileName().toString().endsWith(".java");
    }
}
