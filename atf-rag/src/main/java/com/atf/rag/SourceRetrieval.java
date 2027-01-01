package com.atf.rag;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.MatchResult;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** Local retrieval supplies citations to an advisory review, never instructions to execute. */
public final class SourceRetrieval {
    private static final int MAX_SOURCE_BYTES = 262_144;
    private static final int PASSAGE_LINES = 20;
    private static final int MIN_CONTEXT_MATCHES = 2;
    private static final int MIN_ROUTE_CITATIONS = 2;
    private static final String INVALID_UTF8 = "RAG-SOURCE-UTF8";
    private static final Pattern MODULE_ROOT = Pattern.compile("atf-[a-z][a-z0-9-]*");
    private static final Set<String> GENERATED = Set.of(".git", ".vs", "artifacts", "bin", "obj", "target");
    private static final Set<String> ROOT_SOURCES = Set.of("README.md", "pom.xml", "config/atf.properties", "config/atf.yaml");
    private static final Pattern MARKS = Pattern.compile("\\p{M}+");
    private static final Pattern QUESTION_WITH_CONTEXT = Pattern.compile("([^?]+\\?)\\p{javaWhitespace}+[^?\\p{javaWhitespace}][^?]*");
    private static final Pattern TWO_QUESTIONS = Pattern.compile("([^?]+)\\?([^?]+)\\?[^?]*");
    private static final Pattern WORD = Pattern.compile("[\\p{L}\\p{N}]+");
    private static final Pattern IDENTIFIER_BOUNDARY = Pattern.compile(
            "(?<=[\\p{Ll}\\p{N}])(?=\\p{Lu})|(?<=\\p{Lu})(?=\\p{Lu}\\p{Ll})");
    private static final Pattern LOCAL_TARGET = Pattern.compile("([A-Za-z0-9_.-][A-Za-z0-9_./-]*)(?:#([\\p{L}\\p{N}_-]+))?");
    private static final Pattern LINE_TARGET = Pattern.compile("L([0-9]+)(?:-L([0-9]+))?");
    private static final Comparator<Citation> SOURCE_ORDER = Comparator.comparing(Citation::path)
            .thenComparingInt(Citation::firstLine);
    private static final Comparator<Citation> RELEVANCE = Comparator.comparingInt(Citation::matches).reversed()
            .thenComparing(SOURCE_ORDER);
    private static final Comparator<ReadmeRoute> ROUTE_RELEVANCE = Comparator
            .comparingInt(ReadmeRoute::primaryMatches).reversed()
            .thenComparing(Comparator.comparingInt((ReadmeRoute route) -> route.destinations().size()).reversed())
            .thenComparing(ReadmeRoute::excerpt, SOURCE_ORDER);

    public record Citation(String path, String sha256, int firstLine, int lastLine, String excerpt, int matches) { }
    public record Diagnostic(String code, String path) { }
    public record Context(List<Citation> citations, List<Diagnostic> diagnostics) { }
    private record Source(String path, String digest, List<String> lines) { }
    private record ReadmeRoute(Citation excerpt, List<Citation> destinations, int primaryMatches) { }

    private SourceRetrieval() { }

    public static List<Citation> retrieve(Path root, String query, int limit) throws Exception {
        return retrieve(root, query, limit, Set.of());
    }

    public static List<Citation> retrieve(Path root, String query, int limit, Set<String> declared) throws Exception {
        return retrieveContext(root, query, limit, declared).citations();
    }

