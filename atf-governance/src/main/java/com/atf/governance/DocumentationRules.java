package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import com.atf.governance.documentation.MarkdownAnchors;

/** Bounded structural reading checks; editorial truth still needs source review. */
public final class DocumentationRules {
    private DocumentationRules() { }
    public static List<BoundaryRules.Finding> inspect(Path root, String relative, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var lines = text.lines().toList(); var narrative = new ArrayList<String>();
        var diagrams = new ArrayList<Diagram>(); var body = new StringBuilder();
        String fence = null, language = ""; int diagramStart = -1;
        var structure = new MarkdownStructureRules();
        for (int index = 0; index < lines.size(); index++) {
            String line = fence == null ? structure.visible(lines.get(index)) : lines.get(index);
            String stripped = line.strip();
            var boundary = Pattern.compile("^(`{3,}|~{3,})(.*)$").matcher(stripped);
            if (fence != null) {
                narrative.add("");
                if (stripped.matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) {
                    if (language.equals("mermaid")) diagrams.add(new Diagram(body.toString(), diagramStart, index));
                    fence = null; body.setLength(0); continue;
                }
                body.append(line).append('\n');
                if (!List.of("mermaid", "java", "javascript", "json", "xml").contains(language)) structure.command(line, relative, index + 1, findings);
                continue;
            }
            if (boundary.matches()) {
                fence = boundary.group(1); language = boundary.group(2).strip(); diagramStart = index;
                if (!language.matches("[A-Za-z][A-Za-z0-9_-]*"))
                    add(findings, "DOC-FENCE-LANGUAGE", relative, "line " + (index + 1) + ": missing or invalid fence language",
                            "Name the actual language, such as mermaid, java or powershell; examples must remain recognizable across renderers.");
                narrative.add(""); continue;
            }
            narrative.add(line);
            String markup = line.replaceAll("`+[^`]*`+", "");
            if (Pattern.compile("(?i)<(?:font|style|div|span|h[1-6])\\b|<[^>]*\\bstyle\\s*=").matcher(markup).find())
                add(findings, "DOC-STYLE", relative, "line " + (index + 1) + ": renderer-specific presentation markup",
                        "Use semantic headings, bullets, tables and details. Page fonts, widths and colors belong to the Markdown renderer, not local CSS.");
            structure.markup(line, relative, index + 1, findings);
            structure.command(line, relative, index + 1, findings);
        }
        if (fence != null) add(findings, "DOC-FENCE", relative, "Unclosed code fence", "Close the code example before the narrative resumes.");
        structure.finish(relative, findings);
        String prose = String.join("\n", narrative);
        inspectDiagrams(relative, narrative, diagrams, findings);
        MarkdownStructureRules.tables(prose, relative, findings);
        var links = Pattern.compile("\\[[^\\]]+\\]\\(([^)]+)\\)").matcher(prose);
        while (links.find()) {
            String link = links.group(1);
            if (link.startsWith("https://") || link.startsWith("http://")) continue;
            String[] route = link.split("#", 2);
            Path target = route[0].isEmpty() ? root.resolve(relative).normalize()
                    : root.resolve(relative).getParent().resolve(route[0]).normalize();
            if (!target.startsWith(root.normalize()) || !Files.exists(target))
                add(findings, "DOC-LINK", relative, link, "Update the project-relative target with the package move; keep links inside this project.");
            else if (route.length == 2 && target.toString().endsWith(".md")) {
                try {
                    if (!MarkdownAnchors.contains(target, route[1])) add(findings, "DOC-ANCHOR", relative, link,
                            "Link to an existing heading or explicit HTML id. Preserve a stable explicit anchor across translated headings.");
                } catch (Exception invalid) {
                    add(findings, "DOC-ANCHOR", relative, link, "Repair the local fragment and retain readable project-owned Markdown as its target.");
                }
            }
        }
        for (String paragraph : prose.split("\\R\\s*\\R")) {
            String normalized = paragraph.strip();
            if (normalized.startsWith("|") || normalized.startsWith("#") || normalized.startsWith("<") || normalized.startsWith("-")) continue;
            if (normalized.length() > 500) add(findings, "DOC-READING", relative, "Prose block exceeds 500 characters",
                    "Keep the essential explanation visible; split responsibilities into bullets, a balanced table or a horizontal diagram with a legend.");
        }
        return List.copyOf(findings);
    }
    private record Diagram(String body, int start, int end) { }
    private static void inspectDiagrams(String relative, List<String> narrative, List<Diagram> diagrams, List<BoundaryRules.Finding> findings) {
        for (var diagram : diagrams) {
            inspectFlow(diagram.body(), relative, findings);
            var adjacent = new StringBuilder();
            for (int index = diagram.end() + 1; index < narrative.size(); index++) {
                final int position = index;
                if (narrative.get(index).strip().startsWith("#") || diagrams.stream().anyMatch(next -> next.start() == position)) break;
                adjacent.append(narrative.get(index)).append('\n');
            }
            if (!adjacent.toString().contains("Legend"))
                add(findings, "DOC-LEGEND", relative, "Diagram has no adjacent legend", "Explain this diagram's arrows and proof boundary before the next section or diagram.");
            if (!Pattern.compile("(?s)<summary>(?:References|Referințe).*?</summary>.*?\\[[^\\]]+\\]\\([^)]+\\).*?</details>").matcher(adjacent).find())
                add(findings, "DOC-REFERENCES", relative, "Diagram has no adjacent source references",
                        "Add a closed References disclosure after this legend, linking the actual source and its proof boundary.");
        }
    }
    private static void inspectFlow(String source, String relative, List<BoundaryRules.Finding> findings) {
        String graph = source.replaceAll("\"(?:\\\\.|[^\"\\\\])*\"", "\"\"").replaceAll("(?m)%%.*$", "");
        if (!Pattern.compile("(?m)^\\s*(?:flowchart|graph)\\b").matcher(graph).find()) return;
        if (Pattern.compile("(?m)^\\s*(?:flowchart|graph|direction)\\s+(?:TD|TB|BT|RL)\\b").matcher(graph).find())
            add(findings, "DOC-DIRECTION", relative, "Non-LR flow", "Use LR for the reading flow; explain exceptional directions at their owner.");
        var nodes = new java.util.HashSet<String>();
        var declarations = Pattern.compile("\\b([A-Za-z_][A-Za-z0-9_]*)\\s*(?:\\[|\\{|\\()").matcher(graph);
        while (declarations.find()) nodes.add(declarations.group(1));
        var participants = new java.util.HashSet<String>();
        var edges = new java.util.HashSet<String>();
        String shape = "(?:\\[[^\\]]*\\]|\\([^)]*\\)|\\{[^}]*\\})?";
        var relation = Pattern.compile("(?=(\\b([A-Za-z_][A-Za-z0-9_]*)\\s*" + shape
                + "\\s*(?:-->|==>|-\\.->|---|-\\.\\s+[^\\n]*?\\s+\\.->)\\s*(?:\\|[^|]*\\|\\s*)?([A-Za-z_][A-Za-z0-9_]*)))").matcher(graph);
        while (relation.find()) {
            String from = relation.group(2), to = relation.group(3);
            nodes.add(from); nodes.add(to); participants.add(from); participants.add(to);
            edges.add(from + "->" + to);
        }
        if (nodes.size() < 3) add(findings, "DOC-DIAGRAM-SIZE", relative, "Flow contains fewer than three named nodes",
                "Show the meaningful actors, decision and outcome; replace a trivial graph with a sentence when it explains no flow.");
        if (edges.size() < 2 || participants.size() < 3) add(findings, "DOC-DIAGRAM-RELATIONS", relative, "Insufficient distinct relationships between three participants",
                "Show two real relationships involving at least three participants. Comments, label text, repeated edges and isolated decorative nodes do not add meaning.");
    }
    private static void add(List<BoundaryRules.Finding> findings, String code, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(code, path, observed, hint));
    }
}
