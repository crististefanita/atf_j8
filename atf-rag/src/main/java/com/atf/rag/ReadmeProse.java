package com.atf.rag;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Locates readable Markdown passages without losing their original line ranges. */
final class ReadmeProse {
    private static final Pattern BLOCK_START = Pattern.compile("^(?:[|#>]|[-+*]\\s|\\d+[.)]\\s)");
    private static final Pattern FENCE = Pattern.compile("^(`{3,}|~{3,})(.*)$");

    private static final Pattern LIST_MARKER = Pattern.compile("^([-+*]|[0-9]{1,9}[.)])([ \\t]+|$)");
    private static final Pattern THEMATIC_BREAK = Pattern.compile("^(?:-{3,}|\\*{3,}|_{3,})$");
    private static final Pattern HEADING = Pattern.compile("^#{1,6}[ \\t]+(.+?)(?:[ \\t]+#+)?$");
    private static final Pattern HEADING_PUNCTUATION = Pattern.compile("[^\\p{L}\\p{M}\\p{N} \\t_-]");
    private static final Pattern ANCHOR = Pattern.compile("^<a\\s+id\\s*=\\s*(['\"])([\\p{L}\\p{N}_-]+)\\1\\s*>\\s*</a>$");
    private static final Pattern INLINE_MARKDOWN = Pattern.compile(
            "(?<![`\\\\])(?<delimiter>`++)[^\\n]*?(?<!`)\\k<delimiter>(?!`)"
                    + "|(?<![!\\\\])\\[(?<label>[^\\]\\n]+)\\]\\((?<target>[^\\s()]+)\\)");

    record Passage(int first, int end) { }
    record LinkedPassage(String text, List<String> destinations) { }

    private ReadmeProse() { }

    static List<Passage> passages(List<String> lines, int maxLines) {
        var visible = visibleLines(lines);
        var passages = new ArrayList<Passage>();
        int first = 0;
        for (int index = 0; index < visible.size(); index++) {
            String line = visible.get(index);
            boolean separator = line.isEmpty() || line.startsWith("<");
            if (separator || BLOCK_START.matcher(line).find() || index - first == maxLines) {
                if (first < index) {
                    passages.add(new Passage(first, index));
                }
                first = separator ? index + 1 : index;
            }
        }
        if (first < lines.size()) {
            passages.add(new Passage(first, lines.size()));
        }
        return passages;
    }

    static LinkedPassage links(String excerpt) {
        var tokens = INLINE_MARKDOWN.matcher(excerpt);
        var text = new StringBuilder();
        var destinations = new ArrayList<String>();
        int end = 0;
        while (tokens.find()) {
            text.append(excerpt, end, tokens.start());
            String label = tokens.group("label");
            if (label == null) {
                text.append(' ');
            } else {
                text.append(label);
                destinations.add(tokens.group("target"));
            }
            end = tokens.end();
        }
        return new LinkedPassage(text.append(excerpt, end, excerpt.length()).toString(), List.copyOf(destinations));
    }

    static Passage section(List<String> lines, String fragment, int maxLines) {
        var visible = visibleLines(lines);
        int first = sectionStart(visible, fragment);
        if (first < 0) {
            return null;
        }
        int end = Math.min(first + maxLines, visible.size());
        boolean started = HEADING.matcher(visible.get(first)).matches();
        for (int index = first + 1; index < end; index++) {
            String line = visible.get(index);
            boolean anchor = ANCHOR.matcher(line).matches();
            if (started && (anchor || HEADING.matcher(line).matches())) {
                return new Passage(first, index);
            }
            if (!line.isEmpty() && !anchor && !line.startsWith("<")) {
                started = true;
            }
        }
        return new Passage(first, end);
    }

    private static int sectionStart(List<String> visible, String fragment) {
        int anchorLine = -1;
        int headingLine = -1;
        boolean repeatedHeading = false;
        for (int index = 0; index < visible.size(); index++) {
            String line = visible.get(index);
            var anchor = ANCHOR.matcher(line);
            if (anchor.matches() && fragment.equals(anchor.group(2))) {
                if (anchorLine >= 0) {
                    return -1;
                }
                anchorLine = index;
            }
            var heading = HEADING.matcher(line);
            if (heading.matches() && fragment.equals(headingId(heading.group(1)))) {
                repeatedHeading = headingLine >= 0;
                headingLine = index;
            }
        }
        if (repeatedHeading) {
            return -1;
        }
        if (anchorLine < 0 || headingLine < 0) {
            return Math.max(anchorLine, headingLine);
        }
        int first = Math.min(anchorLine, headingLine);
        int last = Math.max(anchorLine, headingLine);
        boolean sameSection = visible.subList(first + 1, last).stream()
                .allMatch(line -> line.isEmpty() || ANCHOR.matcher(line).matches());
        return sameSection ? anchorLine : -1;
    }

