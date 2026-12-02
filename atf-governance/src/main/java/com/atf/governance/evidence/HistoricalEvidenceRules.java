package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/** Checks declared historical inputs against Git blobs without requiring obsolete live paths. */
public final class HistoricalEvidenceRules {
    private HistoricalEvidenceRules() { }

    public static List<BoundaryRules.Finding> inspect(Path root, String commit, Map<String,String> observed) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        if (!commit.matches("[a-f0-9]{40}") || observed.isEmpty() || observed.size() > 512) {
            add(findings, "release.json", "Missing bounded historical baseline"); return List.copyOf(findings);
        }
        for (var entry : observed.entrySet()) {
            String path = entry.getKey();
            if (!path.matches("[A-Za-z0-9._/-]+") || path.startsWith("/")
                    || java.util.Arrays.stream(path.split("/", -1)).anyMatch(part -> part.isEmpty() || part.equals(".") || part.equals(".."))
                    || entry.getValue() == null || !entry.getValue().matches("[a-f0-9]{64}")) {
                add(findings, path, "Unsafe path or invalid historical digest"); return List.copyOf(findings);
            }
        }
        var batch = new ProcessBuilder("git", "cat-file", "--batch").directory(root.toFile()).start();
        try (var requests = batch.getOutputStream(); var output = new java.io.BufferedInputStream(batch.getInputStream())) {
            for (var entry : new java.util.TreeMap<>(observed).entrySet()) {
                requests.write((commit + ':' + entry.getKey() + "\n").getBytes(StandardCharsets.UTF_8)); requests.flush();
                var header = new StringBuilder(); int next;
                while ((next = output.read()) != -1 && next != '\n') header.append((char) next);
                String[] parts = header.toString().split(" ");
                if (parts.length != 3 || !parts[1].equals("blob")) { add(findings, entry.getKey(), "Pinned blob is unavailable"); continue; }
                int size = Integer.parseInt(parts[2]);
                if (size < 0 || size > 32 * 1024 * 1024) throw new IllegalStateException("Historical input exceeds the bounded Git reader");
                byte[] bytes = output.readNBytes(size);
                if (bytes.length != size || output.read() != '\n') throw new IllegalStateException("Incomplete historical Git blob");
                String hash = HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
                if (!hash.equals(entry.getValue())) add(findings, entry.getKey(), "Historical bytes differ from the declared digest");
            }
        } finally {
            if (!batch.waitFor(10, TimeUnit.SECONDS)) batch.destroyForcibly();
        }
        if (batch.isAlive() || batch.exitValue() != 0) add(findings, "release.json", "Historical Git input reader did not complete successfully");
        return List.copyOf(findings);
    }

    private static void add(List<BoundaryRules.Finding> findings, String path, String observed) {
        findings.add(new BoundaryRules.Finding("REPORT-HISTORICAL-BASELINE", path, observed,
                "Restore the original qualified manifest and its pinned Git objects. Moved live paths do not alter captured evidence; this check proves declared bytes, not fresh execution or complete supply-chain coverage. Owner: artifacts/releases. Recheck: mvn -pl atf-governance -am verify."));
    }
}
