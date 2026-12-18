package com.atf.junit;

import com.atf.junit.LifecycleFixtures.BlockedReadProbe;
import com.atf.junit.LifecycleFixtures.EmptyProbe;
import com.atf.junit.LifecycleFixtures.FailureProbe;
import com.atf.junit.LifecycleFixtures.RecordingPort;
import com.atf.junit.LifecycleFixtures.SetupProbe;
import com.atf.junit.LifecycleFixtures.SkipProbe;
import com.atf.junit.LifecycleFixtures.SuccessProbe;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

public final class JUnitAdapterTest {
    @Test public void aNativeSelectionSharesOnlyTheReportAndKeepsIndependentBrowsersAndOutcomes() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        String previousOutput = System.getProperty("reports.directory");
        Path output = Files.createTempDirectory(Path.of("target"), "selection-component-").toAbsolutePath();
        try {
            System.setProperty("reports.directory", output.toString());
            var listener = new SummaryGeneratingListener();
            var launcher = LauncherFactory.create(); launcher.registerTestExecutionListeners(listener);
            launcher.execute(LauncherDiscoveryRequestBuilder.request().selectors(
                    DiscoverySelectors.selectClass(SuccessProbe.class), DiscoverySelectors.selectClass(SkipProbe.class))
                    .configurationParameter("junit.jupiter.execution.parallel.enabled", "false").build());
            Assertions.assertEquals(1, listener.getSummary().getTestsSucceededCount());
            Assertions.assertEquals(1, listener.getSummary().getTestsAbortedCount());
            Assertions.assertEquals(0, listener.getSummary().getContainersFailedCount());
            Assertions.assertEquals(2, RecordingPort.closed, "Each invocation must release its own browser");
            try (var files = Files.walk(output)) {
                var reports = files.filter(path -> path.getFileName().toString().equals("extent-report.html")).toList();
                Assertions.assertEquals(1, reports.size(), "One original report must cover the whole native selection");
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                var audit = mapper.readTree(reports.getFirst().resolveSibling("audit.json").toFile());
                Assertions.assertEquals(2, audit.path("cases").size());
                var timings = mapper.readTree(reports.getFirst().resolveSibling("lifecycle.json").toFile());
                Assertions.assertEquals("System.nanoTime", timings.path("clock").asText());
                Assertions.assertEquals(2, timings.path("invocations").size());
                for (var invocation : timings.path("invocations")) {
                    for (String phase : java.util.List.of("acquireMillis", "prepareMillis", "releaseMillis"))
                        Assertions.assertTrue(invocation.path(phase).isNumber() && invocation.path(phase).asDouble() >= 0);
                    assertReleasePhases(invocation, "COMPLETED");
                }
            }
        } finally { restore("reports.directory", previousOutput); }
    }

    @Test public void scenarioSetupFailurePreservesItsCauseAndReleasesTheAcquiredBrowser() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        LifecycleFixtures.ScenarioSetupProbe.original = new IllegalStateException("scenario preparation failed");
        LifecycleFixtures.ScenarioSetupProbe.bodyExecuted = false;
        var observed = execute(LifecycleFixtures.ScenarioSetupProbe.class, false);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        var failure = observed.getFailures().getFirst().getException();
        Assertions.assertSame(LifecycleFixtures.ScenarioSetupProbe.original, failure);
        Assertions.assertFalse(LifecycleFixtures.ScenarioSetupProbe.bodyExecuted);
        Assertions.assertEquals(1, RecordingPort.closed);
        Assertions.assertTrue(java.util.Arrays.stream(failure.getSuppressed()).anyMatch(row -> row.getMessage().equals("component close failure")));
    }

    @Test public void anAbortedBrowserInitializationCannotDisguiseSetupFailureAsSkip() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        LifecycleFixtures.AbortedSetupProbe.original = new org.opentest4j.TestAbortedException("initialization abort");
        LifecycleFixtures.AbortedSetupProbe.bodyExecuted = false;
        var observed = execute(LifecycleFixtures.AbortedSetupProbe.class, false);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals(0, observed.getTestsAbortedCount());
        var failure = observed.getFailures().getFirst().getException();
        Assertions.assertTrue(failure.getMessage().contains("UI-SETUP"));
        Assertions.assertSame(LifecycleFixtures.AbortedSetupProbe.original, failure.getCause());
        Assertions.assertFalse(LifecycleFixtures.AbortedSetupProbe.bodyExecuted);
        Assertions.assertEquals(0, RecordingPort.closed);
    }

    @Test public void consumerLifecycleFailuresRemainNativeFailuresAndCloseTheBrowser() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        LifecycleFixtures.BeforeEachProbe.bodyExecuted = false;
        for (Class<?> probe : new Class<?>[]{LifecycleFixtures.BeforeEachProbe.class, LifecycleFixtures.AfterEachProbe.class}) {
            var observed = execute(probe, false);
            Assertions.assertEquals(1, observed.getTestsFailedCount());
            Assertions.assertTrue(observed.getFailures().getFirst().getException().getMessage().startsWith("consumer "));
        }
        Assertions.assertFalse(LifecycleFixtures.BeforeEachProbe.bodyExecuted);
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void disabledAndRepeatedInvocationsRetainTheirNativeMeaning() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        Assertions.assertEquals(1, execute(LifecycleFixtures.DisabledProbe.class, false).getTestsSkippedCount());
        Assertions.assertEquals(0, RecordingPort.closed);
        Assertions.assertEquals(2, execute(LifecycleFixtures.RepeatedProbe.class, false).getTestsSucceededCount());
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void businessFailureRemainsPrimaryWhenBrowserCleanupAlsoFails() throws Exception {
        FailureProbe.original = null; RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        var observed = execute(FailureProbe.class, false);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        var cause = observed.getFailures().getFirst().getException();
        Assertions.assertSame(FailureProbe.original, cause);
        Assertions.assertTrue(java.util.Arrays.stream(cause.getSuppressed())
                .anyMatch(failure -> "component close failure".equals(failure.getMessage())));
        Assertions.assertEquals(1, RecordingPort.closed);
    }

    @Test public void nativeJupiterSuccessAndAbortRemainDistinctAndReleaseTheirResources() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        Assertions.assertEquals(1, execute(SuccessProbe.class, false).getTestsSucceededCount());
        var aborted = execute(SkipProbe.class, false);
        Assertions.assertEquals(1, aborted.getTestsAbortedCount());
        Assertions.assertEquals(0, aborted.getTotalFailureCount());
        Assertions.assertEquals(1, execute(LifecycleFixtures.BeforeEachAbortProbe.class, false).getTestsAbortedCount());
        Assertions.assertEquals(3, RecordingPort.closed);
    }

    @Test public void parallelExecutionFailsBeforeAcquiringAReportOrBrowser() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        var observed = execute(SuccessProbe.class, true);
        Assertions.assertTrue(observed.getContainersFailedCount() > 0);
        Assertions.assertEquals(0, observed.getTestsStartedCount());
        Assertions.assertEquals(0, RecordingPort.closed);
        Assertions.assertTrue(observed.getFailures().getFirst().getException().getMessage().contains("UI-SEQUENTIAL"));
    }

    @Test public void aConcurrentOverrideCannotBypassSequentialAdmission() {
        var failure = Assertions.assertThrows(IllegalArgumentException.class,
                () -> UiTestExtension.requireSequential(false, ExecutionMode.CONCURRENT));
        Assertions.assertTrue(failure.getMessage().contains("Repair hint:"));
        UiTestExtension.requireSequential(false, ExecutionMode.SAME_THREAD);
    }

    @Test public void aCleanupOnlyFailureOrAnEmptyTestCannotProduceNativeSuccess() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        Assertions.assertEquals(1, execute(SuccessProbe.class, false).getTestsFailedCount());
        Assertions.assertEquals(1, RecordingPort.closed);
        RecordingPort.rejectCleanup = false;
        Assertions.assertEquals(1, execute(EmptyProbe.class, false).getTestsFailedCount());
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void setupFailureKeepsTheBodyUnexecutedAndDoesNotPublishSuccess() throws Exception {
        SetupProbe.bodyExecuted = false; RecordingPort.closed = 0;
        var observed = execute(SetupProbe.class, false);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals("component setup failure", observed.getFailures().getFirst().getException().getMessage());
        Assertions.assertFalse(SetupProbe.bodyExecuted);
        Assertions.assertEquals(0, RecordingPort.closed);
    }

    @Test public void cleanupFailureAfterAnAbortStillRejectsTheNativeRun() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        var observed = execute(SkipProbe.class, false);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals(0, observed.getTestsAbortedCount());
        Assertions.assertEquals(1, RecordingPort.closed);
    }

    @Test public void blockedReadPublishesOneNativeFailureAndDefersActualBrowserRelease() throws Exception {
        RecordingPort.rejectCleanup = false;
        BlockedReadProbe.entered = new CountDownLatch(1);
        BlockedReadProbe.drain = new CountDownLatch(1);
        BlockedReadProbe.released = new CountDownLatch(1);
        BlockedReadProbe.screenshots.set(0);
        var nativeRun = new FutureTask<>(() -> execute(BlockedReadProbe.class, false));
        Thread.startVirtualThread(nativeRun);
        try {
            Assertions.assertTrue(BlockedReadProbe.entered.await(60, TimeUnit.SECONDS));
            var observed = nativeRun.get(120, TimeUnit.SECONDS);
            Assertions.assertEquals(1, observed.getTestsFailedCount());
            Assertions.assertTrue(observed.getFailures().getFirst().getException().getMessage().contains("configured budget"));
            Assertions.assertEquals(1, BlockedReadProbe.released.getCount());
            Assertions.assertEquals(0, BlockedReadProbe.screenshots.get());
        } finally { BlockedReadProbe.drain.countDown(); }
        Assertions.assertTrue(BlockedReadProbe.released.await(5, TimeUnit.SECONDS));
    }

    private static TestExecutionSummary execute(Class<?> probe, boolean parallel) throws Exception {
        String previousOutput = System.getProperty("reports.directory"), previousUrl = System.getProperty("app.base.url");
        String previousTimeout = System.getProperty("ui.timeout.seconds");
        boolean deferredRead = probe == BlockedReadProbe.class;
        Path output = Files.createTempDirectory(Path.of("target"), "junit-component-").toAbsolutePath();
        try {
            System.setProperty("reports.directory", output.toString());
            System.setProperty("app.base.url", "https://component.example.invalid");
            if (deferredRead) System.setProperty("ui.timeout.seconds", "1");
            var request = LauncherDiscoveryRequestBuilder.request().selectors(DiscoverySelectors.selectClass(probe))
                    .configurationParameter("junit.jupiter.execution.parallel.enabled", Boolean.toString(parallel)).build();
            var listener = new SummaryGeneratingListener();
            var launcher = LauncherFactory.create();
            launcher.registerTestExecutionListeners(listener);
            launcher.execute(request);
            var summary = listener.getSummary();
            boolean disabled = probe == LifecycleFixtures.DisabledProbe.class;
            if (!parallel) Assertions.assertEquals(disabled ? 0 : probe == LifecycleFixtures.RepeatedProbe.class ? 2 : 1, summary.getTestsStartedCount(),
                    "NATIVE-DISCOVERY: Repair hint: the selected Jupiter probe must actually execute.");
            try (var files = Files.walk(output)) {
                var reports = files.filter(file -> file.getFileName().toString().equals("extent-report.html")).toList();
                Assertions.assertEquals(parallel || disabled ? 0 : 1, reports.size(),
                        "REPORT-NAME: Repair hint: publish one explicit Extent report after sequential admission.");
                if (!parallel && !disabled) {
                    var document = org.jsoup.Jsoup.parse(Files.readString(reports.getFirst()));
                    Assertions.assertTrue(document.select("#test-view .badge").stream().anyMatch(node -> node.text().equals("junit")),
                            "REPORT-RUNNER: Repair hint: publish the normalized junit badge in the original Tests view.");
                    boolean completedRelease = !deferredRead && !RecordingPort.rejectCleanup && probe != SetupProbe.class
                            && probe != LifecycleFixtures.AbortedSetupProbe.class;
                    Assertions.assertEquals(completedRelease, document.select("#test-view").text().contains("AND Release configured browser"),
                            "REPORT-CLEANUP: Repair hint: publish successful resource release only after the actual close returns.");
                    var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
                    var timings = mapper.readTree(reports.getFirst().resolveSibling("lifecycle.json").toFile());
                    Assertions.assertEquals(3, timings.path("schemaVersion").asInt());
                    String release = completedRelease ? "RELEASED" : deferredRead ? "DEFERRED"
                            : RecordingPort.rejectCleanup ? "FAILED" : "NOT_ACQUIRED";
                    for (var invocation : timings.path("invocations")) {
                        Assertions.assertEquals(release, invocation.path("releaseStatus").asText());
                        Assertions.assertTrue(invocation.path("releaseMillis").asDouble(-1) >= 0);
                        if (completedRelease || "FAILED".equals(release))
                            assertReleasePhases(invocation, completedRelease ? "COMPLETED" : "FAILED");
                        else Assertions.assertTrue(invocation.path("releasePhases").isArray() && invocation.path("releasePhases").isEmpty());
                    }
                    if (deferredRead) {
                        var audit = mapper.readTree(reports.getFirst().resolveSibling("audit.json").toFile());
                        var events = audit.path("cases").get(0).path("events");
                        Assertions.assertEquals(1, events.size(), "Publish one readiness failure without a lifecycle duplicate");
                        var event = events.get(0);
                        Assertions.assertEquals("FAILURE", event.path("kind").asText());
                        Assertions.assertEquals("Observe blocked browser read", event.path("title").asText());
                        Assertions.assertTrue(event.path("screenshotSha256").asText().isEmpty());
                    }
                }
            }
            return summary;
        } finally {
            restore("reports.directory", previousOutput); restore("app.base.url", previousUrl);
            if (deferredRead) restore("ui.timeout.seconds", previousTimeout);
        }
    }

    private static void assertReleasePhases(com.fasterxml.jackson.databind.JsonNode invocation, String browserStatus) {
        var phases = invocation.path("releasePhases");
        Assertions.assertEquals(3, phases.size());
        Assertions.assertEquals("context-close", phases.get(0).path("phase").asText());
        Assertions.assertEquals("browser-close", phases.get(1).path("phase").asText());
        Assertions.assertEquals("playwright-stop", phases.get(2).path("phase").asText());
        Assertions.assertEquals(browserStatus, phases.get(1).path("status").asText());
        Assertions.assertEquals("COMPLETED", phases.get(2).path("status").asText());
        for (var phase : phases) Assertions.assertTrue(phase.path("elapsedMillis").asDouble(-1) >= 0);
    }

    private static void restore(String name, String value) {
        if (value == null) System.clearProperty(name); else System.setProperty(name, value);
    }
}
