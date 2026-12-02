package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import com.atf.governance.MarkdownStructureRules;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Checks local diagram support structure; semantic accuracy still requires source review. */
public final class DiagramSupportRules {
    private static final Pattern TAG = Pattern.compile(
            "(?i)(?<!\\\\)<details\\b([^>]*)>|(?<!\\\\)</details\\s*>|(?<!\\\\)<summary\\b[^>]*>([^\\n]*?)</summary\\s*>");
    private static final Pattern LEGEND = Pattern.compile("(?iu)^(?:Legend|Legend\u0103)(?=\\s|[\u2014\u2013:-]|$)");
    private static final Pattern REFERENCES = Pattern.compile("(?iu)^(?:References|Referin\u021be)(?=\\s|[\u2014\u2013:-]|$)");
    private DiagramSupportRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, int firstLine, String adjacent) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var sections = sections(adjacent).stream().filter(section -> section.depth() == 0).toList();
        var legends = sections.stream().filter(section -> LEGEND.matcher(section.label()).find()).toList();
        if (legends.size() != 1) {
            add(findings, "DOC-LEGEND", path, firstLine, "Expected one local legend; found " + legends.size(),
                    "Add this diagram's own closed Legend disclosure before the next heading or diagram. A word in prose, a comment or an example is not a legend.");
        } else {
            var legend = legends.getFirst();
            int line = firstLine + (int) adjacent.substring(0, legend.start()).chars().filter(value -> value == '\n').count();
            if (!adjacent.substring(0, legend.start()).isBlank())
                add(findings, "DOC-LEGEND-POSITION", path, line, "Supporting text precedes the legend",
                        "Place the closed legend immediately below its diagram. Move unrelated explanation into the owning section.");
            if (!legend.closed() || legend.expanded() || legend.nested())
                add(findings, "DOC-LEGEND-COLLAPSE", path, line, "Legend has expanded, unclosed or invalid support structure",
                        "Keep one summary first in a balanced closed Legend details element. Put concise bullets directly inside it, without nested disclosures.");
            inspectBullets(path, line, legend.body(), findings);
        }
        var references = sections.stream().filter(section -> REFERENCES.matcher(section.label()).find())
                .filter(section -> section.closed() && !section.expanded() && !section.nested())
                .filter(section -> Pattern.compile("\\[[^\\]]+\\]\\([^)]+\\)").matcher(maskInline(section.body())).find()).toList();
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
            if (Pattern.compile("<[/!A-Za-z][^>]*>").matcher(maskInline(text)).find()) prose = true;
        }
        if (prose || items.size() < 2 || items.size() > 5)
            add(findings, "DOC-LEGEND-BULLETS", path, line, "Legend has " + items.size() + " bullets; plain, numbered or nested prose=" + prose,
                    "Use 2..5 unindented Markdown bullets, one idea each: relationship, owner and proof limit. Indent only wrapped continuation lines; replace the paragraph rather than adding decorative bullets.");
        if (items.stream().anyMatch(item -> item.codePointCount(0, item.length()) > 200))
            add(findings, "DOC-LEGEND-READING", path, line, "A legend bullet exceeds 200 characters",
                    "Keep each bullet within 200 source characters. Move implementation detail to the linked owner; the legend should decode this diagram at a glance.");
    }

    private static List<Section> sections(String source) {
        var result = new ArrayList<Section>(); var stack = new ArrayDeque<Frame>();
        var tags = TAG.matcher(maskInline(source));
        while (tags.find()) {
            if (tags.group(1) != null) {
                if (!stack.isEmpty()) stack.peek().nested = true;
                stack.push(new Frame(tags.start(), tags.end(), stack.size(), MarkdownStructureRules.hasOpenAttribute(tags.group(1))));
            } else if (tags.group(2) != null && !stack.isEmpty()) {
                var frame = stack.peek();
                if (!frame.label.isEmpty() || !source.substring(frame.bodyStart, tags.start()).isBlank()) frame.nested = true;
                frame.label = tags.group(2).strip(); frame.bodyStart = tags.end();
            } else if (tags.group(2) == null && !stack.isEmpty()) result.add(stack.pop().finish(source, tags.start(), true));
        }
        while (!stack.isEmpty()) result.add(stack.pop().finish(source, source.length(), false));
        return result;
    }

    private static String maskInline(String source) {
        var spans = Pattern.compile("(`+)([^`]*?)\\1").matcher(source); var result = new StringBuilder();
        while (spans.find()) spans.appendReplacement(result, " ".repeat(spans.group().length()));
        spans.appendTail(result); return result.toString();
    }

    private record Section(String label, String body, int start, int depth, boolean expanded, boolean closed, boolean nested) { }

    private static final class Frame {
        private final int start;
        private final int depth;
        private final boolean expanded;
        private int bodyStart;
        private String label = "";
        private boolean nested;

        private Frame(int start, int bodyStart, int depth, boolean expanded) {
            this.start = start; this.bodyStart = bodyStart; this.depth = depth; this.expanded = expanded;
        }

        private Section finish(String source, int end, boolean closed) {
            return new Section(label, source.substring(bodyStart, end), start, depth, expanded, closed, nested);
        }
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, int line, String observed, String repair) {
        findings.add(new BoundaryRules.Finding(rule, path, "line " + line + ": " + observed,
                repair + " Owner: " + path + ". Recheck: mvn -pl atf-governance -am verify."));
    }
}
