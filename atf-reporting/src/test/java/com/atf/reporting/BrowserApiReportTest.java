package com.atf.reporting;

import com.atf.core.Comparison;
import com.atf.core.Engine;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.core.UiAuditEvent;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class BrowserApiReportTest {
    @Test public void unavailableBodyAndEmptyUiRemainFailedObservationsWithoutASecondLifecycleError() throws Exception {
        var run = run(); var report = run.openCase("UnavailableProbe", "com.atf.reporting", "Missing response stays explicit", "rejectMissingBody");
        report.ready("Component port");
        var exchange = new NetworkExchange(1, "POST", URI.create("https://api.example.invalid/users/login"), 200,
                "{\"email\":\"[redacted]\"}", "{\"capture\":\"unavailable\"}", "application/json", 1);
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Customer session", "account",
                List.of(Comparison.text("Heading", "My account", "")), null, 1, null,
                List.of(new NetworkValidation(exchange, List.of(Comparison.text("Authenticated session evidence", "present token, value redacted", "token unavailable"))))));
        report.beginCleanup(Outcome.FAIL); Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.PASS)); run.close();
        var document = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        Assertions.assertTrue(document.select("#test-view").text().contains("Not captured"));
        var audit = new com.fasterxml.jackson.databind.ObjectMapper().readTree(run.path().resolveSibling("audit.json").toFile());
        Assertions.assertEquals("FAIL", audit.path("cases").path(0).path("outcome").asText());
        Assertions.assertTrue(ReportEvidenceReview.inspect(run.path(), audit).isEmpty());
        var cells = document.select("#test-view .atf-ui-assertions[data-atf-evidence-owner=ui] td");
        Assertions.assertEquals(4, cells.size()); Assertions.assertEquals("", cells.get(2).text());
        Assertions.assertEquals("❌", cells.get(3).text()); cells.get(2).remove();
        Path altered = run.path().resolveSibling("missing-empty-cell.html"); Files.writeString(altered, document.outerHtml());
        Assertions.assertFalse(ReportEvidenceReview.inspect(altered, audit).isEmpty(),
                "REPORT-EMPTY: Repair hint: preserve absent observations as real empty cells; never drop their position or the rejected verdict.");
    }

    @Test public void apiMismatchCannotHideBehindPassingUiEvidence() throws Exception {
        var run = run(); var report = run.openCase("ApiProbe", "com.atf.reporting", "UI and API must agree", "correlateOrder");
        report.ready("Component port");
        var exchange = new NetworkExchange(3, "POST", URI.create("https://api.example.invalid/invoices/guest"), 201,
                "{\"cart_id\":\"cart-1\"}", "{\"invoice_number\":\"INV-1\",\"total\":25.00}", "application/json", 1_000_000);
        var api = new NetworkValidation(exchange, List.of(Comparison.text("Independent order total", "24.02", "25.00")));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Order identity", "confirmation",
                List.of(Comparison.text("UI invoice", "INV-1", "INV-1")), null, 2, null, List.of(api)));
        report.beginCleanup(Outcome.PASS); Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.PASS)); run.close();
        String html = Files.readString(run.path());
        for (String marker : List.of("Independent order total", "24.02", "25.00", "/invoices/guest", "cart-1", "INV-1"))
            Assertions.assertTrue(html.contains(marker), "REPORT-API: Repair hint: keep original observed request, response and comparison under its checkpoint: " + marker);
        var audit = new com.fasterxml.jackson.databind.ObjectMapper().readTree(run.path().resolveSibling("audit.json").toFile());
        Assertions.assertEquals("correlateOrder", audit.path("cases").path(0).path("method").asText());
        Assertions.assertEquals("FAIL", audit.path("cases").path(0).path("outcome").asText());
        Assertions.assertEquals(3, audit.path("cases").path(0).path("events").path(0).path("exchanges").path(0).path("exchange").path("sequence").asInt());
        var document = org.jsoup.Jsoup.parse(html);
        document.select("#test-view .atf-ui-assertions[data-atf-evidence-owner=api] td").get(2).text("24.02");
        Path altered = run.path().resolveSibling("altered-api-total.html"); Files.writeString(altered, document.outerHtml());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).stream().anyMatch(row -> row.startsWith("REPORT-VALUES")),
                "REPORT-API: Repair hint: an altered rendered total cannot borrow the original audit verdict.");
        document = org.jsoup.Jsoup.parse(html);
        document.select("#test-view .atf-ui-assertions[data-atf-evidence-owner=api]").remove();
        Files.writeString(altered, document.outerHtml());
        Assertions.assertFalse(ReportEvidenceReview.inspect(altered, audit).isEmpty(),
                "REPORT-API: Repair hint: removing a nested API group must fail even when the remaining UI table is correct.");
    }

    private static ReportRun run() throws Exception {
        var config = new RunConfiguration(RunConfiguration.findRoot(), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://component.example.invalid"), null, null,
                Files.createTempDirectory(Path.of("target"), "api-report-").toAbsolutePath());
        return new ReportRun(config, "Browser API component");
    }
}
