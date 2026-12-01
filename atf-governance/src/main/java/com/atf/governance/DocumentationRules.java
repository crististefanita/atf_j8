package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Bounded structural reading checks; editorial truth still needs source review. */
public final class DocumentationRules {
    private DocumentationRules() { }
    public static List<BoundaryRules.Finding> inspect(Path root, String relative, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var lines = text.lines().toList(); var narrative = new ArrayList<String>();
        var diagrams = new ArrayList<Diagram>(); var body = new StringBuilder();
        String fence = null, language = ""; int depth = 0, diagramStart = -1;
        for (int index = 0; index < lines.size(); index++) {
            String line = lines.get(index), stripped = line.strip();
            var boundary = Pattern.compile("^(`{3,}|~{3,})(.*)$").matcher(stripped);
            if (fence != null) {
                narrative.add("");
                if (stripped.matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) {
                    if (language.equals("mermaid")) diagrams.add(new Diagram(body.toString(), diagramStart, index));
                    fence = null; body.setLength(0); continue;
                }
                body.append(line).append('\n');
                if (!List.of("mermaid", "java", "javascript", "json", "xml").contains(language)) command(findings, relative, line, depth);
                continue;
            }
            if (boundary.matches()) {
                fence = boundary.group(1); language = boundary.group(2).strip(); diagramStart = index;
                narrative.add(""); continue;
            }
            narrative.add(line);
            String structure = line.replaceAll("`[^`]*`", "");
            if (structure.contains("<details")) {
                depth++;
                if (structure.matches(".*<details\\s+[^>]*(?<![-\\w])open(?:\\s|=|>).*"))
                    add(findings, "DOC-DISCLOSURE", relative, "Expanded operational detail", "Keep operational recipes collapsed by default.");
            }
            command(findings, relative, line, depth);
            if (structure.contains("</details>")) depth--;
            if (depth < 0) break;
        }
        if (fence != null) add(findings, "DOC-FENCE", relative, "Unclosed code fence", "Close the code example before the narrative resumes.");
        if (depth != 0) add(findings, "DOC-DISCLOSURE", relative, "Unbalanced details tags", "Close each disclosure once, without unmatched closing tags.");
        String prose = String.join("\n", narrative);
        for (var diagram : diagrams) {
            if (Pattern.compile("(?m)^\\s*flowchart\\s+(?:TD|TB|BT)\\b").matcher(diagram.body()).find())
                add(findings, "DOC-DIRECTION", relative, "Vertical flow", "Use LR for the reading flow; explain exceptional directions at their owner.");
            if (diagram.body().contains("flowchart")) {
                var nodes = new java.util.HashSet<String>();
                var matcher = Pattern.compile("(?m)(?:^\\s*|(?:-->|---|==>|-\\.->)\\s*(?:\\|[^|]*\\|\\s*)?)([A-Za-z_][A-Za-z0-9_]*)(?=\\s*(?:\\[|\\{|\\(|--|==|$))").matcher(diagram.body());
                while (matcher.find()) nodes.add(matcher.group(1));
                if (nodes.size() < 3) add(findings, "DOC-DIAGRAM-SIZE", relative, "Flow contains fewer than three named nodes",
                        "Show the meaningful actors, decision and outcome; replace a trivial graph with a sentence when it explains no flow.");
                var edges = new java.util.HashSet<String>();
                var edge = Pattern.compile("(?=(\\b[A-Za-z_][A-Za-z0-9_]*\\s*(?:-->|==>|-\\.->|---)\\s*(?:\\|[^|]*\\|\\s*)?[A-Za-z_][A-Za-z0-9_]*))").matcher(diagram.body());
                while (edge.find()) edges.add(edge.group(1).replaceAll("\\s+", ""));
                if (edges.size() < 2) add(findings, "DOC-DIAGRAM-RELATIONS", relative, "Flow contains fewer than two distinct relationships",
                        "Show two real relationships from the owned source, or use concise prose; repeated edges and isolated decorative nodes do not add meaning.");
            }
            var adjacent = new StringBuilder();
            for (int index = diagram.end() + 1; index < narrative.size(); index++) {
                final int position = index;
                if (narrative.get(index).strip().startsWith("#") || diagrams.stream().anyMatch(next -> next.start() == position)) break;
                adjacent.append(narrative.get(index)).append('\n');
            }
            if (!adjacent.toString().contains("Legend"))
                add(findings, "DOC-LEGEND", relative, "Diagram has no adjacent legend", "Explain this diagram's arrows and proof boundary before the next section or diagram.");
            if (List.of("README.md", "docs/Architecture.md", "docs/Testing.md", "docs/Reporting.md").contains(relative.replace('\\', '/'))
                    && !Pattern.compile("(?s)<summary>(?:References|Referințe).*?</summary>.*?\\[[^\\]]+\\]\\([^)]+\\).*?</details>").matcher(adjacent).find())
                add(findings, "DOC-REFERENCES", relative, "Diagram has no adjacent source references",
                        "Add a closed References disclosure after this legend, linking the actual source and its proof boundary.");
        }
        var links = Pattern.compile("\\[[^\\]]+\\]\\(([^)]+)\\)").matcher(prose);
        while (links.find()) {
            String link = links.group(1);
            if (link.startsWith("https://") || link.startsWith("http://") || link.startsWith("#")) continue;
            Path target = root.resolve(relative).getParent().resolve(link.split("#", 2)[0]).normalize();
            if (!target.startsWith(root.normalize()) || !Files.exists(target))
                add(findings, "DOC-LINK", relative, link, "Update the project-relative target with the package move; keep links inside this project.");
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
    private static void command(List<BoundaryRules.Finding> findings, String relative, String line, int depth) {
        if (line.strip().startsWith("mvn ") && depth == 0)
            add(findings, "DOC-COMMAND", relative, line, "Move Maven recipes into a closed details section; keep strategy visible.");
    }
    private static void add(List<BoundaryRules.Finding> findings, String code, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(code, path, observed, hint));
    }
}