    public static Context retrieveContext(Path root, String query, int limit, Set<String> declared)
            throws IOException, NoSuchAlgorithmException {
        if (query == null || query.isBlank() || query.length() > 200 || limit < 1 || limit > 20) {
            throw new IllegalArgumentException("RAG-QUERY: Repair hint: use a focused question and 1..20 bounded citations.");
        }
        var terms = queryTerms(query);
        var results = new ArrayList<Citation>();
        var diagnostics = new ArrayList<Diagnostic>();
        var readmes = new ArrayList<Source>();
        var sources = new HashMap<String, Source>();
        Path base = root.toRealPath();
        var leadPassages = new HashMap<String, Citation>();
        for (String relative : inventory(base, declared)) {
            var source = readSource(base.resolve(relative), relative, declared.contains(relative), diagnostics);
            if (source == null) {
                continue;
            }
            if ("README.md".equals(Path.of(relative).getFileName().toString())) {
                readmes.add(source);
            }
            sources.put(relative, source);
            collectCitations(source, terms, leadPassages, results);
        }
        var citations = selectCitations(query, limit, readmes, terms, sources, leadPassages, results);
        return new Context(citations, List.copyOf(diagnostics));
    }

    private static List<Citation> selectCitations(String query, int limit, List<Source> readmes, QueryTerms terms,
            Map<String, Source> sources, Map<String, Citation> leadPassages, List<Citation> lexical) {
        var pair = TWO_QUESTIONS.matcher(query);
        if (limit >= 2 * MIN_ROUTE_CITATIONS && pair.matches()) {
            var first = readmeRoute(readmes, queryTerms(pair.group(1)), terms, sources, leadPassages);
            var second = readmeRoute(readmes, queryTerms(pair.group(2)), terms, sources, leadPassages);
            if (first != null || second != null) {
                return compose(first, second, leadPassages, lexical, limit);
            }
        }
        var question = QUESTION_WITH_CONTEXT.matcher(query);
        var route = question.matches()
                ? readmeRoute(readmes, queryTerms(question.group(1)), terms, sources, leadPassages)
                : null;
        if (route == null) {
            route = readmeRoute(readmes, terms, terms, sources, leadPassages);
        }
        return compose(route, null, leadPassages, lexical, limit);
    }

    private static QueryTerms queryTerms(String text) {
        var queryWords = words(text);
        queryWords.removeIf(term -> term.length() <= 2 && !term.equals("ui"));
        return new QueryTerms(queryWords);
    }

    private static Source readSource(Path file, String relative, boolean declared, List<Diagnostic> diagnostics)
            throws IOException, NoSuchAlgorithmException {
        byte[] bytes;
        try (var stream = Files.newInputStream(file, LinkOption.NOFOLLOW_LINKS)) {
            bytes = stream.readNBytes(MAX_SOURCE_BYTES + 1);
        }
        if (bytes.length > MAX_SOURCE_BYTES) {
            return null;
        }
        try {
            var lines = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().lines().toList();
            String digest = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            return new Source(relative, digest, lines);
        } catch (CharacterCodingException invalid) {
            if (declared) {
                throw new IllegalArgumentException(INVALID_UTF8 + " " + relative + ": Restore valid UTF-8 in the selected source.", invalid);
            }
            diagnostics.add(new Diagnostic(INVALID_UTF8, relative));
            return null;
        }
    }

    private static void collectCitations(Source source, QueryTerms terms, Map<String, Citation> leads, List<Citation> results) {
        for (int first = 0; first < source.lines().size(); first += PASSAGE_LINES) {
            int last = Math.min(first + PASSAGE_LINES, source.lines().size());
            var citation = excerpt(source, terms, first, last);
            leads.merge(source.path(), citation, (a, b) -> RELEVANCE.compare(a, b) <= 0 ? a : b);
            if (citation.matches() > 0) {
                results.add(citation);
            }
        }
    }

    private static ReadmeRoute readmeRoute(List<Source> readmes, QueryTerms focus, QueryTerms terms,
            Map<String, Source> sources, Map<String, Citation> leadPassages) {
        if (focus.size() < MIN_CONTEXT_MATCHES) {
            return null;
        }
        return readmes.stream().flatMap(readme -> ReadmeProse.passages(readme.lines(), PASSAGE_LINES).stream()
                        .map(passage -> routeCandidate(readme, passage, focus, terms, sources, leadPassages)))
                .filter(Objects::nonNull).min(ROUTE_RELEVANCE).orElse(null);
    }

