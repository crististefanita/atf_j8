package com.atf.governance.review.presentation;

import com.atf.governance.review.BundleReview;
import com.atf.governance.review.EvidenceFiles;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.BooleanNode;
import java.util.ArrayList;
import java.util.List;

/** Geometry admission is separate from application verdicts and cannot be replaced by a green badge. */
public final class RenderingReview {
    private RenderingReview() { }

    public static List<BundleReview.Finding> inspectReadingBudget(JsonNode review) {
        var findings = new ArrayList<BundleReview.Finding>(); var reading = review.path("metrics").path("reading");
        for (String field : List.of("detailWidth", "smallestActionWidth", "maxEvidenceInset")) {
            var value = reading.path(field); double measured = value.asDouble(Double.NaN);
            boolean bounded = field.equals("detailWidth") ? measured >= 760 : field.equals("smallestActionWidth") ? measured >= 600 : measured >= 0 && measured <= 100;
            if (!value.isNumber() || !Double.isFinite(measured) || !bounded)
                add(findings, "RAG-RENDER-READING", review.path("html").asText(), "Measure " + field
                        + " in every visible scenario at 1100 px: detail at least 760 px, Actions at least 600 px and cumulative evidence inset at most 100 px. Preserve hierarchy and complete values in the shared renderer.");
        }
        var surfaces = reading.path("surfaces");
        var headerLines = reading.path("maxStatusHeaderLines"); double lines = headerLines.asDouble(Double.NaN);
        if (!headerLines.isNumber() || !Double.isFinite(lines) || lines <= 0 || lines > 1.5)
            add(findings, "RAG-RENDER-HEADER", review.path("html").asText(), "Keep the complete Status header readable on one line; shrinking an evidence column into stacked syllables is not reclaimed reading width.");
        var kinds = new java.util.HashSet<String>();
        if (!surfaces.isArray() || surfaces.size() != 3)
            add(findings, "RAG-RENDER-SURFACES", review.path("html").asText(), "Measure the wrapper, detail and evidence surfaces for every scenario; a fitting document can conceal an internally scrolling flex layout.");
        for (var surface : surfaces) {
            if (!surface.path("kind").isTextual() || !java.util.Set.of("wrapper", "detail", "evidence").contains(surface.path("kind").asText())
                    || !kinds.add(surface.path("kind").asText()))
                add(findings, "RAG-RENDER-SURFACES", review.path("html").asText(), "Retain each named wrapper, detail and evidence surface exactly once.");
            double width = surface.path("width").asDouble(Double.NaN), scroll = surface.path("scroll").asDouble(Double.NaN);
            if (!surface.path("width").isNumber() || !surface.path("scroll").isNumber() || !Double.isFinite(width) || !Double.isFinite(scroll)
                    || width <= 0 || scroll < width - 1 || scroll > width + 1)
                add(findings, "RAG-RENDER-SURFACES", review.path("html").asText(), "Return the reclaimed width through normal flex flow; hidden or internal horizontal overflow is not a readability repair.");
        }
        return List.copyOf(findings);
    }

    public static List<BundleReview.Finding> inspectScenarioReviews(JsonNode review, JsonNode audit) {
        var findings = new ArrayList<BundleReview.Finding>();
        String path = review.path("html").asText("render-review.json");
        var expected = new java.util.HashMap<String,JsonNode>();
        for (var test : audit.path("cases")) {
            String identity = identity(test);
            if (identity.isEmpty() || expected.putIfAbsent(identity, test) != null)
                add(findings, "RAG-RENDER-SCENARIOS", path, "Retain unambiguous original audit class and method identities.");
        }
        var scenarios = review.path("scenarioReviews");
        if (!scenarios.isArray() || scenarios.size() != expected.size() || expected.isEmpty())
            add(findings, "RAG-RENDER-SCENARIOS", path, "Measure every original scenario exactly once; a fitting scenario cannot supply another scenario's geometry.");
        var parentCaptures = captures(review.path("captures"), path, findings);
        var observed = new java.util.HashSet<String>(); var scenarioCaptures = new java.util.HashSet<String>();
        for (var scenario : scenarios) {
            String identity = identity(scenario);
            if (!observed.add(identity) || !expected.containsKey(identity)) {
                add(findings, "RAG-RENDER-SCENARIOS", path, "Match each original scenario's class and method without duplicates or unrelated measurements.");
                continue;
            }
            if (!scenario.path("html").equals(review.path("html")) || !scenario.path("sha256").equals(review.path("sha256")))
                add(findings, "RAG-RENDER-BINDING", path, "Bind every scenario measurement to the same original selected HTML and SHA-256 as its engine review.");
            var selected = ((com.fasterxml.jackson.databind.node.ObjectNode)audit).deepCopy();
            selected.putArray("cases").add(expected.get(identity));
            findings.addAll(inspect(scenario, selected));
            findings.addAll(inspectReadingBudget(scenario));
            var reading = scenario.path("metrics").path("reading");
            var targets = reading.path("targetDetails"); var expandedTargets = reading.path("expandedTargetDetails");
            if (!nonnegativeInteger(targets) || !nonnegativeInteger(expandedTargets) || targets.intValue() != expandedTargets.intValue())
                add(findings, "RAG-RENDER-TARGETS", path, "Measure nonnegative integer targetDetails and expandedTargetDetails for " + identity
                        + "; open every actual Target details disclosure before recording scenario geometry and captures.");
            findings.addAll(inspectComparisonCoverage(scenario, selected));
            var childCaptures = captures(scenario.path("captures"), path, findings);
            if (!parentCaptures.containsAll(childCaptures))
                add(findings, "RAG-RENDER-CAPTURE", path, "Reference only original captures retained by this engine review.");
            scenarioCaptures.addAll(childCaptures);
        }
        if (!observed.equals(expected.keySet()))
            add(findings, "RAG-RENDER-SCENARIOS", path, "Reconcile the exact original scenario inventory before retaining the engine review.");
        if (!scenarioCaptures.equals(parentCaptures))
            add(findings, "RAG-RENDER-CAPTURE", path, "Reconcile the exact union of scenario captures with the engine review captures.");
        return List.copyOf(findings);
    }

