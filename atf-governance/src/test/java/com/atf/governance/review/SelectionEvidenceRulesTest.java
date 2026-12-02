package com.atf.governance.review;

import com.atf.api.JsonEvidence;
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

    @Test public void perMethodProjectionKeepsOnlyTheExactCaseInsideTheSharedOriginal() {
        var selection = JsonEvidence.object().put("testClass", "p.Two").put("method", "works");
        var audit = JsonEvidence.read(AUDIT);
        Assertions.assertEquals("Two", BundleReview.invocationAudit(audit, selection).path("cases").path(0).path("testClass").asText());
        selection.put("method", "other");
        Assertions.assertEquals(0, BundleReview.invocationAudit(audit, selection).path("cases").size());
        Assertions.assertEquals(2, audit.path("cases").size(), "Projection must never rewrite the original audit");
    }
}
