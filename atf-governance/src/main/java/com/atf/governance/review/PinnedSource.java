package com.atf.governance.review;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Proves execution-input digests against the named immutable Git tree. */
final class PinnedSource {
    private PinnedSource() { }

    static List<String> differences(Path root, String commit, JsonNode inputs) throws Exception {
        if (!commit.matches("[a-f0-9]{40}")) return List.of("release.json");
        var differences = new ArrayList<String>();
        var batch = new ProcessBuilder("git", "cat-file", "--batch").directory(root.toFile()).start();
        try (var requests = batch.getOutputStream(); var output = new java.io.BufferedInputStream(batch.getInputStream())) {
            var entries = inputs.fields();
            while (entries.hasNext()) {
                var entry = entries.next();
                EvidenceFiles.resolve(root, entry.getKey());
                requests.write((commit + ':' + entry.getKey() + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8)); requests.flush();
                var header = new StringBuilder(); int next;
                while ((next = output.read()) != -1 && next != '\n') header.append((char)next);
                String[] parts = header.toString().split(" ");
                if (parts.length != 3 || !parts[1].equals("blob")) { differences.add(entry.getKey()); continue; }
                byte[] bytes = output.readNBytes(Integer.parseInt(parts[2])); output.read();
                String digest = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
                if (!digest.equals(entry.getValue().asText())) differences.add(entry.getKey());
            }
        }
        if (batch.waitFor() != 0) differences.add("Git baseline unavailable");
        return List.copyOf(differences);
    }
}
