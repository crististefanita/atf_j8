package com.atf.governance;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
import com.atf.governance.documentation.DiagramSupportRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Native adapter: shared mechanics execute against explicitly owned local documentation policy. */
public final class DocumentationRules {
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|style|div|span|h[1-6])\\b|<[^>]*\\bstyle\\s*=");
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)", Pattern.CASE_INSENSITIVE);
    private DocumentationRules() { }

    public static List<BoundaryRules.Finding> inspect(Path root, String relative, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var document = MarkdownSource.parse(text);
        append(findings, relative, MarkdownChecks.typedFences(document));
        append(findings, relative, MarkdownChecks.disclosures(document));
        append(findings, relative, MarkdownChecks.tables(document));
        append(findings, relative, MarkdownChecks.presentation(document, PRESENTATION));
        append(findings, relative, MarkdownChecks.prose(document, ConsumerGovernancePolicy.PROSE_CHARACTERS));
        append(findings, relative, MarkdownChecks.collapsedCommands(document, MAVEN,
                Set.of("mermaid", "java", "javascript", "json", "xml")));
        var links = new ArrayList<DocumentationGovernanceSupport.Violation>();
        var linkLines = document.visibleLines().stream().map(line -> line.replace("![", "[")).toList();
        DocumentationLocalLinks.validate(root.resolve(relative), root, linkLines, links);
        for (var link : links) findings.add(new BoundaryRules.Finding(
                link.code().equals("DOC-README-ANCHOR") ? "DOC-ANCHOR" : "DOC-LINK", relative,
                "line " + link.line() + ": " + link.finding(), link.fix()));
        inspectDiagrams(relative, document, findings);
        return List.copyOf(findings);
    }

    private static void append(List<BoundaryRules.Finding> findings, String path, List<MarkdownChecks.Check> checks) {
        for (var check : checks) findings.add(new BoundaryRules.Finding(check.code(), path,
                "line " + check.line() + ": " + check.observed(), check.hint()));
    }

    private static void inspectDiagrams(String path, MarkdownSource document, List<BoundaryRules.Finding> findings) {
        for (var diagram : document.blocks().stream().filter(block -> block.language().equals("mermaid")).toList()) {
            var graph = MermaidGraph.parse(diagram.body());
            if (Set.of("flowchart", "graph").contains(graph.type())) {
                if (!graph.direction().equals("LR") || graph.directions().stream().anyMatch(value -> !value.equals("LR"))) add(findings, "DOC-DIRECTION", path, diagram.start(), "Non-LR flow",
                        "Use LR for the reading flow; explain exceptional directions at their owner.");
                if (graph.nodes().size() < 3) add(findings, "DOC-DIAGRAM-SIZE", path, diagram.start(), "Fewer than three named nodes",
                        "Show meaningful actors, decision and outcome; replace a trivial graph with a sentence when it explains no flow.");
                var participants = new HashSet<String>(); var relationships = new HashSet<String>();
                for (var edge : graph.edges()) {
                    participants.add(edge.from()); participants.add(edge.to()); relationships.add(edge.from() + "->" + edge.to());
                }
                if (relationships.size() < 2 || participants.size() < 3) add(findings, "DOC-DIAGRAM-RELATIONS", path, diagram.start(),
                        "Insufficient distinct relationships between three participants",
                        "Show two real relationships involving at least three participants. Comments, labels, repeated edges and isolated decorative nodes do not add meaning.");
            }
            var adjacent = new StringBuilder();
            for (int index = diagram.end(); index < document.lines().size(); index++) {
                int number = index + 1; String line = document.lines().get(index).text();
                if (line.strip().startsWith("#") || document.blocks().stream().anyMatch(next -> next.start() == number)) break;
                adjacent.append(line).append('\n');
            }
            findings.addAll(DiagramSupportRules.inspect(path, diagram.end() + 1, adjacent.toString()));
        }
    }

    private static void add(List<BoundaryRules.Finding> findings, String code, String path, int line, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(code, path, "line " + line + ": " + observed, hint));
    }
}
