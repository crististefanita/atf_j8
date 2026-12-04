package com.atf.rag;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/** Local lexical retrieval supplies citations to an advisory review, never instructions to execute. */
public final class SourceRetrieval {
    private static final int MAX_SOURCE_BYTES = 262_144;
    private static final Pattern MODULE_ROOT = Pattern.compile("atf-[a-z][a-z0-9-]*");
    private static final Set<String> GENERATED = Set.of(".git", ".vs", "artifacts", "bin", "obj", "target");
    private static final Set<String> ROOT_SOURCES = Set.of("README.md", "pom.xml", "config/atf.properties", "config/atf.yaml");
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
        Path base = root.toRealPath();
        for (String relative : inventory(base, declared)) {
            byte[] bytes;
            try (var source = Files.newInputStream(base.resolve(relative), LinkOption.NOFOLLOW_LINKS)) {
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
        var sources = new TreeSet<String>();
        for (String path : declared) {
            if (!path.matches("[A-Za-z0-9_./-]+") || Arrays.stream(path.split("/", -1)).anyMatch(SourceRetrieval::excluded)
                    || !canonicalFile(base.resolve(path)))
                throw new IllegalArgumentException("RAG-SOURCE: Repair hint: select canonical public source files inside the project.");
            sources.add(path);
        }
        for (String path : ROOT_SOURCES) if (canonicalFile(base.resolve(path))) sources.add(path);
        collect(base, base.resolve("docs"), ".md", sources);
        try (var directories = Files.newDirectoryStream(base, "atf-*")) {
            for (Path module : directories) {
                if (!MODULE_ROOT.matcher(module.getFileName().toString()).matches() || !canonicalDirectory(module)) continue;
                Path pom = module.resolve("pom.xml");
                if (!canonicalFile(pom)) continue;
                sources.add(relative(base, pom));
                Path readme = module.resolve("README.md");
                if (canonicalFile(readme)) sources.add(relative(base, readme));
                collect(base, module.resolve("src/main/java"), ".java", sources);
                collect(base, module.resolve("src/test/java"), ".java", sources);
            }
        }
        return List.copyOf(sources);
    }

    private static void collect(Path base, Path scope, String extension, Set<String> sources) throws IOException {
        if (!canonicalDirectory(scope)) return;
        Files.walkFileTree(scope, new SimpleFileVisitor<>() {
            @Override
            public FileVisitResult preVisitDirectory(Path directory, BasicFileAttributes attributes) throws IOException {
                return excluded(directory.getFileName().toString()) || !directory.equals(directory.toRealPath())
                        ? FileVisitResult.SKIP_SUBTREE : FileVisitResult.CONTINUE;
            }

            @Override
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) throws IOException {
                String name = file.getFileName().toString();
                if (attributes.isRegularFile() && name.endsWith(extension) && !excluded(name) && file.equals(file.toRealPath()))
                    sources.add(relative(base, file));
                return FileVisitResult.CONTINUE;
            }
        });
    }

    private static boolean excluded(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.isEmpty() || lower.equals(".") || lower.equals("..") || GENERATED.contains(lower)
                || lower.contains(".local.") || lower.endsWith(".local")
                || lower.equals(".env") || lower.startsWith(".env.") || lower.endsWith(".env");
    }

    private static boolean canonicalDirectory(Path directory) throws IOException {
        return Files.isDirectory(directory, LinkOption.NOFOLLOW_LINKS) && directory.equals(directory.toRealPath());
    }

    private static boolean canonicalFile(Path file) throws IOException {
        return Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) && file.equals(file.toRealPath());
    }

    private static String relative(Path base, Path file) {
        return base.relativize(file).toString().replace('\\', '/');
    }

}
