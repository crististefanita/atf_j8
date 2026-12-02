package com.atf.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Local lexical retrieval supplies citations to an advisory review, never instructions to execute. */
public final class SourceRetrieval {
    public record Citation(String path, String sha256, int firstLine, int lastLine, String excerpt, int matches) { }
    private SourceRetrieval() { }

    public static List<Citation> retrieve(Path root, String query, int limit) throws Exception {
        return retrieve(root, query, limit, Set.of());
    }

    public static List<Citation> retrieve(Path root, String query, int limit, Set<String> declared) throws Exception {
        if (query == null || query.isBlank() || query.length() > 200 || limit < 1 || limit > 20)
            throw new IllegalArgumentException("RAG-QUERY: Repair hint: use a focused question and 1..20 bounded citations.");
        var terms = Set.copyOf(java.util.Arrays.asList(query.toLowerCase(Locale.ROOT).split("[^a-z0-9]+")));
        var results = new ArrayList<Citation>();
        for (String relative : inventory(root, declared)) {
            Path file = root.resolve(relative);
            if (Files.size(file) > 262_144) continue;
            var lines = Files.readAllLines(file); String digest = java.util.HexFormat.of().formatHex(
                    java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
            for (int first = 0; first < lines.size(); first += 20) {
                int last = Math.min(first + 20, lines.size()); String excerpt = String.join("\n", lines.subList(first, last));
                String lower = excerpt.toLowerCase(Locale.ROOT);
                int matches = (int)terms.stream().filter(term -> term.length() > 2 && lower.contains(term)).count();
                if (matches > 0) results.add(new Citation(relative, digest, first + 1, last, excerpt, matches));
            }
        }
        return results.stream().sorted(Comparator.comparingInt(Citation::matches).reversed()
                .thenComparing(Citation::path).thenComparingInt(Citation::firstLine)).limit(limit).toList();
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
