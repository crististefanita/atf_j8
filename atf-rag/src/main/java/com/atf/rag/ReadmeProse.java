package com.atf.rag;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Locates readable Markdown passages without losing their original line ranges. */
final class ReadmeProse {
    private static final Pattern BLOCK_START = Pattern.compile("^(?:[|#>]|[-+*]\\s|\\d+[.)]\\s)");
    private static final Pattern FENCE = Pattern.compile("^(`{3,}|~{3,})(.*)$");

    record Passage(int first, int end) { }

    private ReadmeProse() { }

    static List<Passage> passages(List<String> lines, int maxLines) {
        var visible = visibleLines(lines);
        var passages = new ArrayList<Passage>();
        int first = 0;
        for (int index = 0; index < visible.size(); index++) {
            String line = visible.get(index);
            if (line.isEmpty() || BLOCK_START.matcher(line).find() || index - first == maxLines) {
                if (first < index) {
                    passages.add(new Passage(first, index));
                }
                first = line.isEmpty() ? index + 1 : index;
            }
        }
        if (first < lines.size()) {
            passages.add(new Passage(first, lines.size()));
        }
        return passages;
    }

    private static List<String> visibleLines(List<String> lines) {
        var visible = new ArrayList<String>(lines.size());
        String fence = "";
        boolean comment = false;
        for (String source : lines) {
            String line = source.strip();
            var marker = FENCE.matcher(line);
            if (comment || fence.isEmpty() && line.contains("<!--")) {
                comment = !line.contains("-->");
                visible.add("");
            } else if (!fence.isEmpty() || marker.matches()) {
                fence = fenceAfter(fence, marker);
                visible.add("");
            } else {
                visible.add(line.startsWith("<") ? "" : line);
            }
        }
        return visible;
    }

    private static String fenceAfter(String fence, Matcher marker) {
        if (!marker.matches()) {
            return fence;
        }
        String delimiter = marker.group(1);
        if (fence.isEmpty()) {
            return delimiter;
        }
        return delimiter.startsWith(fence) && marker.group(2).isBlank() ? "" : fence;
    }
}
