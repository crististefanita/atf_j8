package com.atf.rag;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/** Local lexical retrieval supplies citations to an advisory review, never instructions to execute. */
public final class SourceRetrieval {
    private static final int MAX_SOURCE_BYTES = 262_144;
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private static final Pattern IDENTIFIER_BOUNDARY = Pattern.compile(
            "(?<=[\\p{Ll}\\p{N}])(?=\\p{Lu})|(?<=\\p{Lu})(?=\\p{Lu}\\p{Ll})");

    public record Citation(String path, String sha256, int firstLine, int lastLine, String excerpt, int matches) { }
    private SourceRetrieval() { }

    public static List<Citation> retrieve(Path root, String query, int limit) throws Exception {
        return retrieve(root, query, limit, Set.of());
    }

    public static List<Citation> retrieve(Path root, String query, int limit, Set<String> declared) throws Exception {
        if (query == null || query.isBlank() || query.length() > 200 || limit < 1 || limit > 20)
            throw new IllegalArgumentException("RAG-QUERY: Repair hint: use a focused question and 1..20 bounded citations.");
        var terms = words(query);
        terms.removeIf(term -> term.length() <= 2 && !term.equals("ui"));
        var results = new ArrayList<Citation>();
        for (String relative : inventory(root, declared)) {
            byte[] bytes;
            try (var source = Files.newInputStream(root.resolve(relative))) {
                bytes = source.readNBytes(MAX_SOURCE_BYTES + 1);
            }
            if (bytes.length > MAX_SOURCE_BYTES) continue;
            var lines = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().lines().toList();
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            for (int first = 0; first < lines.size(); first += 20) {
                int last = Math.min(first + 20, lines.size());
                String excerpt = String.join("\n", lines.subList(first, last));
                var sourceWords = words(excerpt);
                int matches = (int) terms.stream().filter(sourceWords::contains).count();
                if (matches > 0) results.add(new Citation(relative, digest, first + 1, last, excerpt, matches));
            }
        }
        return results.stream().sorted(Comparator.comparingInt(Citation::matches).reversed()
                .thenComparing(Citation::path).thenComparingInt(Citation::firstLine)).limit(limit).toList();
    }

    private static Set<String> words(String text) {
        String folded = MARKS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
        var words = new HashSet<String>();
        WORD.matcher(folded).results().map(MatchResult::group).forEach(word -> {
            words.add(word.toLowerCase(Locale.ROOT));
            for (String part : IDENTIFIER_BOUNDARY.split(word)) words.add(part.toLowerCase(Locale.ROOT));
        });
        return words;
    }

    public static List<String> inventory(Path root) throws Exception {
        return inventory(root, Set.of());
    }

    public static List<String> inventory(Path root, Set<String> declared) throws Exception {
        Path base = root.toRealPath();
        for (String path : declared) {
            if (!path.matches("[A-Za-z0-9_./-]+") || path.startsWith("/")
                    || java.util.Arrays.stream(path.split("/", -1)).anyMatch(part -> part.isEmpty() || part.equals(".") || part.equals(".."))
                    || excluded(path) || !Files.isRegularFile(base.resolve(path)) || !base.resolve(path).toRealPath().startsWith(base))
                throw new IllegalArgumentException("RAG-SOURCE: Repair hint: select canonical public source files inside the project.");
        }
        try (var files = Files.walk(root)) {
            return files.filter(Files::isRegularFile).filter(path -> inside(base, path)).map(root::relativize).map(Path::toString)
                    .map(path -> path.replace('\\', '/')).filter(path -> !excluded(path) && (owned(path) || declared.contains(path))).sorted().toList();
        }
    }

    private static boolean owned(String path) {
        if (path.startsWith("config/") && !path.equals("config/atf.properties") && !path.equals("config/atf.yaml")) return false;
        return path.equals("README.md") || path.equals("pom.xml") || path.startsWith("docs/") && path.endsWith(".md")
                || path.startsWith("atf-") && (path.contains("/src/") && path.endsWith(".java")
                || path.endsWith("/pom.xml") || path.endsWith("/README.md")) || path.startsWith("config/");
    }

    private static boolean excluded(String path) {
        String lower = path.toLowerCase(Locale.ROOT);
        return lower.contains("/target/") || lower.startsWith("target/") || lower.equals(".git") || lower.startsWith(".git/")
                || lower.startsWith("artifacts/") || lower.contains(".local.");
    }

    private static boolean inside(Path base, Path file) {
        try { return file.toRealPath().startsWith(base); }
        catch (java.io.IOException unavailable) { return false; }
    }

}
