package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import com.atf.governance.MarkdownStructureRules;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Preserves executable material and document topology while allowing translated labels. */
public final class EditionParityRules {
    private EditionParityRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String english, String romanian) {
        var en = project(english); var ro = project(romanian);
        var findings = new ArrayList<BoundaryRules.Finding>();
        if (!en.executable().equals(ro.executable())) add(findings, "DOC-PAIR-EXECUTABLE", path,
                "Executable examples differ", "Preserve the complete command or code block, including non-Maven recipes; translate its surrounding explanation.");
        if (!en.graphs().equals(ro.graphs())) add(findings, "DOC-PAIR-GRAPH", path,
                "Diagram relationships, identifiers or styles differ", "Translate node and edge labels while keeping identities, shapes, order, directions and dedicated styles equivalent.");
        if (!en.structure().equals(ro.structure())) add(findings, "DOC-PAIR-STRUCTURE", path,
                "Reading hierarchy or table shape differs", "Keep heading levels, disclosure order and corresponding table rows and columns 1:1; review translated meaning separately.");
        return List.copyOf(findings);
    }

    private static Projection project(String text) {
        var executable = new ArrayList<String>(); var graphs = new ArrayList<String>(); var structure = new ArrayList<String>();
        var visible = new MarkdownStructureRules(); var body = new StringBuilder();
        String fence = null, language = "";
        for (String raw : text.replace("\r\n", "\n").lines().toList()) {
            String line = fence == null ? visible.visible(raw) : raw;
            var marker = Pattern.compile("^ {0,3}(`{3,}|~{3,})(.*)$").matcher(line);
            if (fence != null) {
                if (line.strip().matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) {
                    if (language.equals("mermaid")) graphs.add(graph(body.toString()));
                    else executable.add(language + '\n' + body);
                    fence = null; body.setLength(0);
                } else body.append(line).append('\n');
            } else if (marker.matches()) { fence = marker.group(1); language = marker.group(2).strip(); }
            else {
                String plain = line.strip().replaceAll("`+[^`]*`+", "code");
                var heading = Pattern.compile("^(#{1,6})\\s+").matcher(plain);
                if (heading.find()) structure.add("heading:" + heading.group(1).length());
                if (plain.startsWith("|") && plain.endsWith("|"))
                    structure.add(table(plain));
                var tag = Pattern.compile("(?i)</?(?:details|summary)\\b[^>]*>").matcher(plain);
                while (tag.find()) structure.add(tag.group().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT));
            }
        }
        if (fence != null) executable.add("unclosed:" + language + '\n' + body);
        return new Projection(executable, graphs, structure);
    }

    private static String graph(String source) {
        var result = new StringBuilder();
        for (String line : source.lines().toList()) {
            if (line.strip().startsWith("%%{")) result.append(line);
            else result.append(line.replaceAll("\"(?:\\\\.|[^\"\\\\])*\"", "\"\"")
                    .replaceAll("(?m)%%.*$", "").replaceAll("\\[[^\\]]*\\]", "[]")
                    .replaceAll("\\{[^}]*\\}", "{}").replaceAll("\\([^)]*\\)", "()")
                    .replaceAll("\\|[^|]*\\|", "||").replaceAll("-\\.\\s+[^\\n]*?\\s+\\.->", "-.->"));
            result.append('\n');
        }
        return result.toString().replaceAll("\\s+", "");
    }

    private static String table(String row) {
        String[] cells = row.replace("\\|", "").split("\\|", -1);
        var numeric = new ArrayList<String>();
        for (String cell : cells) if (cell.strip().matches("[0-9]+(?:\\.[0-9]+)*")) numeric.add(cell.strip());
        return "table:" + (cells.length - 2) + ':' + numeric;
    }

    private record Projection(List<String> executable, List<String> graphs, List<String> structure) { }
    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(rule, path, observed, hint));
    }
}