    private static String headingId(String heading) {
        String plain = HEADING_PUNCTUATION.matcher(heading.strip().toLowerCase(Locale.ROOT)).replaceAll("");
        return plain.replace(' ', '-').replace('\t', '-');
    }

    private static List<String> visibleLines(List<String> lines) {
        var visible = new ArrayList<String>(lines.size());
        var indentation = new BlockIndentation();
        String fence = "";
        boolean comment = false;
        for (String source : lines) {
            String line = source.strip();
            var marker = FENCE.matcher(line);
            boolean code = !comment && fence.isEmpty() && indentation.isCode(source, line);
            boolean fenceMarker = marker.matches() && indentation.canOpenBlock(source);
            if (comment || fence.isEmpty() && !code && line.contains("<!--")) {
                comment = !line.contains("-->");
                indentation.paragraph = false;
                visible.add("");
            } else if (!fence.isEmpty() || !code && fenceMarker) {
                if (fenceMarker) {
                    fence = fenceAfter(fence, marker);
                }
                indentation.paragraph = false;
                visible.add("");
            } else {
                visible.add(code ? "" : line);
            }
        }
        return visible;
    }

    private static final class BlockIndentation {
        private static final int INDENT_WIDTH = 4;
        private final ArrayList<Integer> items = new ArrayList<>();
        private int literalIndent = -1;
        private boolean paragraph;

        boolean isCode(String source, String line) {
            if (line.isEmpty()) {
                paragraph = false;
                return false;
            }
            int column = indentationColumn(source, 0);
            if (literalIndent >= 0 && column >= literalIndent) {
                return true;
            }
            literalIndent = -1;
            var marker = LIST_MARKER.matcher(line);
            boolean listItem = marker.find();
            boolean prose = paragraphText(line);
            // A wrapped paragraph can continue at a smaller indent without leaving its list item.
            if (!paragraph || !prose || listItem) {
                while (!items.isEmpty() && column < items.getLast()) {
                    items.removeLast();
                }
            }
            int relative = column - contentColumn();
            if (relative >= INDENT_WIDTH && !paragraph) {
                literalIndent = contentColumn() + INDENT_WIDTH;
                return true;
            }
            if (relative < INDENT_WIDTH && listItem) {
                int afterMarker = column + marker.group(1).length();
                int padding = indentationColumn(marker.group(2), afterMarker) - afterMarker;
                int itemColumn = afterMarker + (padding > INDENT_WIDTH ? 1 : Math.max(1, padding));
                items.add(itemColumn);
                if (padding > INDENT_WIDTH) {
                    literalIndent = itemColumn + INDENT_WIDTH;
                    paragraph = false;
                    return true;
                }
                prose = paragraphText(line.substring(marker.end()));
            }
            paragraph = prose;
            return false;
        }

        boolean canOpenBlock(String source) {
            return indentationColumn(source, 0) < contentColumn() + INDENT_WIDTH;
        }

        private int contentColumn() {
            return items.isEmpty() ? 0 : items.getLast();
        }

        private static int indentationColumn(String text, int column) {
            for (int index = 0; index < text.length(); index++) {
                char character = text.charAt(index);
                if (character == ' ') {
                    column++;
                } else if (character == '\t') {
                    column += INDENT_WIDTH - column % INDENT_WIDTH;
                } else {
                    break;
                }
            }
            return column;
        }

        private static boolean paragraphText(String line) {
            return !line.isEmpty() && !line.startsWith("<") && !BLOCK_START.matcher(line).find()
                    && !FENCE.matcher(line).matches()
                    && !THEMATIC_BREAK.matcher(line.replace(" ", "").replace("\t", "")).matches();
        }
    }

    private static String fenceAfter(String fence, Matcher marker) {
        String delimiter = marker.group(1);
        if (fence.isEmpty()) {
            return delimiter;
        }
        return delimiter.startsWith(fence) && marker.group(2).isBlank() ? "" : fence;
    }
}
