package com.atf.governance.review;

import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;

/** Canonical project-relative evidence; links cannot escape the declared owner. */
public final class EvidenceFiles {
    private EvidenceFiles() { }

    public static Path resolve(Path root, String relative) throws Exception {
        if (relative == null || relative.isBlank() || relative.contains("\\") || relative.contains(":")
                || relative.startsWith("/") || java.util.Arrays.asList(relative.split("/", -1)).stream()
                .anyMatch(part -> part.isEmpty() || part.equals(".") || part.equals("..")))
            throw new IllegalArgumentException("RAG-PATH: Repair hint: use a canonical project-relative file path.");
        Path base = root.toRealPath(); Path file = base.resolve(relative).normalize();
        if (!Files.isRegularFile(file) || !file.toRealPath().startsWith(base))
            throw new IllegalArgumentException("RAG-PATH: Repair hint: restore the owned regular evidence file: " + relative);
        return file;
    }

    public static String digest(Path file) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        try (var input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192]; int count;
            while ((count = input.read(buffer)) != -1) digest.update(buffer, 0, count);
        }
        return HexFormat.of().formatHex(digest.digest());
    }
}