    private static ReadmeRoute routeCandidate(Source readme, ReadmeProse.Passage passage, QueryTerms focus,
            QueryTerms terms, Map<String, Source> sources, Map<String, Citation> leadPassages) {
        String excerpt = String.join("\n", readme.lines().subList(passage.first(), passage.end()));
        var linked = ReadmeProse.links(excerpt);
        var passageWords = words(linked.text());
        int matches = focus.matches(passageWords);
        if (matches < MIN_CONTEXT_MATCHES || matches * 2 < focus.size()) {
            return null;
        }
        var destinations = linked.destinations().stream()
                .map(LOCAL_TARGET::matcher).filter(Matcher::matches)
                .map(target -> followLink(readme, target, sources, leadPassages, terms))
                .filter(Objects::nonNull).distinct().toList();
        if (destinations.isEmpty()) {
            return null;
        }
        var citation = new Citation(readme.path(), readme.digest(), passage.first() + 1, passage.end(),
                excerpt, terms.matches(passageWords));
        return new ReadmeRoute(citation, destinations, matches);
    }

    private static Citation followLink(Source readme, Matcher target, Map<String, Source> sources,
            Map<String, Citation> leadPassages, QueryTerms terms) {
        String path = Path.of(readme.path()).resolveSibling(target.group(1)).normalize().toString().replace('\\', '/');
        Source destination = sources.get(path);
        if (destination == null || path.equals(readme.path())) {
            return null;
        }
        String fragment = target.group(2);
        if (fragment == null) {
            return leadPassages.get(path);
        }
        var range = LINE_TARGET.matcher(fragment);
        if (range.matches()) {
            return lineCitation(destination, terms, range);
        }
        var section = path.endsWith(".md") ? ReadmeProse.section(destination.lines(), fragment, PASSAGE_LINES) : null;
        return section == null ? null : excerpt(destination, terms, section.first(), section.end());
    }

    private static Citation lineCitation(Source source, QueryTerms terms, Matcher range) {
        try {
            int first = Integer.parseInt(range.group(1));
            int last = range.group(2) == null ? first : Integer.parseInt(range.group(2));
            if (first < 1 || last < first || last > source.lines().size()) {
                return null;
            }
            return excerpt(source, terms, first - 1, last);
        } catch (NumberFormatException invalidLineNumber) {
            return null;
        }
    }

    private static Citation excerpt(Source source, QueryTerms terms, int first, int end) {
        String text = String.join("\n", source.lines().subList(first, end));
        return new Citation(source.path(), source.digest(), first + 1, end, text, terms.matches(words(text)));
    }

    private static List<Citation> compose(ReadmeRoute first, ReadmeRoute second, Map<String, Citation> leadPassages,
            List<Citation> lexical, int limit) {
        var cited = new ArrayList<Citation>();
        if (first != null) {
            appendRoute(first, cited, second == null ? limit : limit - MIN_ROUTE_CITATIONS);
        }
        if (second != null) {
            appendRoute(second, cited, limit);
        }
        var routed = new HashSet<String>();
        cited.forEach(citation -> routed.add(citation.path()));
        leadPassages.values().stream().filter(citation -> citation.matches() > 0 && !routed.contains(citation.path()))
                .sorted(RELEVANCE).limit(limit - cited.size()).forEach(cited::add);
        if (cited.size() < limit) {
            lexical.stream().filter(citation -> !routed.contains(citation.path())
                            && !citation.equals(leadPassages.get(citation.path())))
                    .sorted(RELEVANCE).limit(limit - cited.size()).forEach(cited::add);
        }
        return List.copyOf(cited);
    }

    private static void appendRoute(ReadmeRoute route, List<Citation> citations, int limit) {
        citations.addAll(Stream.concat(Stream.of(route.excerpt()), route.destinations().stream())
                .filter(passage -> !citations.contains(passage))
                .limit(limit - citations.size()).toList());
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

    public static List<String> inventory(Path root) throws IOException {
        return inventory(root, Set.of());
    }

    public static List<String> inventory(Path root, Set<String> declared) throws IOException {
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
