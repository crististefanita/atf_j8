package atf.j8.reporting;

import atf.j8.core.Comparison;
import atf.j8.core.Engine;
import atf.j8.core.Outcome;
import atf.j8.core.RunConfiguration;
import atf.j8.core.UiAuditEvent;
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
        var report = run.openCase("AdapterProbe", "atf.j8.component", "Comparison audit");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Check state", "component observation",
                List.of(Comparison.text("State", "required", "observed")), null, 5, new AssertionError("state mismatch")));
        report.beginCleanup(Outcome.FAIL);
        Assert.assertEquals(report.finish(Outcome.PASS), Outcome.FAIL);
        run.close();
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
    }

    @Test public void theLibraryPreviewRemainsBoundedAndAnEmptyUiTestCannotPass() throws Exception {
        Assert.assertEquals(ReportingSettings.defaults().assertionMaxDisplayCharacters(), 240);
        String full = "full-observation-".repeat(50);
        var run = new ReportRun(configuration(), "Reporting component");
        var report = run.openCase("LongValueProbe", "atf.j8.component", "Full comparison");
        report.ready("Recording component port");
        report.accept(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Full value", "component observation",
                List.of(Comparison.text("Observation", full, full)), null, 1, null));
        report.beginCleanup(Outcome.PASS); Assert.assertEquals(report.finish(Outcome.PASS), Outcome.PASS);
        var empty = run.openCase("EmptyProbe", "atf.j8.component", "No comparison");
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
        var report = run.openCase("InterruptedProbe", "atf.j8.component", "Incomplete invocation");
        report.ready("Recording component port"); report.close();
        Assert.assertEquals(report.finish(Outcome.PASS), Outcome.FAIL);
        run.close();
        Assert.assertTrue(Files.readString(run.path()).contains("Invocation was not completed"));
    }

    private static RunConfiguration configuration() throws Exception {
        Path directory = Files.createTempDirectory(Path.of("target"), "report-component-");
        return new RunConfiguration(RunConfiguration.findRoot(), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://component.example.invalid"), null, null, directory);
    }
}