    private static String identity(JsonNode scenario) {
        var type = scenario.path("testClass"); var method = scenario.path("method");
        if (!type.isTextual() || type.asText().isBlank() || !method.isTextual() || method.asText().isBlank()) return "";
        String name = type.asText();
        return name.substring(name.lastIndexOf('.') + 1) + '#' + method.asText();
    }

    private static java.util.Set<String> captures(JsonNode captures, String path, List<BundleReview.Finding> findings) {
        var names = new java.util.HashSet<String>();
        if (!captures.isArray() || captures.isEmpty())
            add(findings, "RAG-RENDER-CAPTURE", path, "Retain the original viewport captures for every scenario.");
        for (var capture : captures)
            if (!capture.isTextual() || capture.asText().isBlank() || !names.add(capture.asText()))
                add(findings, "RAG-RENDER-CAPTURE", path, "Name every original viewport capture exactly once in its review.");
        return names;
    }

    public static List<BundleReview.Finding> inspect(JsonNode review, JsonNode audit) {
        var findings = new ArrayList<BundleReview.Finding>();
        String path = review.path("html").asText("render-review.json");
        var metrics = review.path("metrics");
        if (!review.path("status").asText().equals("PASS") || !review.path("sourceValuesMatched").equals(BooleanNode.TRUE)
                || !review.path("actionValuesMatched").equals(BooleanNode.TRUE)
                || !integerEquals(metrics.path("pageWidth"), 1100) || !metrics.path("pageScrollWidth").isIntegralNumber()
                || !metrics.path("pageScrollWidth").canConvertToInt() || metrics.path("pageScrollWidth").asInt() <= 0 || metrics.path("pageScrollWidth").asInt() > 1100)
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
        var findings = new ArrayList<>(inspectComparisonCoverage(review, audit));
        String path = review.path("html").asText("render-review.json");
        if (!review.path("captures").isArray() || review.path("captures").isEmpty())
            add(findings, "RAG-RENDER-CAPTURE", path, "Preserve the actual TAB MCP viewport captures in the external evidence bundle.");
        for (var capture : review.path("captures")) {
            var image = javax.imageio.ImageIO.read(EvidenceFiles.resolve(bundle, capture.asText()).toFile());
            if (image == null || image.getWidth() != 1100 || image.getHeight() != 900)
                add(findings, "RAG-RENDER-CAPTURE", path, "Retain original readable PNG captures at 1100 by 900; metadata alone cannot establish their dimensions.");
        }
        return List.copyOf(findings);
    }

    private static List<BundleReview.Finding> inspectComparisonCoverage(JsonNode review, JsonNode audit) {
        var findings = new ArrayList<BundleReview.Finding>();
        String path = review.path("html").asText("render-review.json"); int checkpoints = 0, comparisons = 0;
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            if (event.path("kind").asText().equals("VALIDATION")) checkpoints++;
            comparisons += event.path("comparisons").size();
            for (var exchange : event.path("exchanges")) comparisons += exchange.path("comparisons").size();
        }
        if (!integerEquals(review.path("checkpointRows"), checkpoints) || !integerEquals(review.path("comparisonRows"), comparisons))
            add(findings, "RAG-RENDER-COMPARISONS", path, "Reconcile every checkpoint and UI/API comparison with the original audit, not a sampled disclosure.");
        return List.copyOf(findings);
    }

    private static boolean integerEquals(JsonNode value, int expected) {
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() == expected;
    }

    private static boolean nonnegativeInteger(JsonNode value) {
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() >= 0;
    }

    private static void add(List<BundleReview.Finding> findings, String rule, String path, String repair) {
        findings.add(new BundleReview.Finding(rule, path, "Repair hint: " + repair
                + " Owner: docs/Reporting.md#actions-readability. Recheck: mvn -pl atf-governance -am verify."));
    }
}
