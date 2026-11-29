package com.atf.core;

import java.nio.file.Path;
import java.util.Properties;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class ConfigurationTest {
    private static Properties settings() {
        var values = new Properties();
        values.setProperty("ui.engine", "playwright"); values.setProperty("ui.headless", "true");
        values.setProperty("ui.timeout.seconds", "20"); values.setProperty("ui.viewport.width", "1440");
        values.setProperty("ui.viewport.height", "900"); values.setProperty("app.base.url", "https://example.invalid");
        values.setProperty("reports.directory", "artifacts/runs"); return values;
    }

    @Test public void engineAndPathsAreCapturedWithoutAllocatingResources() {
        var values = settings(); values.setProperty("ui.engine", " SELENIUM ");
        var root = Path.of("target", "portable source \u03a9").toAbsolutePath();
        var configuration = RunConfiguration.from(root, values);
        values.setProperty("ui.engine", "playwright");
        Assert.assertEquals(configuration.engine(), Engine.SELENIUM);
        Assert.assertEquals(configuration.reportDirectory(), root.resolve("artifacts/runs"));
        Assert.assertEquals(configuration.width(), 1440); Assert.assertEquals(configuration.timeout().toSeconds(), 20);
    }

    @Test public void malformedConfigurationNamesItsOwnedBoundary() {
        for (String[] example : new String[][]{{"ui.engine","edge"},{"ui.headless","yes"},
                {"ui.timeout.seconds","0"},{"ui.viewport.width","12"},{"reports.directory","../escape"},
                {"app.base.url","file:///not-a-web-target"},{"app.base.url","https://invalid host.example"},{"ui.unrecognized","value"}}) {
            var values = settings(); values.setProperty(example[0], example[1]);
            var failure = Assert.expectThrows(IllegalArgumentException.class, () -> RunConfiguration.from(Path.of("target"), values));
            Assert.assertTrue(failure.getMessage().contains(example[0]), failure.getMessage());
        }
    }

    @Test public void directConstructionCannotBypassUrlAndOutputAdmission() {
        Path root = Path.of("target", "constructor source \u03a9").toAbsolutePath();
        for (String value : new String[]{"file:///local-page", "https://user:password@example.invalid", "relative-page"}) {
            var failure = Assert.expectThrows(IllegalArgumentException.class, () -> new RunConfiguration(root, Engine.PLAYWRIGHT,
                    true, java.time.Duration.ofSeconds(1), 800, 600, java.net.URI.create(value), null, null, Path.of("reports")));
            Assert.assertTrue(failure.getMessage().contains("app.base.url"), failure.getMessage());
        }
        var failure = Assert.expectThrows(IllegalArgumentException.class, () -> new RunConfiguration(root, Engine.PLAYWRIGHT,
                true, java.time.Duration.ofSeconds(1), 800, 600, java.net.URI.create("https://example.invalid"), null, null, Path.of("../escape")));
        Assert.assertTrue(failure.getMessage().contains("reports.directory"));
    }

    @Test public void directRelativePathsUseTheCapturedRootAndRejectMissingBinaries() throws Exception {
        Path root = java.nio.file.Files.createTempDirectory(Path.of("target"), "constructor-root-").toAbsolutePath();
        java.nio.file.Files.writeString(root.resolve("browser.bin"), "component file, never executed");
        var configured = new RunConfiguration(root, Engine.PLAYWRIGHT, true, java.time.Duration.ofSeconds(1), 800, 600,
                java.net.URI.create("https://example.invalid"), Path.of("browser.bin"), null, Path.of("reports/current"));
        Assert.assertEquals(configured.browserBinary(), root.resolve("browser.bin"));
        Assert.assertEquals(configured.reportDirectory(), root.resolve("reports/current"));
        Assert.expectThrows(IllegalArgumentException.class, () -> new RunConfiguration(root, Engine.SELENIUM, true,
                java.time.Duration.ofSeconds(1), 800, 600, java.net.URI.create("https://example.invalid"), null,
                Path.of("missing-driver.bin"), root.resolve("reports")));
    }

    @Test public void comparisonsRetainFullValuesAndIndependentNegativeResults() {
        String full = "detail ".repeat(100);
        Assert.assertEquals(Comparison.text("Full value", full, full).actual(), full);
        Assert.assertFalse(Comparison.text("Mismatch", "required", "observed").passed());
        Assert.assertFalse(Comparison.nonBlank("Absent", " ").passed());
        Assert.assertTrue(Comparison.nonBlank("Present", "value").passed());
    }

    @Test public void cleanupClosesEveryResourceAndPreservesTheFirstCause() {
        var primary = new IllegalStateException("first close"); var secondary = new IllegalArgumentException("second close");
        var closed = new boolean[1];
        var observed = Assert.expectThrows(IllegalStateException.class, () -> Closeables.closeAll(
                () -> { throw primary; }, () -> { throw secondary; }, () -> closed[0] = true));
        Assert.assertSame(observed, primary); Assert.assertSame(observed.getSuppressed()[0], secondary);
        Assert.assertTrue(closed[0]);
    }

    @Test public void auditEventsDoNotRetainMutableImagesOrComparisonLists() {
        var rows = new java.util.ArrayList<Comparison>(); rows.add(Comparison.text("Name", "a", "a"));
        byte[] image = {1,2,3};
        var event = new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, "Name", "target", rows, image, 1, null);
        rows.clear(); image[0] = 9; byte[] copy = event.screenshot(); copy[0] = 8;
        Assert.assertEquals(event.comparisons().size(), 1); Assert.assertEquals(event.screenshot()[0], (byte)1);
        Assert.expectThrows(IllegalArgumentException.class, () -> new UiAuditEvent(UiAuditEvent.Kind.ACTION,
                "Action", "target", event.comparisons(), null, 0, null));
    }
}
