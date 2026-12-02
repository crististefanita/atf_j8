package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.ConsumerGovernancePolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Checks local diagram support structure; semantic accuracy still requires source review. */
public final class DiagramSupportRules {
    private static final Pattern LEGEND = Pattern.compile("(?iu)^(?:Legend|Legend\u0103)(?=\\s|[\u2014\u2013:-]|$)");
    private static final Pattern REFERENCES = Pattern.compile("(?iu)^(?:References|Referin\u021be)(?=\\s|[\u2014\u2013:-]|$)");
    private DiagramSupportRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, int firstLine, String adjacent) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var source = MarkdownSource.parse(adjacent);
        var sections = source.disclosures().stream().filter(section -> section.depth() == 0).toList();
        var legends = sections.stream().filter(section -> LEGEND.matcher(section.label()).find()).toList();
        if (legends.size() != 1) {
            add(findings, "DOC-LEGEND", path, firstLine, "Expected one local legend; found " + legends.size(),
                    "Add this diagram's own closed Legend disclosure before the next heading or diagram. A word in prose, a comment or an example is not a legend.");
        } else {
            var legend = legends.getFirst();
            int line = firstLine + legend.start() - 1;
            if (source.visibleLines().subList(0, legend.start() - 1).stream().anyMatch(value -> !value.isBlank()))
                add(findings, "DOC-LEGEND-POSITION", path, line, "Supporting text precedes the legend",
                        "Place the closed legend immediately below its diagram. Move unrelated explanation into the owning section.");
            if (!legend.closed() || legend.open() || legend.nested())
                add(findings, "DOC-LEGEND-COLLAPSE", path, line, "Legend has expanded, unclosed or invalid support structure",
                        "Keep one summary first in a balanced closed Legend details element. Put concise bullets directly inside it, without nested disclosures.");
            inspectBullets(path, line, String.join("\n", legend.body()), findings);
        }
        var references = sections.stream().filter(section -> REFERENCES.matcher(section.label()).find())
                .filter(section -> section.closed() && !section.open() && !section.nested())
                .filter(section -> Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)").matcher(MarkdownSource.maskInlineCode(String.join("\n", section.body()))).find()).toList();
        if (references.size() != 1 || legends.size() == 1 && references.getFirst().start() < legends.getFirst().start())
            add(findings, "DOC-REFERENCES", path, firstLine, "Missing or misplaced closed source references",
                    "Follow this legend with one separate closed References disclosure linking actual project owners and proof. Nested labels and literal links cannot substitute for source references.");
        return List.copyOf(findings);
    }

    private static void inspectBullets(String path, int line, String body, List<BoundaryRules.Finding> findings) {
        var items = new ArrayList<StringBuilder>(); boolean prose = false, continuation = false;
        for (String text : body.lines().toList()) {
            if (text.isBlank()) { continuation = false; continue; }
            var bullet = Pattern.compile("^[-*+]\\s+(.+)$").matcher(text);
            if (bullet.matches()) { items.add(new StringBuilder(bullet.group(1).strip())); continuation = true; }
            else if (continuation && text.matches("^ {2,}\\S.*") && !text.strip().matches("(?:[-*+]\\s+|[<|#>`~]).*"))
                items.getLast().append(' ').append(text.strip());
            else { prose = true; continuation = false; }
            if (Pattern.compile("<[/!A-Za-z][^>]*>").matcher(MarkdownSource.maskInlineCode(text)).find()) prose = true;
        }
        if (prose || items.size() < ConsumerGovernancePolicy.LEGEND_MINIMUM || items.size() > ConsumerGovernancePolicy.LEGEND_MAXIMUM)
            add(findings, "DOC-LEGEND-BULLETS", path, line, "Legend has " + items.size() + " bullets; plain, numbered or nested prose=" + prose,
                    "Use 2..5 unindented Markdown bullets, one idea each: relationship, owner and proof limit. Indent only wrapped continuation lines; replace the paragraph rather than adding decorative bullets.");
        if (items.stream().anyMatch(item -> item.codePointCount(0, item.length()) > ConsumerGovernancePolicy.LEGEND_CHARACTERS))
            add(findings, "DOC-LEGEND-READING", path, line, "A legend bullet exceeds 200 characters",
                    "Keep each bullet within 200 source characters. Move implementation detail to the linked owner; the legend should decode this diagram at a glance.");
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, int line, String observed, String repair) {
        findings.add(new BoundaryRules.Finding(rule, path, "line " + line + ": " + observed,
                repair + " Owner: " + path + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
    }
}
