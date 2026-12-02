package com.atf.rag;

import com.atf.api.JsonEvidence;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class RenderingReviewTest {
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
}
