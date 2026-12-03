package com.atf.governance.review;

import atf.governance.evidence.GitPinnedFiles;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.TreeMap;

/** Current source is checked independently from its immutable committed baseline. */
final class PinnedSource {
    private PinnedSource() { }

    static List<String> differences(Path root, String commit, JsonNode inputs) throws Exception {
        var expected = new TreeMap<String,String>();
        inputs.fields().forEachRemaining(entry -> expected.put(entry.getKey(), entry.getValue().asText()));
        return GitPinnedFiles.verify(root, commit, expected,
                new GitPinnedFiles.Policy(GitPinnedFiles.Mode.CURRENT, 512, 32 * 1024 * 1024, Duration.ofSeconds(30)))
                .stream().map(GitPinnedFiles.Finding::path).toList();
    }
}
