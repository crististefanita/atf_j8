package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import atf.governance.markdown.MarkdownSource;
import atf.governance.markdown.MermaidGraph;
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
        var source = MarkdownSource.parse(text);
        var executable = new ArrayList<String>(); var graphs = new ArrayList<String>(); var structure = new ArrayList<String>();
        for (var block : source.blocks()) {
            if (!block.closed()) executable.add("unclosed:" + block.language() + '\n' + block.body());
            else if (block.language().equals("mermaid")) graphs.add(MermaidGraph.parse(block.body()).projection().toString());
            else executable.add(block.language() + '\n' + block.body());
        }
        for (var line : source.lines()) {
            String plain = MarkdownSource.maskInlineCode(line.text()).strip();
            var heading = Pattern.compile("^(#{1,6})\\s+").matcher(plain);
            if (heading.find()) structure.add("heading:" + heading.group(1).length());
            if (plain.startsWith("|") && plain.endsWith("|")) {
                var cells = MarkdownSource.tableCells(plain);
                var numbers = cells.stream().map(String::strip).filter(cell -> cell.matches("[0-9]+(?:\\.[0-9]+)*")).toList();
                structure.add("table:" + cells.size() + ':' + numbers);
            }
            var tag = Pattern.compile("(?i)</?(?:details|summary)\\b[^>]*>").matcher(plain);
            while (tag.find()) structure.add(tag.group().replaceAll("\\s+", " ").toLowerCase(java.util.Locale.ROOT));
        }
        return new Projection(executable, graphs, structure);
    }

    private record Projection(List<String> executable, List<String> graphs, List<String> structure) { }
    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(rule, path, observed, hint));
    }
}
