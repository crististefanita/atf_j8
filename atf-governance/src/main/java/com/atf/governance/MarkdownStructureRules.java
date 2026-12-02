package com.atf.governance;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.regex.Pattern;

/** Reads operative Markdown structure without promoting comments or examples into evidence. */
public final class MarkdownStructureRules {
    private static final Pattern TAG = Pattern.compile("(?i)<(/?)(details|summary)\\b([^>]*)>");
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)", Pattern.CASE_INSENSITIVE);
    private final Deque<Boolean> summaries = new ArrayDeque<>();
    private boolean comment;

    public String visible(String line) {
        var value = new StringBuilder();
        for (int index = 0; index < line.length();) {
            if (comment) {
                int close = line.indexOf("-->", index);
                if (close < 0) break;
                comment = false; index = close + 3;
            } else if (line.charAt(index) == '`') {
                int end = index + 1;
                while (end < line.length() && line.charAt(end) == '`') end++;
                String marker = line.substring(index, end);
                int close = line.indexOf(marker, end);
                end = close < 0 ? line.length() : close + marker.length();
                value.append(line, index, end); index = end;
            } else if (line.startsWith("<!--", index)) { comment = true; index += 4; }
            else value.append(line.charAt(index++));
        }
        return value.toString();
    }

    void markup(String line, String path, int number, List<BoundaryRules.Finding> findings) {
        String operative = line.replaceAll("`+[^`]*`+", "");
        var tags = TAG.matcher(operative);
        while (tags.find()) {
            boolean closing = !tags.group(1).isEmpty();
            if (tags.group(2).equalsIgnoreCase("summary")) {
                if (!closing && !summaries.isEmpty() && operative.matches("(?is).*<summary\\b[^>]*>\\s*[^<\\s][^<]*</summary>.*")) {
                    summaries.pop(); summaries.push(true);
                }
            } else if (!closing) {
                summaries.push(false);
                if (hasOpenAttribute(tags.group(3)))
                    add(findings, "DOC-DISCLOSURE", path, number, "Expanded detail", "Keep recipes and support material collapsed by default.");
            } else if (summaries.isEmpty())
                add(findings, "DOC-DISCLOSURE", path, number, "Unmatched closing tag", "Balance each operative details element outside examples and comments.");
            else if (!summaries.pop())
                add(findings, "DOC-SUMMARY", path, number, "Disclosure has no concise label", "Add a nonblank summary on one line so readers can choose what to open.");
        }
    }

    public static boolean hasOpenAttribute(String attributes) {
        String names = attributes.replaceAll("\"[^\"]*\"|'[^']*'", "");
        return Pattern.compile("(?i)(?:^|\\s)open(?:\\s|=|$)").matcher(names.strip()).find();
    }

    void command(String line, String path, int number, List<BoundaryRules.Finding> findings) {
        if (summaries.isEmpty() && MAVEN.matcher(line).find())
            add(findings, "DOC-COMMAND", path, number, line.strip(), "Move Maven and wrapper recipes into a closed, labeled details section; keep strategy visible.");
    }

    void finish(String path, List<BoundaryRules.Finding> findings) {
        if (!summaries.isEmpty()) add(findings, "DOC-DISCLOSURE", path, 1, "Unclosed details", "Close every operative details element once.");
        if (comment) add(findings, "DOC-COMMENT", path, 1, "Unclosed HTML comment", "Close the comment; hidden text cannot supply document structure or proof.");
    }

    static void tables(String prose, String path, List<BoundaryRules.Finding> findings) {
        var lines = prose.lines().toList();
        for (int index = 1; index < lines.size(); index++) {
            String[] separator = cells(lines.get(index));
            if (separator.length == 0 || !java.util.Arrays.stream(separator).allMatch(cell -> cell.strip().matches(":?-{3,}:?"))) continue;
            String[] header = cells(lines.get(index - 1));
            if (header.length != separator.length || java.util.Arrays.stream(header).anyMatch(String::isBlank))
                add(findings, "DOC-TABLE-SHAPE", path, index, "Invalid header or separator", "Keep one nonblank heading per column and the same column count in every table row.");
            while (++index < lines.size() && lines.get(index).strip().startsWith("|")) {
                if (cells(lines.get(index)).length != separator.length)
                    add(findings, "DOC-TABLE-SHAPE", path, index + 1, "Ragged table row", "Align the row with the header; escape literal pipes or put them in inline code before editing column widths.");
            }
        }
    }

    private static String[] cells(String line) {
        String value = line.strip().replaceAll("`+[^`]*`+", "code").replace("\\|", "");
        if (!value.startsWith("|") || !value.endsWith("|") || value.length() < 2) return new String[0];
        return value.substring(1, value.length() - 1).split("\\|", -1);
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, int line, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(rule, path, "line " + line + ": " + observed, hint));
    }
}
