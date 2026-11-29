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
        String prose = text.replaceAll("(?ms)^```.*?^```[^\\n]*", "");
        int depth = 0;
        for (String line : text.lines().toList()) {
            if (line.contains("<details")) {
                depth++;
                if (line.matches(".*<details\\s+[^>]*\\bopen\\b.*"))
                    add(findings, "DOC-DISCLOSURE", relative, "Expanded operational detail", "Keep operational recipes collapsed by default.");
            }
            if (line.strip().startsWith("mvn ") && depth == 0)
                add(findings, "DOC-COMMAND", relative, line, "Move Maven recipes into a closed details section; keep strategy visible.");
            if (line.contains("</details>")) depth--;
            if (depth < 0) break;
        }
        if (depth != 0) add(findings, "DOC-DISCLOSURE", relative, "Unbalanced details tags", "Close each disclosure once, without unmatched closing tags.");
        if (text.contains("```mermaid")) {
            if (Pattern.compile("(?m)^\\s*flowchart\\s+(?:TD|TB|BT)\\b").matcher(text).find())
                add(findings, "DOC-DIRECTION", relative, "Vertical flow", "Use LR for the reading flow; explain exceptional directions at their owner.");
            if (!(text.contains("Legend") || text.contains("Legendă")))
                add(findings, "DOC-LEGEND", relative, "Missing legend", "Explain arrow meaning and the evidence boundary next to the diagram.");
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
    private static void add(List<BoundaryRules.Finding> findings, String code, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(code, path, observed, hint));
    }
}
