package com.atf.governance.documentation;

import com.atf.governance.MarkdownStructureRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;

/** Local Markdown fragments only; remote links and source line anchors have separate owners. */
public final class MarkdownAnchors {
    private MarkdownAnchors() { }

    public static boolean contains(Path file, String fragment) throws Exception {
        String decoded = java.net.URLDecoder.decode(fragment.replace("+", "%2B"), java.nio.charset.StandardCharsets.UTF_8);
        return declared(Files.readString(file)).contains(decoded);
    }

    public static Set<String> declared(String markdown) {
        var anchors = new HashSet<String>(); var duplicates = new HashMap<String,Integer>();
        var reader = new MarkdownStructureRules(); String fence = null;
        for (String raw : markdown.lines().toList()) {
            String line = fence == null ? reader.visible(raw) : raw;
            if (fence != null) {
                if (line.strip().matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) fence = null;
                continue;
            }
            var marker = Pattern.compile("^ {0,3}(`{3,}|~{3,}).*$").matcher(line);
            if (marker.matches()) { fence = marker.group(1); continue; }
            explicit(line.replaceAll("`+[^`]*`+", ""), anchors);
            var heading = Pattern.compile("^ {0,3}#{1,6}\\s+(.+?)\\s*#*\\s*$").matcher(line);
            if (heading.matches()) {
                String title = heading.group(1).replaceAll("!?\\[([^]]+)\\]\\([^)]+\\)", "$1").replaceAll("<[^>]+>", "");
                String slug = title.toLowerCase(java.util.Locale.ROOT).replaceAll("[^\\p{L}\\p{N} _-]", "").replace(' ', '-');
                int ordinal = duplicates.merge(slug, 1, Integer::sum) - 1;
                anchors.add(slug + (ordinal == 0 ? "" : "-" + ordinal));
            }
        }
        return Set.copyOf(anchors);
    }

    private static void explicit(String line, Set<String> anchors) {
        var tags = Pattern.compile("(?i)<[a-z][a-z0-9:-]*\\b([^>]*)>").matcher(line);
        while (tags.find()) {
            var attributes = Pattern.compile("([A-Za-z_:][\\w:.-]*)(?:\\s*=\\s*(\"[^\"]*\"|'[^']*'|[^\\s>]+))?").matcher(tags.group(1));
            while (attributes.find()) if (attributes.group(1).equalsIgnoreCase("id") && attributes.group(2) != null) {
                String value = attributes.group(2);
                anchors.add(value.startsWith("\"") || value.startsWith("'") ? value.substring(1, value.length() - 1) : value);
            }
        }
    }
}
