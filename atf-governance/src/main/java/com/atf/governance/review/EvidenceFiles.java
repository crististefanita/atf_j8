package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/** Applies the shared path and byte checks with the review's RAG-PATH diagnostic. */
public final class EvidenceFiles {
    private static final ObjectMapper LIBRARY_METADATA = new ObjectMapper(JsonFactory.builder()
            .streamReadConstraints(StreamReadConstraints.builder().maxNestingDepth(64).maxStringLength(262_144).build())
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    private EvidenceFiles() { }

    public static Path resolve(Path root, String relative) throws Exception {
        try { return CanonicalFiles.resolve(root, relative); }
        catch (java.io.IOException | java.nio.file.InvalidPathException invalid) {
            throw new IllegalArgumentException(unownedPathHint(relative), invalid);
        }
    }

    static JsonNode readJson(Path root, String relative) throws Exception {
        return JsonEvidence.read(readOwnedJson(resolve(root, relative)));
    }

    /** The owned library inventory uses the file budget, including its producer source list. */
    public static JsonNode readLibraryProvenance(Path root) throws IOException {
        JsonNode manifest = LIBRARY_METADATA.readTree(readOwnedJson(CanonicalFiles.resolve(root, "lib/library-provenance.json")));
        if (manifest == null || !manifest.path("libraries").isArray()) {
            throw new IOException("Expected the owned library inventory");
        }
        return manifest;
    }

    private static String readOwnedJson(Path file) throws IOException {
        int maximumBytes = 1_048_576;
        try (var source = Files.newInputStream(file)) {
            var bytes = source.readNBytes(maximumBytes + 1);
            if (bytes.length > maximumBytes) {
                throw new IllegalArgumentException("Evidence JSON exceeds its file budget");
            }
            return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
        }
    }

    static String unownedPathHint(String relative) {
        return "RAG-PATH: Repair hint: restore a canonical owned regular evidence file: " + relative;
    }

    static List<String> staleDeclared(Path root, Map<String, String> declared) throws Exception {
        if (declared.isEmpty()) return List.of();
        var stale = new HashSet<String>();
        for (var finding : CanonicalFiles.inspect(root, declared.keySet(), declared)) {
            switch (finding.kind()) {
                case STALE -> stale.add(finding.path());
                case OUTSIDE_SCOPE -> {
                    resolve(root, finding.path());
                    throw new IllegalArgumentException("RAG-PATH: declared evidence file changed canonical ownership during inspection");
                }
                default -> throw new IllegalStateException("Declared evidence verification returned an inconsistent inventory");
            }
        }
        return declared.keySet().stream().filter(stale::contains).toList();
    }
}
