package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/** Applies the shared path and byte checks with the review's RAG-PATH diagnostic. */
public final class EvidenceFiles {
    private EvidenceFiles() { }

    public static Path resolve(Path root, String relative) throws Exception {
        try { return CanonicalFiles.resolve(root, relative); }
        catch (java.io.IOException | java.nio.file.InvalidPathException invalid) {
            throw new IllegalArgumentException(unownedPathHint(relative), invalid);
        }
    }

    static JsonNode readJson(Path root, String relative) throws Exception {
        int maximumBytes = 1_048_576;
        try (var source = Files.newInputStream(resolve(root, relative))) {
            var bytes = source.readNBytes(maximumBytes + 1);
            if (bytes.length > maximumBytes) throw new IllegalArgumentException("Evidence JSON exceeds its file budget");
            return JsonEvidence.read(StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString());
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
