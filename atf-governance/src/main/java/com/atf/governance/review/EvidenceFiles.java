package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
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
