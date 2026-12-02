package com.atf.governance.documentation;

import atf.governance.documentation.links.MarkdownAnchorIndex;
import atf.governance.markdown.MarkdownSource;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;

/** Compatibility adapter; all heading and attribute parsing belongs to the pinned shared library. */
public final class MarkdownAnchors {
    private MarkdownAnchors() { }


    public static boolean contains(Path file, String fragment) throws Exception {
        String decoded = java.net.URLDecoder.decode(fragment.replace("+", "%2B"), java.nio.charset.StandardCharsets.UTF_8);
        return declared(Files.readString(file)).contains(decoded);
    }


    public static Set<String> declared(String markdown) {
        return MarkdownAnchorIndex.anchors(MarkdownSource.parse(markdown).visibleLines());
    }
}
