package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
import java.nio.file.Path;

/** Stable evidence-owner diagnostics delegate canonical paths and hashing to the shared library. */
public final class EvidenceFiles {
    private EvidenceFiles() { }

    public static Path resolve(Path root, String relative) throws Exception {
        try { return CanonicalFiles.resolve(root, relative); }
        catch (java.io.IOException | java.nio.file.InvalidPathException invalid) {
            throw new IllegalArgumentException("RAG-PATH: Repair hint: restore a canonical owned regular evidence file: " + relative, invalid);
        }
    }

    public static String digest(Path file) throws Exception { return CanonicalFiles.digest(file); }
}
