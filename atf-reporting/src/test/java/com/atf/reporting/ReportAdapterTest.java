package com.atf.reporting;

import com.atf.core.Comparison;
import com.atf.core.Engine;
import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.core.UiAuditEvent;
import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.configuration.ReportingSettings;
import atf.reporting.contract.AtfReportStatus;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class ReportAdapterTest {
    @Test public void rejectedComparisonCannotBePublishedAsAPassingScenario() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("AdapterProbe", "com.atf.component", "Comparison audit");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Check state", "component observation",
                List.of(Comparison.text("State", "required", "observed")), null, 5, new AssertionError("state mismatch")));
        report.beginCleanup(Outcome.FAIL);
        Assert.assertEquals(report.finish(Outcome.PASS), Outcome.FAIL);
        run.close();
        Assert.assertEquals(run.path().getFileName().toString(), ReportRun.REPORT_FILE_NAME,
                "REPORT-NAME: Repair hint: publish the audit artifact as extent-report.html, not a generic index file.");
        String html = Files.readString(run.path());
        for (String marker : List.of("GIVEN Acquire configured browser", "THEN Check state", "State", "required", "observed", "FAIL"))
            Assert.assertTrue(html.contains(marker), "REPORT-AUDIT: Repair hint: retain the source event, expected value, observed value and terminal verdict in the Extent HTML: " + marker);
        var profile = new ReportArtifactProfile(ReportArtifactProfile.Renderer.EXTENT, List.of(
                new ReportArtifactProfile.Scenario("AdapterProbe", "Comparison audit", AtfReportStatus.FAIL, List.of(
                        new ReportArtifactProfile.Phase("SETUP", AtfReportStatus.PASS, List.of(
                                new ReportArtifactProfile.HttpExchange("GIVEN Acquire configured browser", false, false, List.of(), List.of(), AtfReportStatus.INFO))),
                        new ReportArtifactProfile.Phase("TEST BODY", AtfReportStatus.FAIL, List.of(
                                new ReportArtifactProfile.HttpExchange("THEN Check state", false, false, List.of(), List.of(
                                        new ReportArtifactProfile.Assertions("UI validation", List.of(new ReportArtifactProfile.Comparison("State", false)))), AtfReportStatus.FAIL))),
                        new ReportArtifactProfile.Phase("TEARDOWN", AtfReportStatus.PASS, List.of())))));
        var inspection = ReportArtifactInspector.inspect(run.path(), profile);
        Assert.assertTrue(inspection.artifact().isCompliant(), inspection.artifact().violations().toString());
        var document = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        var row = document.select("#test-view table.helm-validation-table tbody > tr").getFirst().select("td");
        Assert.assertEquals(row.get(1).text(), "required");
        Assert.assertEquals(row.get(2).text(), "observed");
        row.get(3).text("✅");
        Path altered = run.path().resolveSibling("altered-verdict.html");
        Files.writeString(altered, document.outerHtml());
        Assert.assertFalse(ReportArtifactInspector.inspect(altered, profile).artifact().isCompliant(),
                "REPORT-VERDICT: Repair hint: changing a rendered row to PASS must be rejected by the independently authored profile.");
    }

    @Test public void completedActionsBelongToTheirNextCheckpointWithoutBeingDuplicated() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("ActionProbe", "com.atf.component", "Checkpoint action ownership");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, "Open catalog", "#catalog", List.of(), null, 2_000_000, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Catalog ready", "#catalog",
                List.of(Comparison.text("Status", "ready", "ready")), null, 1, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, "Select product", "#product", List.of(), null, 3_000_000, null));
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Product identity", "#product",
                List.of(Comparison.text("Name", "Selected product", "Selected product")), null, 1, null));
        report.beginCleanup(Outcome.PASS); report.finish(Outcome.PASS); run.close();
        Assert.assertEquals(run.path().getFileName().toString(), ReportRun.REPORT_FILE_NAME,
                "REPORT-NAME: Repair hint: publish the audit artifact as extent-report.html, not a generic index file.");
        String html = Files.readString(run.path());
        for (String marker : List.of("GIVEN Acquire configured browser", "WHEN Open catalog", "THEN Catalog ready",
                "WHEN Select product", "THEN Product identity", "ready", "Selected product", "UI validation"))
            Assert.assertTrue(html.contains(marker), "REPORT-AUDIT: Repair hint: retain the Gherkin-labelled action/checkpoint chain in the Extent HTML: " + marker);
        var document = org.jsoup.Jsoup.parse(html);
        var actions = document.select("#test-view details.atf-ui-action-sequence");
        Assert.assertEquals(actions.size(), 2,
                "UI-ACTIONS: Repair hint: attach completed mechanics to the next UI validation through the published action-list overload.");
        Assert.assertTrue(actions.stream().noneMatch(node -> node.hasAttr("open")), "UI-ACTIONS: action details must start collapsed");
        for (int index = 0; index < actions.size(); index++) {
            var rows = actions.get(index).select("table.atf-ui-action-table tbody > tr");
            Assert.assertEquals(rows.size(), 1, "UI-ACTIONS: an action must belong to one checkpoint only");
            Assert.assertEquals(rows.getFirst().select("td").get(0).text(), index == 0 ? "Open catalog#1" : "Select product#2");
        }
        Assert.assertEquals(document.select("#test-view table.helm-validation-table tbody > tr").size(), 2,
                "UI-ACTIONS: mechanics must not manufacture extra business assertions");
    }

    @Test public void theLibraryPreviewRemainsBoundedAndAnEmptyUiTestCannotPass() throws Exception {
        Assert.assertEquals(ReportingSettings.defaults().assertionMaxDisplayCharacters(), 240);
        String full = "full-observation-".repeat(50);
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("LongValueProbe", "com.atf.component", "Full comparison");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Full value", "component observation",
                List.of(Comparison.text("Observation", full, full)), null, 1, null));
        report.beginCleanup(Outcome.PASS); Assert.assertEquals(report.finish(Outcome.PASS), Outcome.PASS);
        var empty = run.openCase("EmptyProbe", "com.atf.component", "No comparison");
        empty.ready("Recording component port"); empty.beginCleanup(Outcome.PASS);
        Assert.assertEquals(empty.finish(Outcome.PASS), Outcome.FAIL);
        run.close();
        var html = org.jsoup.Jsoup.parse(Files.readString(run.path()));
        var values = html.select("#test-view table.helm-validation-table tbody > tr").getFirst().select("td");
        Assert.assertEquals(values.get(1).text().length(), 240);
        Assert.assertEquals(values.get(2).text(), values.get(1).text());
        Assert.assertTrue(values.get(1).text().startsWith(full.substring(0, 239)));
        Assert.assertTrue(values.get(1).text().endsWith("…"));
    }

    @Test public void closingAnUnfinishedInvocationCannotCreatePassingEvidence() throws Exception {
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("InterruptedProbe", "com.atf.component", "Incomplete invocation");
        report.ready("Recording component port"); report.close();
        Assert.assertEquals(report.finish(Outcome.PASS), Outcome.FAIL);
        run.close();
        Assert.assertTrue(Files.readString(run.path()).contains("Invocation was not completed"));
    }

    private static RunConfiguration configuration() throws Exception {
        Path directory = Files.createTempDirectory(Path.of("target"), "report-component-").toAbsolutePath();
        return new RunConfiguration(RunConfiguration.findRoot(), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://component.example.invalid"), null, null, directory);
    }
}
