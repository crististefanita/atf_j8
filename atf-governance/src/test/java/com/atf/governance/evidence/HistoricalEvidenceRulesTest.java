package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class HistoricalEvidenceRulesTest {
    @TempDir Path root;

    @Test public void aMovedLivePathDoesNotInvalidateItsOriginalCommittedBytes() throws Exception {
        Path old = root.resolve("old-owner/Test.java"); Files.createDirectories(old.getParent()); Files.writeString(old, "owned original\n");
        String hash = CanonicalFiles.digest(old), commit = commit();
        Path next = root.resolve("application/Test.java"); Files.createDirectories(next.getParent()); Files.move(old, next);
        Assertions.assertTrue(HistoricalEvidenceRules.inspect(root, commit, Map.of("old-owner/Test.java", hash)).isEmpty());
        Files.writeString(next, "changed current source\n");
        Assertions.assertTrue(HistoricalEvidenceRules.inspect(root, commit, Map.of("old-owner/Test.java", hash)).isEmpty(),
                "Historical byte proof must not be relabeled as current application acceptance.");
    }

    @Test public void rehashedReplacementsAndMissingPinnedFilesRetainAnOwnedRefusal() throws Exception {
        Path source = root.resolve("Source.java"); Files.writeString(source, "original\n");
        String original = CanonicalFiles.digest(source), commit = commit();
        Files.writeString(source, "replacement\n");
        assertRefusal(commit, Map.of("Source.java", CanonicalFiles.digest(source)), "Source.java");
        assertRefusal(commit, Map.of("Missing.java", original), "Missing.java");
        Assertions.assertTrue(HistoricalEvidenceRules.inspect(root, commit, Map.of("Source.java", original)).isEmpty());
    }

    @Test public void malformedBaselinesAndEscapingPathsFailBeforeHistoricalReading() throws Exception {
        assertRefusal("not-a-commit", Map.of("Source.java", "a".repeat(64)), "release.json");
        for (String name : List.of("../Source.java", "/Source.java", "dir//Source.java", "dir\\Source.java", "Source.java\nextra"))
            assertRefusal("a".repeat(40), Map.of(name, "a".repeat(64)), name);
    }

    private void assertRefusal(String commit, Map<String,String> inputs, String path) throws Exception {
        var findings = HistoricalEvidenceRules.inspect(root, commit, inputs);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("REPORT-HISTORICAL-BASELINE")
                && row.path().equals(path) && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings.toString());
    }

    private String commit() throws Exception {
        git("init", "-q"); git("add", ".");
        git("-c", "user.name=Evidence Fixture", "-c", "user.email=evidence@example.invalid", "-c", "commit.gpgsign=false", "commit", "-qm", "Pin source");
        return git("rev-parse", "HEAD").strip();
    }

    private String git(String... args) throws Exception {
        var command = new java.util.ArrayList<String>(); command.add("git"); command.addAll(List.of(args));
        var process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
        Assertions.assertEquals(0, process.waitFor(), output); return output;
    }
}
