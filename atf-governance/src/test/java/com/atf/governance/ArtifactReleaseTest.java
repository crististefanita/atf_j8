package com.atf.governance;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.HistoricalEvidenceRules;
import com.atf.rag.BundleReview;
import com.atf.rag.EvidenceFiles;
import com.atf.rag.ReleasePolicy;
import com.atf.rag.RenderingReview;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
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
            var inputs = new java.util.LinkedHashMap<String,String>();
            manifest.path("sourceInputs").fields().forEachRemaining(entry -> inputs.put(entry.getKey(), entry.getValue().asText()));
            var baseline = HistoricalEvidenceRules.inspect(root, manifest.path("sourceCommit").asText(), inputs);
            Assertions.assertTrue(baseline.isEmpty(), baseline.toString());
            planned.add(new ReleasePolicy.Release(id, manifest.path("capturedAt").asText(), true));
        }
        Path reports = root.resolve("artifacts/reports");
        var retainedReview = new ObjectMapper().readTree(reports.resolve("verification/retained-admission.json").toFile());
        var retainedFiles = retainedReview.path("Files");
        Assertions.assertTrue(retainedFiles.isObject() && !retainedFiles.isEmpty() && retainedFiles.has("documentation-parity.json"),
                "RETAINED-REVIEW-INTEGRITY: Repair hint: preserve the captured nonempty inventory, including its original documentation audit.");
        var captured = retainedFiles.fields();
        while (captured.hasNext()) {
            var entry = captured.next();
            String path = entry.getKey().equals("documentation-parity.json")
                    ? "verification/retained-documentation-parity.json" : entry.getKey();
            Assertions.assertEquals(entry.getValue().asText(), EvidenceFiles.digest(EvidenceFiles.resolve(reports, path)),
                    "RETAINED-REVIEW-INTEGRITY: Repair hint: restore captured bytes at the documented archive path; rewriting an old hash does not qualify changed input: " + entry.getKey());
        }
        var actual = new HashSet<String>();
        try (var directories = Files.list(releases)) { directories.filter(Files::isDirectory).forEach(path -> actual.add(path.getFileName().toString())); }
        Assertions.assertEquals(ids, actual, "RELEASE-LAYOUT: Repair hint: preserve diagnostics separately and retain only declared release folders.");
        Assertions.assertEquals(2, ids.size()); Assertions.assertEquals(ids, new HashSet<>(ReleasePolicy.retain(planned)));
        Assertions.assertTrue(ids.contains(index.path("current").asText()));
        Path retained = releases.resolve(index.path("current").asText());
        var historical = BundleReview.review(root, retained, false);
        Assertions.assertEquals("PASS", historical.status(), historical.findings().toString());
        var current = BundleReview.review(root, retained, true);
        Assertions.assertEquals("BLOCKED", current.status(),
                "RAG-FRESHNESS: Repair hint: qualify changed execution inputs; historical success cannot accept the new root POM.");
        Assertions.assertTrue(current.findings().stream().anyMatch(finding -> finding.rule().equals("RAG-STALE")
                && finding.path().equals("pom.xml") && !finding.hint().isBlank()), current.findings().toString());
        var stalePaths = current.findings().stream().filter(finding -> finding.rule().equals("RAG-STALE"))
                .map(BundleReview.Finding::path).collect(java.util.stream.Collectors.toSet());
        Assertions.assertEquals(java.util.Set.of("pom.xml", "lib/library-provenance.json"), stalePaths,
                "RAG-MIGRATION-SCOPE: Repair hint: investigate any additional execution drift; this migration is not a general release waiver.");
        var original = new ObjectMapper().readTree(retained.resolve("release.json").toFile()).path("sourceInputs");
        Assertions.assertFalse(original.path("pom.xml").asText().equals(EvidenceFiles.digest(root.resolve("pom.xml"))),
                "RAG-PROVENANCE: Repair hint: preserve the old manifest; rehashing a changed POM is not fresh acceptance.");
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
            Assertions.assertEquals("PASS", item.path("status").asText(),
                    "RENDER-STATUS: Repair hint: qualify the current selected originals; a partial review cannot establish Actions fit.");
            Assertions.assertTrue(item.path("sourceValuesMatched").asBoolean(),
                    "RENDER-VALUES: Repair hint: compare every visible UI/API comparison cell with the authored audit in TAB MCP; a screenshot or green badge alone is insufficient.");
            var audit = mapper.readTree(EvidenceFiles.resolve(release, file.substring(0, file.lastIndexOf('/') + 1) + "audit.json").toFile());
            var geometry = RenderingReview.inspect(item, audit);
            Assertions.assertTrue(geometry.isEmpty(), geometry.toString());
            int rows = 0, checkpoints = 0;
            for (var test : audit.path("cases")) for (var event : test.path("events")) {
                if (event.path("kind").asText().equals("VALIDATION")) checkpoints++;
                rows += event.path("comparisons").size();
                for (var exchange : event.path("exchanges")) rows += exchange.path("comparisons").size();
            }
            Assertions.assertEquals(rows, item.path("comparisonRows").asInt(-1),
                    "RENDER-COVERAGE: Repair hint: retain the complete visible comparison inventory, including inline tables and default-collapsed disclosures.");
            Assertions.assertEquals(checkpoints, item.path("checkpointRows").asInt(-1));
            Assertions.assertFalse(item.path("captures").isEmpty(),
                    "RENDER-CAPTURE: Repair hint: retain an actual TAB MCP viewport capture beside the measured comparison review.");
            for (var capture : item.path("captures")) {
                var image = javax.imageio.ImageIO.read(EvidenceFiles.resolve(release, capture.asText()).toFile());
                Assertions.assertNotNull(image, "RENDER-CAPTURE: Repair hint: restore a readable original viewport image.");
                Assertions.assertEquals(1100, image.getWidth()); Assertions.assertEquals(900, image.getHeight());
            }
            Assertions.assertEquals(1100, item.path("metrics").path("pageWidth").asInt());
            Assertions.assertTrue(item.path("metrics").path("pageScrollWidth").asInt(Integer.MAX_VALUE) <= 1100,
                    "RENDER-PAGE: Repair hint: remove document-level horizontal overflow before retaining the review.");
            Assertions.assertFalse(item.path("metrics").path("actionTables").isEmpty(),
                    "RENDER-ACTIONS: Repair hint: open and measure an actual action disclosure; closed tables cannot establish readable actions.");
        }
        var selectedReports = new HashSet<String>();
        var manifest = mapper.readTree(release.resolve("release.json").toFile());
        for (var engine : manifest.path("engines")) for (var invocation : engine.path("invocations"))
            selectedReports.add(invocation.path("html").asText());
        Assertions.assertEquals(selectedReports, reports,
                "RENDER-SELECTION: Repair hint: review the exact retained native selection; unrelated HTML cannot substitute for a missing scenario.");
        var pair = mapper.readTree(root.resolve(com.atf.rag.ReviewInputs.DOCUMENTATION).toFile());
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
