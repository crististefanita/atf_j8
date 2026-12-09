package com.atf.governance.review;

import com.atf.governance.review.presentation.RenderingReview;
import com.atf.api.JsonEvidence;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class RenderingReviewTest {
    @Test public void aFittingTableMustAlsoRetainAMeasuredReadingBudget() {
        var review = JsonEvidence.object().put("html", "playwright/extent-report.html");
        var reading = review.putObject("metrics").putObject("reading");
        reading.put("detailWidth", 790).put("smallestActionWidth", 630).put("maxEvidenceInset", 90).put("maxStatusHeaderLines", 1);
        var surfaces = reading.putArray("surfaces");
        for (String kind : java.util.List.of("wrapper", "detail", "evidence"))
            surfaces.addObject().put("kind", kind).put("width", 790).put("scroll", 790);
        Assertions.assertTrue(RenderingReview.inspectReadingBudget(review).isEmpty());
        var stacked = review.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) stacked.path("metrics").path("reading")).put("maxStatusHeaderLines", 3);
        Assertions.assertTrue(RenderingReview.inspectReadingBudget(stacked).stream().anyMatch(row -> row.rule().equals("RAG-RENDER-HEADER")));
        var overflow = review.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) overflow.path("metrics").path("reading").path("surfaces").get(0)).put("scroll", 1030);
        Assertions.assertTrue(RenderingReview.inspectReadingBudget(overflow).stream().anyMatch(row -> row.rule().equals("RAG-RENDER-SURFACES")));
        for (String field : java.util.List.of("detailWidth", "smallestActionWidth", "maxEvidenceInset")) {
            var invalid = review.deepCopy(); var values = (com.fasterxml.jackson.databind.node.ObjectNode) invalid.path("metrics").path("reading");
            values.put(field, field.equals("maxEvidenceInset") ? 101 : 1);
            Assertions.assertTrue(RenderingReview.inspectReadingBudget(invalid).stream().anyMatch(row -> row.rule().equals("RAG-RENDER-READING")));
            values.remove(field); Assertions.assertFalse(RenderingReview.inspectReadingBudget(invalid).isEmpty());
        }
        Assertions.assertTrue(RenderingReview.inspectReadingBudget(review).isEmpty());
    }

    @Test public void sharedGeometryRequiresEveryOriginalScenarioAndEveryNamedSurface() {
        var audit = scenarioAudit(); var review = scenarioReview();
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(review, audit).isEmpty());

        var omitted = review.deepCopy();
        ((com.fasterxml.jackson.databind.node.ArrayNode) omitted.path("scenarioReviews")).remove(1);
        assertScenarioFinding(omitted, audit, "RAG-RENDER-SCENARIOS");
        ((com.fasterxml.jackson.databind.node.ArrayNode) omitted.path("scenarioReviews")).add(review.path("scenarioReviews").get(1).deepCopy());
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(omitted, audit).isEmpty());

        var duplicate = review.deepCopy();
        ((com.fasterxml.jackson.databind.node.ArrayNode) duplicate.path("scenarioReviews")).set(1, duplicate.path("scenarioReviews").get(0).deepCopy());
        assertScenarioFinding(duplicate, audit, "RAG-RENDER-SCENARIOS");
        ((com.fasterxml.jackson.databind.node.ArrayNode) duplicate.path("scenarioReviews")).set(1, review.path("scenarioReviews").get(1).deepCopy());
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(duplicate, audit).isEmpty());

        var missingSurface = review.deepCopy(); var surfaces = scenarioSurfaces(missingSurface, 1);
        var evidence = surfaces.remove(2);
        assertScenarioFinding(missingSurface, audit, "RAG-RENDER-SURFACES");
        surfaces.add(evidence);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missingSurface, audit).isEmpty());

        var duplicateSurface = review.deepCopy();
        var detail = (com.fasterxml.jackson.databind.node.ObjectNode) scenarioSurfaces(duplicateSurface, 1).get(1);
        detail.put("kind", "wrapper");
        assertScenarioFinding(duplicateSurface, audit, "RAG-RENDER-SURFACES");
        detail.put("kind", "detail");
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(duplicateSurface, audit).isEmpty());

        var overflow = review.deepCopy();
        var internal = (com.fasterxml.jackson.databind.node.ObjectNode) scenarioSurfaces(overflow, 1).get(2);
        internal.put("scroll", 1000);
        assertScenarioFinding(overflow, audit, "RAG-RENDER-SURFACES");
        internal.put("scroll", 790);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(overflow, audit).isEmpty());
    }

    @Test public void scenarioGeometryCannotBorrowAnotherCasesCountsHtmlOrCaptures() {
        var audit = scenarioAudit(); var review = scenarioReview();
        var counts = review.deepCopy(); var first = (com.fasterxml.jackson.databind.node.ObjectNode) counts.path("scenarioReviews").get(0);
        first.put("comparisonRows", 4);
        assertScenarioFinding(counts, audit, "RAG-RENDER-COMPARISONS");
        first.put("comparisonRows", 3);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(counts, audit).isEmpty());

        var binding = review.deepCopy(); first = (com.fasterxml.jackson.databind.node.ObjectNode) binding.path("scenarioReviews").get(0);
        first.put("html", "another/extent-report.html");
        assertScenarioFinding(binding, audit, "RAG-RENDER-BINDING");
        first.put("html", review.path("html").asText()).put("sha256", "b".repeat(64));
        assertScenarioFinding(binding, audit, "RAG-RENDER-BINDING");
        first.put("sha256", review.path("sha256").asText());
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(binding, audit).isEmpty());

        var foreignCapture = review.deepCopy();
        var captures = (com.fasterxml.jackson.databind.node.ArrayNode) foreignCapture.path("scenarioReviews").get(1).path("captures");
        captures.set(0, com.fasterxml.jackson.databind.node.TextNode.valueOf("foreign.png"));
        assertScenarioFinding(foreignCapture, audit, "RAG-RENDER-CAPTURE");
        captures.set(0, com.fasterxml.jackson.databind.node.TextNode.valueOf("two.png"));
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(foreignCapture, audit).isEmpty());

        var unusedCapture = review.deepCopy();
        ((com.fasterxml.jackson.databind.node.ArrayNode) unusedCapture.path("captures")).add("unreviewed.png");
        assertScenarioFinding(unusedCapture, audit, "RAG-RENDER-CAPTURE");
        ((com.fasterxml.jackson.databind.node.ArrayNode) unusedCapture.path("captures")).remove(2);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(unusedCapture, audit).isEmpty());
    }

    @Test public void everyScenarioMeasuresAndExpandsAllTargetDetailsBeforeAdmission() {
        var audit = scenarioAudit(); var review = scenarioReview();
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(review, audit).isEmpty());
        for (String field : java.util.List.of("targetDetails", "expandedTargetDetails")) {
            var missing = review.deepCopy();
            var reading = (com.fasterxml.jackson.databind.node.ObjectNode) missing.path("scenarioReviews").get(1).path("metrics").path("reading");
            reading.remove(field);
            assertScenarioFinding(missing, audit, "RAG-RENDER-TARGETS");
            reading.put(field, 2);
            Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missing, audit).isEmpty());

            reading.put(field, 2.5);
            assertScenarioFinding(missing, audit, "RAG-RENDER-TARGETS");
            reading.put(field, 2);
            Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missing, audit).isEmpty());
            reading.put(field, -1);
            assertScenarioFinding(missing, audit, "RAG-RENDER-TARGETS");
            reading.put(field, 2);
            Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missing, audit).isEmpty());
            reading.put(field, "2");
            assertScenarioFinding(missing, audit, "RAG-RENDER-TARGETS");
            reading.put(field, 2);
            Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missing, audit).isEmpty());
            reading.put(field, 4_294_967_298L);
            assertScenarioFinding(missing, audit, "RAG-RENDER-TARGETS");
            reading.put(field, 2);
            Assertions.assertTrue(RenderingReview.inspectScenarioReviews(missing, audit).isEmpty());
        }
        var closed = review.deepCopy();
        var reading = (com.fasterxml.jackson.databind.node.ObjectNode) closed.path("scenarioReviews").get(1).path("metrics").path("reading");
        reading.put("expandedTargetDetails", 1);
        assertScenarioFinding(closed, audit, "RAG-RENDER-TARGETS");
        reading.put("expandedTargetDetails", 2);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(closed, audit).isEmpty());
        reading.put("targetDetails", 0).put("expandedTargetDetails", 0);
        Assertions.assertTrue(RenderingReview.inspectScenarioReviews(closed, audit).isEmpty(), "A measured zero is valid when this scenario has no Target details disclosures.");
    }

    private static void assertScenarioFinding(com.fasterxml.jackson.databind.JsonNode review, com.fasterxml.jackson.databind.JsonNode audit, String rule) {
        var findings = RenderingReview.inspectScenarioReviews(review, audit);
        Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.rule().equals(rule)), findings.toString());
    }

    private static com.fasterxml.jackson.databind.node.ArrayNode scenarioSurfaces(com.fasterxml.jackson.databind.JsonNode review, int index) {
        return (com.fasterxml.jackson.databind.node.ArrayNode) review.path("scenarioReviews").get(index).path("metrics").path("reading").path("surfaces");
    }

    private static com.fasterxml.jackson.databind.JsonNode scenarioAudit() {
        return JsonEvidence.read("{\"cases\":[{\"testClass\":\"One\",\"method\":\"works\",\"events\":[{\"kind\":\"ACTION\"},{\"kind\":\"ACTION\"},{\"kind\":\"VALIDATION\",\"comparisons\":[{},{}],\"exchanges\":[{\"comparisons\":[{}]}]}]},{\"testClass\":\"Two\",\"method\":\"checks\",\"events\":[{\"kind\":\"ACTION\"},{\"kind\":\"VALIDATION\",\"comparisons\":[{}]}]}]}");
    }

    private static com.fasterxml.jackson.databind.node.ObjectNode scenarioReview() {
        var review = JsonEvidence.object().put("html", "playwright/extent-report.html").put("sha256", "a".repeat(64));
        review.putArray("captures").add("one.png").add("two.png"); var scenarios = review.putArray("scenarioReviews");
        for (int index = 0; index < 2; index++) {
            int actions = index == 0 ? 2 : 1;
            var scenario = scenarios.addObject().put("testClass", index == 0 ? "p.One" : "p.Two").put("method", index == 0 ? "works" : "checks")
                    .put("html", review.path("html").asText()).put("sha256", review.path("sha256").asText()).put("status", "PASS")
                    .put("sourceValuesMatched", true).put("actionValuesMatched", true).put("actionRows", actions)
                    .put("checkpointRows", 1).put("comparisonRows", index == 0 ? 3 : 1);
            scenario.putArray("captures").add(index == 0 ? "one.png" : "two.png");
            var metrics = scenario.putObject("metrics").put("pageWidth", 1100).put("pageScrollWidth", 1098);
            metrics.putArray("actionTables").addObject().put("available", 630).put("width", 630).put("scroll", 630)
                    .put("columns", 6).put("clippedCells", 0).put("rowCount", actions);
            var reading = metrics.putObject("reading").put("detailWidth", 790).put("smallestActionWidth", 630)
                    .put("maxEvidenceInset", 90).put("maxStatusHeaderLines", 1).put("targetDetails", 2).put("expandedTargetDetails", 2);
            var surfaces = reading.putArray("surfaces");
            for (String kind : java.util.List.of("wrapper", "detail", "evidence"))
                surfaces.addObject().put("kind", kind).put("width", 790).put("scroll", 790);
        }
        return review;
    }
    private static final String VALID = "{\"html\":\"playwright/Case/extent-report.html\",\"status\":\"PASS\",\"sourceValuesMatched\":true,\"actionValuesMatched\":true,\"actionRows\":2,\"metrics\":{\"pageWidth\":1100,\"pageScrollWidth\":1100,\"actionTables\":[{\"available\":440,\"width\":440,\"scroll\":440,\"columns\":6,\"clippedCells\":0,\"rowCount\":2}]}}";
    private static final String AUDIT = "{\"cases\":[{\"events\":[{\"kind\":\"ACTION\"},{\"kind\":\"ACTION\"},{\"kind\":\"VALIDATION\"}]}]}";

    @Test public void actualGeometryPassesAndARealRepairClearsTheOwnedFinding() {
        var audit = JsonEvidence.read(AUDIT);
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID), audit).isEmpty());
        for (String mutation : new String[]{VALID.replace("\"scroll\":440", "\"scroll\":456"),
                VALID.replace("\"width\":440", "\"width\":456"), VALID.replace("\"columns\":6", "\"columns\":5"),
                VALID.replace("\"clippedCells\":0", "\"clippedCells\":1"), VALID.replace("\"width\":440", "\"width\":0"),
                VALID.replace("\"scroll\":440", "\"scroll\":-1"), VALID.replace("\"rowCount\":2", "\"rowCount\":-1"),
                VALID.replace("\"width\":440", "\"width\":\"440\""), VALID.replace("\"rowCount\":2", "\"rowCount\":2.5"),
                VALID.replace("\"columns\":6", "\"columns\":6.2"), VALID.replace("\"columns\":6", "\"columns\":4294967302")}) {
            var findings = RenderingReview.inspect(JsonEvidence.read(mutation), audit);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("RAG-RENDER-FIT") && row.path().equals("playwright/Case/extent-report.html")), findings.toString());
            Assertions.assertTrue(findings.stream().allMatch(row -> row.hint().contains("Owner: docs/Reporting.md#actions-readability") && row.hint().contains("Recheck:")));
        }
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID), audit).isEmpty());
    }

    @Test public void partialOrClosedOrIncompleteEvidenceCannotBorrowAPassingBadge() {
        var audit = JsonEvidence.read(AUDIT);
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"rowCount\":2", "\"rowCount\":1")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-COVERAGE")));
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"actionTables\":[{", "\"unused\":[{")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-ACTIONS")));
        for (String mutation : new String[]{VALID.replace("\"PASS\"", "\"PARTIAL\""), VALID.replace("\"pageScrollWidth\":1100", "\"pageScrollWidth\":1101"), VALID.replace("\"sourceValuesMatched\":true", "\"sourceValuesMatched\":false"), VALID.replace("\"actionValuesMatched\":true", "\"actionValuesMatched\":false"), VALID.replace("\"sourceValuesMatched\":true", "\"sourceValuesMatched\":\"true\"")})
            Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(mutation), audit).stream().anyMatch(row -> row.rule().equals("RAG-RENDER-PAGE")));
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"actionRows\":2", "\"actionRows\":1")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-COVERAGE")));
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"pageWidth\":1100", "\"pageWidth\":1100.5")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-PAGE")));
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"pageWidth\":1100", "\"pageWidth\":4294968396")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-PAGE")));
        Assertions.assertTrue(RenderingReview.inspect(JsonEvidence.read(VALID.replace("\"actionRows\":2", "\"actionRows\":4294967298")), audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-COVERAGE")));
        var overflow = JsonEvidence.read(VALID);
        var tables = (com.fasterxml.jackson.databind.node.ArrayNode) overflow.path("metrics").path("actionTables");
        ((com.fasterxml.jackson.databind.node.ObjectNode) tables.get(0)).put("rowCount", Integer.MAX_VALUE);
        tables.add(tables.get(0).deepCopy()); tables.add(tables.get(0).deepCopy());
        ((com.fasterxml.jackson.databind.node.ObjectNode) tables.get(2)).put("rowCount", 4);
        Assertions.assertTrue(RenderingReview.inspect(overflow, audit).stream()
                .anyMatch(row -> row.rule().equals("RAG-RENDER-COVERAGE")), "Integer overflow cannot manufacture complete coverage.");
    }

    @Test public void externalCapturesKeepPhysicalDimensionsAndCompleteComparisonCoverage(@org.junit.jupiter.api.io.TempDir java.nio.file.Path root) throws Exception {
        var audit = JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"VALIDATION\",\"comparisons\":[{}],\"exchanges\":[{\"comparisons\":[{}]}]}]}]}");
        var review = JsonEvidence.object().put("html", "extent-report.html").put("checkpointRows", 1).put("comparisonRows", 2);
        review.putArray("captures").add("viewport.png");
        var image = new java.awt.image.BufferedImage(1100, 900, java.awt.image.BufferedImage.TYPE_INT_RGB);
        javax.imageio.ImageIO.write(image, "png", root.resolve("viewport.png").toFile());
        Assertions.assertTrue(RenderingReview.inspectCaptures(root, review, audit).isEmpty());
        review.put("comparisonRows", 1);
        Assertions.assertTrue(RenderingReview.inspectCaptures(root, review, audit).stream().anyMatch(f -> f.rule().equals("RAG-RENDER-COMPARISONS")));
        review.put("comparisonRows", 2);
        javax.imageio.ImageIO.write(image.getSubimage(0, 0, 1000, 900), "png", root.resolve("viewport.png").toFile());
        Assertions.assertTrue(RenderingReview.inspectCaptures(root, review, audit).stream().anyMatch(f -> f.rule().equals("RAG-RENDER-CAPTURE")));
        javax.imageio.ImageIO.write(image, "png", root.resolve("viewport.png").toFile());
        Assertions.assertTrue(RenderingReview.inspectCaptures(root, review, audit).isEmpty());
    }

}
