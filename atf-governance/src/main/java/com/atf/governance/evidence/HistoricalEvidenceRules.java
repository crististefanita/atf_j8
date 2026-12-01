package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/** Historical qualification is checked against immutable Git blobs, never relabeled as current. */
public final class HistoricalEvidenceRules {
    private HistoricalEvidenceRules() { }

    public static List<BoundaryRules.Finding> inspect(Path root, String commit, String scope, String version,
                                                     Map<String,String> observed) throws Exception {
        if (!commit.matches("[a-f0-9]{40}") || !List.of("playwright", "selenium", "reporting-component").contains(scope))
            throw new IllegalArgumentException("REPORT-BASELINE: Repair hint: pin a full historical commit and owned selection.");
        var modules = new ArrayList<>(List.of("atf-core", "atf-ui", "atf-reporting"));
        if (!scope.equals("reporting-component")) modules.addAll(List.of("atf-junit", "atf-tests", "atf-" + scope));
        var expected = new TreeSet<>(List.of("pom.xml", "config/atf.yaml", "config/atf.properties", "lib/library-provenance.json",
                "lib/atf-reporting-" + version + ".jar", "lib/atf-reporting-" + version + ".pom"));
        modules.forEach(module -> expected.add(module + "/pom.xml"));
        var listing = new ProcessBuilder("git", "ls-tree", "-r", "--name-only", commit).directory(root.toFile()).start();
        String paths = new String(listing.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        if (listing.waitFor() != 0) throw new IllegalStateException("REPORT-BASELINE: Restore the pinned Git object before auditing historical evidence");
        for (String path : paths.split("\\R")) {
            boolean main = modules.stream().anyMatch(module -> path.startsWith(module + "/src/main/"));
            String tests = scope.equals("reporting-component") ? "atf-reporting" : "atf-tests";
            if ((main || path.startsWith(tests + "/src/test/")) && (path.endsWith(".java") || path.contains("/resources/"))) expected.add(path);
        }
        var findings = new ArrayList<BoundaryRules.Finding>();
        if (!expected.equals(observed.keySet())) findings.add(new BoundaryRules.Finding("REPORT-SOURCE-SCOPE", scope,
                "Incomplete historical owner closure", "Bind the exact selected owner inventory from its pinned Git tree."));
        var batch = new ProcessBuilder("git", "cat-file", "--batch").directory(root.toFile()).start();
        try (var requests = batch.getOutputStream(); var output = new java.io.BufferedInputStream(batch.getInputStream())) {
            for (String path : expected) {
                requests.write((commit + ':' + path + "\n").getBytes(java.nio.charset.StandardCharsets.UTF_8)); requests.flush();
                var header = new StringBuilder(); int next;
                while ((next = output.read()) != -1 && next != '\n') header.append((char)next);
                String[] parts = header.toString().split(" ");
                if (parts.length != 3 || !parts[1].equals("blob")) throw new IllegalStateException("Missing pinned input: " + path);
                byte[] bytes = output.readNBytes(Integer.parseInt(parts[2])); output.read();
                String digest = java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
                if (!digest.equals(observed.get(path))) findings.add(new BoundaryRules.Finding("REPORT-STALE", path,
                        "Historical bytes differ", "Restore the original qualified receipt; execute changed sources as a new release."));
            }
        }
        if (batch.waitFor() != 0) throw new IllegalStateException("Historical Git input audit failed");
        return List.copyOf(findings);
    }
}
