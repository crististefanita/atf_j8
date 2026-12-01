package com.atf.governance;

import com.atf.core.RunConfiguration;
import com.atf.rag.BundleReview;
import com.atf.rag.EvidenceFiles;
import com.atf.rag.ReleasePolicy;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ArtifactReleaseTest {
    @Test public void onlyTheLatestTwoIdentifiedEvidenceReleasesRemain() throws Exception {
        Path root = RunConfiguration.findRoot(), releases = root.resolve("artifacts/releases");
        var index = new ObjectMapper().readTree(releases.resolve("index.json").toFile());
        var planned = new ArrayList<ReleasePolicy.Release>(); var ids = new HashSet<String>();
        for (var item : index.path("releases")) {
            String id = item.asText(); Assertions.assertTrue(ids.add(id));
            var manifest = new ObjectMapper().readTree(EvidenceFiles.resolve(releases, id + "/release.json").toFile());
            var hashes = manifest.path("files").fields();
            while (hashes.hasNext()) {
                var entry = hashes.next(); Assertions.assertEquals(entry.getValue().asText(),
                        EvidenceFiles.digest(EvidenceFiles.resolve(releases.resolve(id), entry.getKey())),
                        "RELEASE-INTEGRITY: Repair hint: restore original bytes before admitting or rotating a bundle.");
            }
            planned.add(new ReleasePolicy.Release(id, manifest.path("capturedAt").asText(), true));
        }
        var actual = new HashSet<String>();
        try (var directories = Files.list(releases)) { directories.filter(Files::isDirectory).forEach(path -> actual.add(path.getFileName().toString())); }
        Assertions.assertEquals(ids, actual, "RELEASE-LAYOUT: Repair hint: preserve diagnostics separately and retain only declared release folders.");
        Assertions.assertEquals(2, ids.size()); Assertions.assertEquals(ids, new HashSet<>(ReleasePolicy.retain(planned)));
        Assertions.assertTrue(ids.contains(index.path("current").asText()));
        var verdict = BundleReview.review(root, releases.resolve(index.path("current").asText()), true);
        Assertions.assertEquals("PASS", verdict.status(), verdict.findings().toString());
    }

    @Test public void renderingAndPairedDocumentationReviewsBindTheActualFiles() throws Exception {
        Path root = RunConfiguration.findRoot(); var mapper = new ObjectMapper();
        var index = mapper.readTree(root.resolve("artifacts/releases/index.json").toFile());
        Path release = root.resolve("artifacts/releases/" + index.path("current").asText());
        var render = mapper.readTree(release.resolve("render-review.json").toFile());
        Assertions.assertEquals("TAB_MCP", render.path("method").asText());
        Assertions.assertEquals(1100, render.path("viewportWidth").asInt());
        Assertions.assertEquals(12, render.path("reports").size()); var reports = new HashSet<String>();
        for (var item : render.path("reports")) {
            String file = item.path("html").asText(); Assertions.assertTrue(reports.add(file));
            Assertions.assertEquals(EvidenceFiles.digest(EvidenceFiles.resolve(release, file)), item.path("sha256").asText());
            Assertions.assertTrue(item.path("checkpointRows").asInt() > 0);
            Assertions.assertTrue(List.of("PASS", "PARTIAL").contains(item.path("status").asText()));
        }
        var pair = mapper.readTree(release.resolve("documentation-parity.json").toFile());
        Assertions.assertEquals("TranslationRules", pair.path("tool").asText());
        Assertions.assertEquals(0, pair.path("exitCode").asInt(-1));
        Assertions.assertTrue(pair.path("output").asText().startsWith("PASSED:"));
        var documents = new HashSet<String>();
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                String relative = root.relativize(file).toString().replace('\\', '/');
                if (relative.contains("/target/") || relative.startsWith(".git/") || relative.startsWith("artifacts/runs/")) continue;
                documents.add(relative); var row = pair.path("documents").path(relative); String actual = EvidenceFiles.digest(file);
                Assertions.assertTrue(actual.equals(row.path("enSha256").asText()) || actual.equals(row.path("roSha256").asText()),
                        "DOC-PAIR-STALE: Repair hint: rerun the paired audit against changed maintained Markdown before retaining its receipt: " + relative);
            }
        }
        var declared = new HashSet<String>(); pair.path("documents").fieldNames().forEachRemaining(declared::add);
        Assertions.assertEquals(documents, declared);
    }
}
