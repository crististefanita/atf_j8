package com.atf.reporting;

import com.atf.core.Comparison;
import com.atf.core.Engine;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.core.audit.UiAuditEvent;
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
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Reconcile the same observed order", "confirmation",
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
        var signatures = document.select("#test-view .network-signature-card");
        Assertions.assertEquals(1, signatures.size(), "Index the same browser observation once across its checkpoints.");
        Assertions.assertEquals("POST", signatures.getFirst().select(".network-signature-method").text());
        Assertions.assertEquals("/invoices/guest", signatures.getFirst().select(".network-signature-route").text());
        Assertions.assertEquals("Count 1", signatures.getFirst().select(".network-signature-count").text());
        signatures.getFirst().selectFirst(".network-signature-status").text("Status 202");
        Path altered = run.path().resolveSibling("altered-api-total.html");
        Files.writeString(altered, document.outerHtml());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).stream().anyMatch(row -> row.startsWith("REPORT-NETWORK")),
                "Reject an inspector that attributes a different HTTP response to the original observation.");
        document = org.jsoup.Jsoup.parse(html);
        document.select("#test-view .atf-ui-assertions[data-atf-evidence-owner=api] td").get(2).text("24.02");
        Files.writeString(altered, document.outerHtml());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).stream().anyMatch(row -> row.startsWith("REPORT-VALUES")),
                "REPORT-API: Repair hint: an altered rendered total cannot borrow the original audit verdict.");
        document = org.jsoup.Jsoup.parse(html);
        document.select("#test-view .atf-ui-assertions[data-atf-evidence-owner=api]").remove();
        Files.writeString(altered, document.outerHtml());
        Assertions.assertFalse(ReportEvidenceReview.inspect(altered, audit).isEmpty(),
                "REPORT-API: Repair hint: removing a nested API group must fail even when the remaining UI table is correct.");
    }

    @Test public void failedCheckpointRetainsItsCapturedApiAndFinalNetworkInspector() throws Exception {
        String output = System.getProperty("atf.component.evidenceDirectory");
        try (var run = output == null ? run() : run(Path.of(output))) {
            System.out.println("ATF_REPORT_RUN " + run.runId());
            var report = run.openCase("InterruptedCheckpoint", "com.atf.reporting", "Network survives failure", "failAfterLogin");
            report.ready("Component port");
            var exchange = new NetworkExchange(1, "POST", URI.create("https://api.example.invalid/users/login"), 200,
                    "{\"email\":\"[redacted]\"}", "{\"access_token\":\"[redacted]\"}", "application/json", 1);
            var api = new NetworkValidation(exchange, List.of(Comparison.text("Login status", "200", "200")));
            var cause = new IllegalStateException("Account heading did not settle");
            report.accept(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, "Account heading", "account",
                    List.of(), null, 1, cause, List.of(api)));
            report.beginCleanup(Outcome.FAIL);
            Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.PASS));
            run.close();
            var html = org.jsoup.Jsoup.parse(Files.readString(run.path()));
            Assertions.assertEquals("/users/login", html.select(".network-signature-route").text());
            Assertions.assertTrue(html.select(".atf-ui-assertions[data-atf-evidence-owner=api]").text().contains("Login status"));
            Assertions.assertTrue(html.text().contains("Failure cause"));
        }
    }

    @Test public void aSharedReportCannotMoveACompleteCheckpointsEvidenceIntoAnotherScenario() throws Exception {
        var run = run();
        addCase(run, "FirstProbe", "Shared scenario", "first", "First", png(0xff0011));
        addCase(run, "SecondProbe", "Shared scenario", "second", "Second", png(0x0033ff));
        run.close();
        String original = Files.readString(run.path());
        var audit = new com.fasterxml.jackson.databind.ObjectMapper().readTree(run.path().resolveSibling("audit.json").toFile());
        Assertions.assertTrue(ReportEvidenceReview.inspect(run.path(), audit).isEmpty());
        var document = org.jsoup.Jsoup.parse(original);
        var scenarios = document.select("#test-view .test-contents > .mt-4 > .accordion > .card");
        Assertions.assertEquals(2, scenarios.size());
        var groups = document.select("#test-view .atf-ui-assertions").stream().map(org.jsoup.nodes.Element::outerHtml).toList();
        var images = document.select("#test-view a[data-atf-screenshot=base64]").eachAttr("href");
        var secondCheckpoint = scenarios.get(1).select(".card").stream().filter(card -> {
            var title = card.selectFirst("> .card-header .card-title > a.node > span");
            return title != null && title.text().equals("THEN Shared checkpoint");
        }).findFirst().orElseThrow();
        scenarios.getFirst().appendChild(secondCheckpoint);
        Assertions.assertEquals(groups, document.select("#test-view .atf-ui-assertions").stream().map(org.jsoup.nodes.Element::outerHtml).toList(),
                "The negative control must preserve the complete global comparison sequence.");
        Assertions.assertEquals(images, document.select("#test-view a[data-atf-screenshot=base64]").eachAttr("href"),
                "The negative control must preserve the complete global PNG sequence.");
        Path altered = run.path().resolveSibling("borrowed-scenario-evidence.html");
        Files.writeString(altered, document.outerHtml());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).stream().anyMatch(finding -> finding.startsWith("REPORT-EXTRA") || finding.startsWith("REPORT-ROWS")),
                "REPORT-CASE: Repair hint: a complete checkpoint must remain inside its own rendered scenario.");
        Files.writeString(altered, original);
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).isEmpty());

        for (String mutation : List.of("missing", "extra", "class", "title")) {
            document = org.jsoup.Jsoup.parse(original);
            scenarios = document.select("#test-view .test-contents > .mt-4 > .accordion > .card");
            if (mutation.equals("missing")) scenarios.get(1).remove();
            else if (mutation.equals("extra")) scenarios.get(1).parent().appendChild(scenarios.get(1).clone());
            else if (mutation.equals("class")) document.select("#test-view .test-contents > .detail-head .info > h5").get(1).text("UnrelatedProbe");
            else scenarios.get(1).selectFirst("> .card-header .card-title > a.node > span").text("Unrelated scenario");
            Files.writeString(altered, document.outerHtml());
            Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).stream().anyMatch(finding -> finding.startsWith("REPORT-CASE")), mutation);
            Files.writeString(altered, original);
            Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).isEmpty());
        }
    }

    @Test public void repeatedClassAndTitleInvocationsKeepIndependentComparisonsAndPngs() throws Exception {
        var run = run();
        addCase(run, "RepeatedProbe", "Repeated scenario", "sameMethod", "First", png(0x110000));
        addCase(run, "RepeatedProbe", "Repeated scenario", "sameMethod", "Second", png(0x000011));
        run.close();
        String original = Files.readString(run.path());
        var audit = new com.fasterxml.jackson.databind.ObjectMapper().readTree(run.path().resolveSibling("audit.json").toFile());
        Assertions.assertTrue(ReportEvidenceReview.inspect(run.path(), audit).isEmpty());
        var document = org.jsoup.Jsoup.parse(original);
        var scenarios = document.select("#test-view .test-contents > .mt-4 > .accordion > .card");
        Assertions.assertEquals(2, scenarios.size());
        scenarios.get(0).before(scenarios.get(1));
        Path altered = run.path().resolveSibling("mixed-repeated-invocations.html");
        Files.writeString(altered, document.outerHtml());
        var findings = ReportEvidenceReview.inspect(altered, audit);
        Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.startsWith("REPORT-VALUES")), findings.toString());
        Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.startsWith("REPORT-PNG")), findings.toString());
        Files.writeString(altered, original);
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, audit).isEmpty());
    }

    private static void addCase(ReportRun run, String testClass, String title, String method, String value, byte[] png) {
        var report = run.openCase(testClass, "com.atf.reporting", title, method);
        report.ready("Component port");
        var exchange = new NetworkExchange(1, "GET", URI.create("https://api.example.invalid/records/" + value), 200,
                "", "{\"value\":\"" + value + "\"}", "application/json", 1);
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Shared checkpoint", "component observation",
                List.of(Comparison.text("UI value", value, value)), png, 1, null,
                List.of(new NetworkValidation(exchange, List.of(Comparison.text("API value", value, value))))));
        report.beginCleanup(Outcome.PASS); Assertions.assertEquals(Outcome.PASS, report.finish(Outcome.PASS));
    }

    private static byte[] png(int color) throws Exception {
        var image = new java.awt.image.BufferedImage(2, 2, java.awt.image.BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, color);
        var bytes = new java.io.ByteArrayOutputStream();
        javax.imageio.ImageIO.write(image, "png", bytes);
        return bytes.toByteArray();
    }

    private static ReportRun run() throws Exception {
        return run(Files.createTempDirectory(Path.of("target"), "api-report-").toAbsolutePath());
    }

    private static ReportRun run(Path output) {
        var config = new RunConfiguration(RunConfiguration.findRoot(), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://component.example.invalid"), null, null,
                output);
        return new ReportRun(config, "Browser API component");
    }
}
