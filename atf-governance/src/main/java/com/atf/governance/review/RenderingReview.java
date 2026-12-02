package com.atf.governance.review;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import java.util.ArrayList;
import java.util.List;

/** Geometry admission is separate from application verdicts and cannot be replaced by a green badge. */
public final class RenderingReview {
    private RenderingReview() { }

    public static List<BundleReview.Finding> inspect(JsonNode review, JsonNode audit) {
        var findings = new ArrayList<BundleReview.Finding>();
        String path = review.path("html").asText("render-review.json");
        var metrics = review.path("metrics");
        if (!review.path("status").asText().equals("PASS") || !review.path("sourceValuesMatched").equals(BooleanNode.TRUE)
                || !review.path("actionValuesMatched").equals(BooleanNode.TRUE)
                || !integerEquals(metrics.path("pageWidth"), 1100) || !integerEquals(metrics.path("pageScrollWidth"), 1100))
            add(findings, "RAG-RENDER-PAGE", path, "Require the actual 1100 px viewport, source reconciliation and a fitting document.");
        int expected = 0;
        long observed = 0;
        for (var test : audit.path("cases")) for (var event : test.path("events"))
            if (event.path("kind").asText().equals("ACTION")) expected++;
        var tables = metrics.path("actionTables");
        if (!tables.isArray() || tables.isEmpty()) add(findings, "RAG-RENDER-ACTIONS", path, "Open every Actions disclosure before measuring its rows.");
        for (var table : tables) {
            observed += table.path("rowCount").asInt();
            double available = table.path("available").asDouble(), width = table.path("width").asDouble(), scroll = table.path("scroll").asDouble();
            if (!table.path("available").isNumber() || !table.path("width").isNumber() || !table.path("scroll").isNumber()
                    || !Double.isFinite(available) || !Double.isFinite(width) || !Double.isFinite(scroll)
                    || available <= 0 || width <= 0 || scroll < width - 1 || width > available + 1 || scroll > available + 1
                    || !table.path("rowCount").isIntegralNumber() || !table.path("rowCount").canConvertToInt() || table.path("rowCount").asInt() <= 0
                    || !integerEquals(table.path("columns"), 6) || !integerEquals(table.path("clippedCells"), 0))
                add(findings, "RAG-RENDER-FIT", path, "Repair the published renderer; shrinking the viewport, hiding overflow or omitting columns cannot establish readable actions.");
        }
        if (expected == 0 || observed != expected || !integerEquals(review.path("actionRows"), expected))
            add(findings, "RAG-RENDER-COVERAGE", path, "Match every authored ACTION row exactly once; a single fitting checkpoint cannot certify the report.");
        return List.copyOf(findings);
    }

    public static List<BundleReview.Finding> inspectCaptures(java.nio.file.Path bundle, JsonNode review, JsonNode audit) throws Exception {
        var findings = new ArrayList<BundleReview.Finding>();
        String path = review.path("html").asText("render-review.json"); int checkpoints = 0, comparisons = 0;
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            if (event.path("kind").asText().equals("VALIDATION")) checkpoints++;
            comparisons += event.path("comparisons").size();
            for (var exchange : event.path("exchanges")) comparisons += exchange.path("comparisons").size();
        }
        if (!integerEquals(review.path("checkpointRows"), checkpoints) || !integerEquals(review.path("comparisonRows"), comparisons))
            add(findings, "RAG-RENDER-COMPARISONS", path, "Reconcile every checkpoint and UI/API comparison with the original audit, not a sampled disclosure.");
        if (!review.path("captures").isArray() || review.path("captures").isEmpty())
            add(findings, "RAG-RENDER-CAPTURE", path, "Preserve the actual TAB MCP viewport captures in the external evidence bundle.");
        for (var capture : review.path("captures")) {
            var image = javax.imageio.ImageIO.read(EvidenceFiles.resolve(bundle, capture.asText()).toFile());
            if (image == null || image.getWidth() != 1100 || image.getHeight() != 900)
                add(findings, "RAG-RENDER-CAPTURE", path, "Retain original readable PNG captures at 1100 by 900; metadata alone cannot establish their dimensions.");
        }
        return List.copyOf(findings);
    }

    private static boolean integerEquals(JsonNode value, int expected) {
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() == expected;
    }

    private static void add(List<BundleReview.Finding> findings, String rule, String path, String repair) {
        findings.add(new BundleReview.Finding(rule, path, "Repair hint: " + repair
                + " Owner: docs/Reporting.md#actions-readability. Recheck: mvn -pl atf-governance -am verify."));
    }
}
