package com.atf.governance.review;

import com.atf.api.JsonEvidence;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class SelectionEvidenceRulesTest {
    private static final String AUDIT = "{\"engine\":\"playwright\",\"cases\":[{\"testClass\":\"One\",\"method\":\"works\"},{\"testClass\":\"Two\",\"method\":\"works\"}]}";
    private static final String TIMES = "{\"engine\":\"playwright\",\"clock\":\"System.nanoTime\",\"reportOpenMillis\":1,\"reportCloseMillis\":2,\"invocations\":[{\"identity\":\"p.One#works\",\"acquireMillis\":3,\"prepareMillis\":4,\"releaseMillis\":5},{\"identity\":\"p.Two#works\",\"acquireMillis\":3,\"prepareMillis\":4,\"releaseMillis\":5}]}";
    private static final Set<String> EXPECTED = Set.of("p.One#works", "p.Two#works");

    @Test public void aSharedReportCannotBorrowAnotherMethodsIdentityOrTiming() {
        Assertions.assertTrue(SelectionEvidenceRules.inspect(JsonEvidence.read(AUDIT), JsonEvidence.read(TIMES), EXPECTED).isEmpty());
        for (String invalid : new String[]{TIMES.replace("p.Two", "p.One"), TIMES.replace("\"acquireMillis\":3", "\"acquireMillis\":60001"),
                TIMES.replace("\"releaseMillis\":5", "\"releaseMillis\":-1"), TIMES.replace("\"prepareMillis\":4", "\"prepareMillis\":\"4\""),
                TIMES.replace("playwright", "selenium"), TIMES.replace("System.nanoTime", "wall clock")})
            Assertions.assertFalse(SelectionEvidenceRules.inspect(JsonEvidence.read(AUDIT), JsonEvidence.read(invalid), EXPECTED).isEmpty());
        Assertions.assertFalse(SelectionEvidenceRules.inspect(JsonEvidence.read(AUDIT.replace("Two", "One")), JsonEvidence.read(TIMES), EXPECTED).isEmpty());
        Assertions.assertTrue(SelectionEvidenceRules.inspect(JsonEvidence.read(AUDIT), JsonEvidence.read(TIMES), EXPECTED).isEmpty());
    }

    @Test public void onlyTheOriginalFirstInvocationReceivesTheMeasuredColdAcquisitionCeiling() {
        var audit = JsonEvidence.read(AUDIT);
        var timings = JsonEvidence.read(TIMES);
        var first = (com.fasterxml.jackson.databind.node.ObjectNode) timings.path("invocations").get(0);
        var second = (com.fasterxml.jackson.databind.node.ObjectNode) timings.path("invocations").get(1);
        first.put("acquireMillis", 80_000);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty(), "Measured process-cold acquisition has a separate scoped ceiling.");
        second.put("acquireMillis", 80_000);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).stream().anyMatch(finding -> finding.contains("acquireMillis")));
        second.put("acquireMillis", 3);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
        second.put("acquireMillis", 60_001);
        Assertions.assertFalse(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
        second.put("acquireMillis", 60_000);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
        first.put("acquireMillis", 90_001);
        Assertions.assertFalse(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
        first.put("acquireMillis", 90_000);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
    }

    @Test public void reorderedLifecycleRecordsCannotBorrowTheProcessColdPosition() {
        var audit = JsonEvidence.read(AUDIT);
        var timings = JsonEvidence.read(TIMES);
        var invocations = (com.fasterxml.jackson.databind.node.ArrayNode) timings.path("invocations");
        var first = invocations.get(0).deepCopy(); var second = invocations.get(1).deepCopy();
        invocations.set(0, second); invocations.set(1, first);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).stream().anyMatch(finding -> finding.contains("original audit case order")),
                "Exact set coverage cannot establish which invocation was process-cold.");
        invocations.set(0, first); invocations.set(1, second);
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, timings, EXPECTED).isEmpty());
        Assertions.assertTrue(SelectionEvidenceRules.inspect(JsonEvidence.read(AUDIT.replace("\"One\"", "\"p.One\"").replace("\"Two\"", "\"p.Two\"")), timings, EXPECTED).isEmpty(),
                "Order reconciliation normalizes qualified lifecycle identities to the audit's local class and method.");
    }

    @Test public void currentLifecycleReceiptsRequireSuccessForEachOwnedRelease() {
        var audit = JsonEvidence.read(AUDIT);
        var current = "{\"schemaVersion\":2," + TIMES.substring(1)
                .replace("\"releaseMillis\":5", "\"releaseMillis\":5,\"releaseStatus\":\"RELEASED\"");
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, JsonEvidence.read(current), EXPECTED).isEmpty());
        var overflowing = JsonEvidence.read(current.replace("\"schemaVersion\":2", "\"schemaVersion\":4294967298"));
        Assertions.assertEquals(0, SelectionEvidenceRules.schemaVersion(overflowing));
        Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, overflowing, EXPECTED).stream()
                .anyMatch(row -> row.contains("Unsupported lifecycle schema")));
        for (String invalid : List.of(current.replace("RELEASED", "FAILED"), current.replace("RELEASED", "NOT_ACQUIRED"),
                current.replace(",\"releaseStatus\":\"RELEASED\"", "")))
            Assertions.assertTrue(SelectionEvidenceRules.inspect(audit, JsonEvidence.read(invalid), EXPECTED).stream()
                    .anyMatch(finding -> finding.contains("releaseStatus")));
    }

    @Test public void perMethodProjectionKeepsOnlyTheExactCaseInsideTheSharedOriginal() {
        var selection = JsonEvidence.object().put("testClass", "p.Two").put("method", "works");
        var audit = JsonEvidence.read(AUDIT);
        Assertions.assertEquals("Two", BundleReview.invocationAudit(audit, selection).path("cases").path(0).path("testClass").asText());
        selection.put("method", "other");
        Assertions.assertEquals(0, BundleReview.invocationAudit(audit, selection).path("cases").size());
        Assertions.assertEquals(2, audit.path("cases").size(), "Projection must never rewrite the original audit");
    }
}
