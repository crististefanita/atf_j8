package com.atf.reporting;

import com.atf.core.Comparison;
import com.atf.core.Engine;
import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.core.audit.UiAuditEvent;
import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfReportStatus;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ReportAdapterTest {
    @Test public void rejectedComparisonCannotBePublishedAsAPassingScenario() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("AdapterProbe", "com.atf.component", "Comparison audit");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Check state", "component observation",
                List.of(Comparison.text("State", "required", "observed")), null, 5, new AssertionError("state mismatch")));
        report.beginCleanup(Outcome.FAIL);
        Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.PASS));
        run.close();
        Assertions.assertEquals(ReportRun.REPORT_FILE_NAME, run.path().getFileName().toString(), "REPORT-NAME: Repair hint: publish the audit artifact as extent-report.html, not a generic index file.");
        String html = Files.readString(run.path());
        for (String marker : List.of("GIVEN Acquire configured browser", "THEN Check state", "State", "required", "observed", "FAIL"))
            Assertions.assertTrue(html.contains(marker), "REPORT-AUDIT: Repair hint: retain the source event, expected value, observed value and terminal verdict in the Extent HTML: " + marker);
        var profile = new ReportArtifactProfile(ReportArtifactProfile.Renderer.EXTENT, List.of(
                new ReportArtifactProfile.Scenario("AdapterProbe", "Comparison audit", AtfReportStatus.FAIL, List.of(
                        new ReportArtifactProfile.Phase("SETUP", AtfReportStatus.PASS, List.of(
                                new ReportArtifactProfile.HttpExchange("GIVEN Acquire configured browser", false, false, List.of(), List.of(), AtfReportStatus.INFO))),
                        new ReportArtifactProfile.Phase("TEST BODY", AtfReportStatus.FAIL, List.of(
                                new ReportArtifactProfile.HttpExchange("THEN Check state", false, false, List.of(), List.of(
                                        new ReportArtifactProfile.Assertions("UI validation", List.of(new ReportArtifactProfile.Comparison("State", false)))), AtfReportStatus.FAIL))),
                        new ReportArtifactProfile.Phase("TEARDOWN", AtfReportStatus.PASS, List.of())))));
        var inspection = ReportArtifactInspector.inspect(run.path(), profile);
        Assertions.assertTrue(inspection.artifact().isCompliant(), inspection.artifact().violations().toString());
        var document = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        var row = document.select("#test-view table.helm-validation-table tbody > tr").getFirst().select("td");
        Assertions.assertEquals("required", row.get(1).text());
        Assertions.assertEquals("observed", row.get(2).text());
        row.get(3).text("✅");
        Path altered = run.path().resolveSibling("altered-verdict.html");
        Files.writeString(altered, document.outerHtml());
        Assertions.assertFalse(ReportArtifactInspector.inspect(altered, profile).artifact().isCompliant(), "REPORT-VERDICT: Repair hint: changing a rendered row to PASS must be rejected by the independently authored profile.");
    }

    @Test public void completedActionsBelongToTheirNextCheckpointWithoutBeingDuplicated() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("ActionProbe", "com.atf.component", "Checkpoint action ownership");
        report.ready("Recording component port");
        String target = "xpath=//section[@data-test='catalog']/button[normalize-space()='" + "complete target ".repeat(12) + "']";
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, "Open catalog", target, List.of(), null, 2_000_000, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Catalog ready", "#catalog",
                List.of(Comparison.text("Status", "ready", "ready")), null, 1, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, "Select product", "#product", List.of(), null, 3_000_000, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Product identity", "#product",
                List.of(Comparison.text("Name", "Selected product", "Selected product")), null, 1, null));
        Assertions.assertThrows(IllegalStateException.class, () -> report.released("No teardown yet"));
        report.beginCleanup(Outcome.PASS); report.released("Recording component port"); report.finish(Outcome.PASS); run.close();
        Assertions.assertEquals(ReportRun.REPORT_FILE_NAME, run.path().getFileName().toString(), "REPORT-NAME: Repair hint: publish the audit artifact as extent-report.html, not a generic index file.");
        String html = Files.readString(run.path());
        for (String marker : List.of("GIVEN Acquire configured browser", "WHEN Open catalog", "THEN Catalog ready",
                "WHEN Select product", "THEN Product identity", "ready", "Selected product", "UI validation"))
            Assertions.assertTrue(html.contains(marker), "REPORT-AUDIT: Repair hint: retain the Gherkin-labelled action/checkpoint chain in the Extent HTML: " + marker);
        var document = org.jsoup.Jsoup.parse(html);
        var actions = document.select("#test-view details.atf-ui-action-sequence");
        Assertions.assertEquals(2, actions.size(), "UI-ACTIONS: Repair hint: attach completed mechanics to the next UI validation through the published action-list overload.");
        Assertions.assertTrue(actions.stream().noneMatch(node -> node.hasAttr("open")), "UI-ACTIONS: action details must start collapsed");
        var firstAction = actions.getFirst().selectFirst("table.atf-ui-action-table tbody > tr");
        Assertions.assertEquals(target, firstAction.children().get(1).wholeText(),
                "ACTION-TARGET: preserve the complete target under its collapsed action sequence");
        for (int index = 0; index < actions.size(); index++) {
            var rows = actions.get(index).select("table.atf-ui-action-table tbody > tr");
            Assertions.assertEquals(1, rows.size(), "UI-ACTIONS: an action must belong to one checkpoint only");
            Assertions.assertEquals(index == 0 ? "Open catalog#1" : "Select product#2", rows.getFirst().select("td").get(0).text());
        }
        Assertions.assertEquals(2, document.select("#test-view table.helm-validation-table tbody > tr").size(), "UI-ACTIONS: mechanics must not manufacture extra business assertions");
        Assertions.assertTrue(document.select("#test-view").text().contains("AND Release configured browser"),
                "UI-CLEANUP: Repair hint: publish completed resource release separately from business comparisons.");
    }

    @Test public void observationFailureKeepsItsSafeActualAndCauseInOneNamedCheckpoint() throws Exception {
        var run = new ReportRun(configuration(), "Observation component");
        var report = run.openCase("ObservationProbe", "com.atf.component", "Observe purchase confirmation");
        report.ready("Recording component port");
        var cause = new IllegalStateException("private SDK message");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, "Order and invoice are displayed", "#order", List.of(
                new Comparison("Readiness condition", "Visible confirmation and invoice", "matches=0 · 20 ms elapsed / 20 ms budget", false)),
                null, 20_000_000, cause));
        Assertions.assertTrue(report.hasReportedFailure(cause));
        Assertions.assertFalse(report.hasReportedFailure(new IllegalStateException("private SDK message")));
        report.beginCleanup(Outcome.FAIL);
        Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.FAIL));
        run.close();

        var document = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        var rows = document.select("#test-view table.helm-validation-table tbody > tr");
        Assertions.assertEquals(2, rows.size());
        Assertions.assertEquals(List.of("Readiness condition", "Visible confirmation and invoice", "matches=0 · 20 ms elapsed / 20 ms budget", "❌"),
                rows.getFirst().select("td").eachText());
        Assertions.assertEquals(IllegalStateException.class.getName(), rows.getLast().select("td").get(2).text());
        Assertions.assertFalse(document.text().contains("private SDK message"));

        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var original = mapper.readTree(run.path().resolveSibling("audit.json").toFile());
        rows.getFirst().select("td").get(2).text("changed observation");
        var altered = run.path().resolveSibling("altered-diagnostic.html");
        Files.writeString(altered, document.outerHtml());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, original).stream().anyMatch(finding -> finding.contains("REPORT-VALUES")),
                "REPORT-VALUES: Repair hint: match the failed observation to its original audit cell.");
    }

    @Test public void theLibraryPreviewRemainsBoundedAndAnEmptyUiTestCannotPass() throws Exception {
        Path root = RunConfiguration.findRoot();
        Path yaml = root.resolve("config/atf.yaml");
        Assertions.assertEquals(yaml, atf.reporting.configuration.AtfReportConfigurationLoader.discover(root.resolve("atf-reporting/src/test")));
        var loaded = atf.reporting.configuration.AtfReportConfigurationLoader.load(yaml);
        Assertions.assertEquals(root.resolve("artifacts/e2e/runs"), loaded.outputDirectory(), "YAML under config must keep project-relative output");
        Assertions.assertEquals(ReportRun.REPORT_FILE_NAME, loaded.fileName());
        Assertions.assertEquals(240, ReportingSettings.defaults().assertionMaxDisplayCharacters());
        String full = "full-observation-".repeat(50);
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("LongValueProbe", "com.atf.component", "Full comparison");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Full value", "component observation",
                List.of(Comparison.text("Observation", full, full)), null, 1, null));
        report.beginCleanup(Outcome.PASS); Assertions.assertEquals(Outcome.PASS, report.finish(Outcome.PASS));
        var empty = run.openCase("EmptyProbe", "com.atf.component", "No comparison");
        empty.ready("Recording component port"); empty.beginCleanup(Outcome.PASS);
        Assertions.assertEquals(Outcome.FAIL, empty.finish(Outcome.PASS));
        run.close();
        var html = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        var values = html.select("#test-view table.helm-validation-table tbody > tr").getFirst().select("td");
        String preview = full.substring(0, 239) + '…';
        for (int column : List.of(1, 2)) {
            var disclosure = values.get(column).selectFirst("> details.atf-ui-value");
            Assertions.assertNotNull(disclosure);
            Assertions.assertFalse(disclosure.hasAttr("open"));
            Assertions.assertEquals(preview, disclosure.selectFirst("> summary").text());
            Assertions.assertEquals(full, disclosure.selectFirst("> .body > pre.atf-observation-body").wholeText());
        }
        values.get(2).selectFirst("pre").text(full + " changed");
        Path altered = run.path().resolveSibling("altered-full-value.html");
        Files.writeString(altered, html.outerHtml());
        var source = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(run.path().resolveSibling("audit.json").toFile());
        Assertions.assertTrue(ReportEvidenceReview.inspect(altered, source).stream()
                .anyMatch(finding -> finding.contains("REPORT-VALUES")));
    }

    @Test public void closingAnUnfinishedInvocationCannotCreatePassingEvidence() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("InterruptedProbe", "com.atf.component", "Incomplete invocation");
        report.ready("Recording component port"); report.close();
        Assertions.assertEquals(Outcome.FAIL, report.finish(Outcome.PASS));
        run.close();
        Assertions.assertTrue(Files.readString(run.path()).contains("Invocation was not completed"));
    }

    private static RunConfiguration configuration() throws Exception {
        Path directory = Files.createTempDirectory(Path.of("target"), "report-component-").toAbsolutePath();
        return new RunConfiguration(RunConfiguration.findRoot(), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://component.example.invalid"), null, null, directory);
    }
}
