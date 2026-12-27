package com.atf.junit;

import com.atf.junit.LifecycleFixtures.BlockedReadProbe;
import com.atf.junit.LifecycleFixtures.EmptyProbe;
import com.atf.junit.LifecycleFixtures.FailureProbe;
import com.atf.junit.LifecycleFixtures.RecordingPort;
import com.atf.junit.LifecycleFixtures.SetupProbe;
import com.atf.junit.LifecycleFixtures.SkipProbe;
import com.atf.junit.LifecycleFixtures.SuccessProbe;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

public final class JUnitAdapterTest {
    private static final ObjectMapper JSON = new ObjectMapper();

    private enum ExpectedRelease { RELEASED, DEFERRED, FAILED, NOT_ACQUIRED }

    @BeforeEach
    void resetBrowserFixture() {
        RecordingPort.closed = 0;
        RecordingPort.rejectCleanup = false;
    }

    @Test public void aNativeSelectionSharesOnlyTheReportAndKeepsIndependentBrowsersAndOutcomes() throws Exception {
        Path output = Files.createTempDirectory(Path.of("target"), "selection-component-").toAbsolutePath();
        String previousOutput = System.getProperty("reports.directory");
        try {
            System.setProperty("reports.directory", output.toString());
            var result = launch(false, SuccessProbe.class, SkipProbe.class);

            Assertions.assertEquals(1, result.getTestsSucceededCount());
            Assertions.assertEquals(1, result.getTestsAbortedCount());
            Assertions.assertEquals(0, result.getContainersFailedCount());
            Assertions.assertEquals(2, RecordingPort.closed, "Each invocation must release its own browser");
            assertSharedSelectionEvidence(output);
        } finally {
            restore("reports.directory", previousOutput);
        }
    }

    @Test public void scenarioSetupFailurePreservesItsCauseAndReleasesTheAcquiredBrowser() throws Exception {
        RecordingPort.rejectCleanup = true;
        LifecycleFixtures.ScenarioSetupProbe.original = new IllegalStateException("scenario preparation failed");
        LifecycleFixtures.ScenarioSetupProbe.bodyExecuted = false;
        var observed = runProbe(LifecycleFixtures.ScenarioSetupProbe.class);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        var failure = observed.getFailures().getFirst().getException();
        Assertions.assertSame(LifecycleFixtures.ScenarioSetupProbe.original, failure);
        Assertions.assertFalse(LifecycleFixtures.ScenarioSetupProbe.bodyExecuted);
        Assertions.assertEquals(1, RecordingPort.closed);
        Assertions.assertTrue(Arrays.stream(failure.getSuppressed()).anyMatch(row -> row.getMessage().equals("component close failure")));
    }

    @Test public void anAbortedBrowserInitializationCannotDisguiseSetupFailureAsSkip() throws Exception {
        LifecycleFixtures.AbortedSetupProbe.original = new org.opentest4j.TestAbortedException("initialization abort");
        LifecycleFixtures.AbortedSetupProbe.bodyExecuted = false;
        var observed = runProbe(LifecycleFixtures.AbortedSetupProbe.class);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals(0, observed.getTestsAbortedCount());
        var failure = observed.getFailures().getFirst().getException();
        Assertions.assertTrue(failure.getMessage().contains("UI-SETUP"));
        Assertions.assertSame(LifecycleFixtures.AbortedSetupProbe.original, failure.getCause());
        Assertions.assertFalse(LifecycleFixtures.AbortedSetupProbe.bodyExecuted);
        Assertions.assertEquals(0, RecordingPort.closed);
    }

    @Test public void consumerLifecycleFailuresRemainNativeFailuresAndCloseTheBrowser() throws Exception {
        LifecycleFixtures.BeforeEachProbe.bodyExecuted = false;
        for (Class<?> probe : new Class<?>[]{LifecycleFixtures.BeforeEachProbe.class, LifecycleFixtures.AfterEachProbe.class}) {
            var observed = runProbe(probe);
            Assertions.assertEquals(1, observed.getTestsFailedCount());
            Assertions.assertTrue(observed.getFailures().getFirst().getException().getMessage().startsWith("consumer "));
        }
        Assertions.assertFalse(LifecycleFixtures.BeforeEachProbe.bodyExecuted);
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void disabledAndRepeatedInvocationsRetainTheirNativeMeaning() throws Exception {
        Assertions.assertEquals(1, runProbe(LifecycleFixtures.DisabledProbe.class).getTestsSkippedCount());
        Assertions.assertEquals(0, RecordingPort.closed);
        Assertions.assertEquals(2, runProbe(LifecycleFixtures.RepeatedProbe.class).getTestsSucceededCount());
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void businessFailureRemainsPrimaryWhenBrowserCleanupAlsoFails() throws Exception {
        FailureProbe.original = null;
        RecordingPort.rejectCleanup = true;
        var observed = runProbe(FailureProbe.class);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        var cause = observed.getFailures().getFirst().getException();
        Assertions.assertSame(FailureProbe.original, cause);
        Assertions.assertTrue(Arrays.stream(cause.getSuppressed())
                .anyMatch(failure -> "component close failure".equals(failure.getMessage())));
        Assertions.assertEquals(1, RecordingPort.closed);
    }

    @Test public void nativeJupiterSuccessAndAbortRemainDistinctAndReleaseTheirResources() throws Exception {
        Assertions.assertEquals(1, runProbe(SuccessProbe.class).getTestsSucceededCount());
        var aborted = runProbe(SkipProbe.class);
        Assertions.assertEquals(1, aborted.getTestsAbortedCount());
        Assertions.assertEquals(0, aborted.getTotalFailureCount());
        Assertions.assertEquals(1, runProbe(LifecycleFixtures.BeforeEachAbortProbe.class).getTestsAbortedCount());
        Assertions.assertEquals(3, RecordingPort.closed);
    }

    @Test public void parallelExecutionFailsBeforeAcquiringAReportOrBrowser() throws Exception {
        var observed = runProbe(SuccessProbe.class, true);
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
        RecordingPort.rejectCleanup = true;
        Assertions.assertEquals(1, runProbe(SuccessProbe.class).getTestsFailedCount());
        Assertions.assertEquals(1, RecordingPort.closed);
        RecordingPort.rejectCleanup = false;
        Assertions.assertEquals(1, runProbe(EmptyProbe.class).getTestsFailedCount());
        Assertions.assertEquals(2, RecordingPort.closed);
    }

    @Test public void setupFailureKeepsTheBodyUnexecutedAndDoesNotPublishSuccess() throws Exception {
        SetupProbe.bodyExecuted = false;
        var observed = runProbe(SetupProbe.class);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals("component setup failure", observed.getFailures().getFirst().getException().getMessage());
        Assertions.assertFalse(SetupProbe.bodyExecuted);
        Assertions.assertEquals(0, RecordingPort.closed);
    }

    @Test public void cleanupFailureAfterAnAbortStillRejectsTheNativeRun() throws Exception {
        RecordingPort.rejectCleanup = true;
        var observed = runProbe(SkipProbe.class);
        Assertions.assertEquals(1, observed.getTestsFailedCount());
        Assertions.assertEquals(0, observed.getTestsAbortedCount());
        Assertions.assertEquals(1, RecordingPort.closed);
    }

    @Test public void blockedReadPublishesOneNativeFailureAndDefersActualBrowserRelease() throws Exception {
        BlockedReadProbe.entered = new CountDownLatch(1);
        BlockedReadProbe.drain = new CountDownLatch(1);
        BlockedReadProbe.released = new CountDownLatch(1);
        BlockedReadProbe.screenshots.set(0);
        var nativeRun = new FutureTask<>(() -> runProbe(BlockedReadProbe.class));
        Thread.startVirtualThread(nativeRun);
        try {
            Assertions.assertTrue(BlockedReadProbe.entered.await(60, TimeUnit.SECONDS));
            var observed = nativeRun.get(120, TimeUnit.SECONDS);
            Assertions.assertEquals(1, observed.getTestsFailedCount());
            Assertions.assertTrue(observed.getFailures().getFirst().getException().getMessage().contains("configured budget"));
            Assertions.assertEquals(1, BlockedReadProbe.released.getCount());
            Assertions.assertEquals(0, BlockedReadProbe.screenshots.get());
        } finally {
            BlockedReadProbe.drain.countDown();
        }
        Assertions.assertTrue(BlockedReadProbe.released.await(5, TimeUnit.SECONDS));
    }

    private static TestExecutionSummary runProbe(Class<?> probe) throws Exception {
        return runProbe(probe, false);
    }

    private static TestExecutionSummary runProbe(Class<?> probe, boolean parallel) throws Exception {
        String previousOutput = System.getProperty("reports.directory");
        String previousUrl = System.getProperty("app.base.url");
        String previousTimeout = System.getProperty("ui.timeout.seconds");
        boolean blockedRead = probe == BlockedReadProbe.class;
        Path output = Files.createTempDirectory(Path.of("target"), "junit-component-").toAbsolutePath();
        try {
            System.setProperty("reports.directory", output.toString());
            System.setProperty("app.base.url", "https://component.example.invalid");
            if (blockedRead) {
                System.setProperty("ui.timeout.seconds", "1");
            }
            var summary = launch(parallel, probe);
            assertProbeEvidence(probe, parallel, output, summary);
            return summary;
        } finally {
            restore("reports.directory", previousOutput);
            restore("app.base.url", previousUrl);
            if (blockedRead) {
                restore("ui.timeout.seconds", previousTimeout);
            }
        }
    }

    private static TestExecutionSummary launch(boolean parallel, Class<?>... probes) {
        var selectors = Arrays.stream(probes).map(DiscoverySelectors::selectClass).toList();
        var request = LauncherDiscoveryRequestBuilder.request().selectors(selectors)
                .configurationParameter("junit.jupiter.execution.parallel.enabled", Boolean.toString(parallel)).build();
        var listener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, listener);
        return listener.getSummary();
    }

    private static List<Path> findReports(Path output) throws Exception {
        try (var files = Files.walk(output)) {
            return files.filter(file -> file.getFileName().toString().equals("extent-report.html")).toList();
        }
    }

    private static void assertSharedSelectionEvidence(Path output) throws Exception {
        var reports = findReports(output);
        Assertions.assertEquals(1, reports.size(), "One original report must cover the whole native selection");
        Path report = reports.getFirst();
        Assertions.assertEquals(2, readEvidence(report, "audit.json").path("cases").size());

        JsonNode lifecycle = readEvidence(report, "lifecycle.json");
        Assertions.assertEquals("System.nanoTime", lifecycle.path("clock").asText());
        var invocations = lifecycle.path("invocations");
        Assertions.assertEquals(2, invocations.size());
        for (var invocation : invocations) {
            for (String phase : List.of("acquireMillis", "prepareMillis", "releaseMillis")) {
                var elapsed = invocation.path(phase);
                Assertions.assertTrue(elapsed.isNumber() && elapsed.asDouble() >= 0, phase);
            }
            assertReleasePhases(invocation, "COMPLETED");
        }
    }

    private static void assertProbeEvidence(Class<?> probe, boolean parallel, Path output, TestExecutionSummary summary) throws Exception {
        boolean disabled = probe == LifecycleFixtures.DisabledProbe.class;
        if (!parallel) {
            int repetitions = probe == LifecycleFixtures.RepeatedProbe.class ? 2 : 1;
            Assertions.assertEquals(disabled ? 0 : repetitions, summary.getTestsStartedCount(),
                    "NATIVE-DISCOVERY: Repair hint: the selected Jupiter probe must actually execute.");
        }
        var reports = findReports(output);
        Assertions.assertEquals(parallel || disabled ? 0 : 1, reports.size(),
                "REPORT-NAME: Repair hint: publish one explicit Extent report after sequential admission.");
        if (!reports.isEmpty()) {
            assertInvocationEvidence(reports.getFirst(), expectedRelease(probe));
        }
    }

    private static ExpectedRelease expectedRelease(Class<?> probe) {
        if (probe == BlockedReadProbe.class) {
            return ExpectedRelease.DEFERRED;
        }
        if (probe == SetupProbe.class || probe == LifecycleFixtures.AbortedSetupProbe.class) {
            return ExpectedRelease.NOT_ACQUIRED;
        }
        return RecordingPort.rejectCleanup ? ExpectedRelease.FAILED : ExpectedRelease.RELEASED;
    }

    private static void assertInvocationEvidence(Path report, ExpectedRelease release) throws Exception {
        var document = Jsoup.parse(Files.readString(report));
        Assertions.assertTrue(document.select("#test-view .badge").stream().anyMatch(node -> node.text().equals("junit")),
                "REPORT-RUNNER: Repair hint: publish the normalized junit badge in the original Tests view.");
        Assertions.assertEquals(release == ExpectedRelease.RELEASED, document.select("#test-view").text().contains("AND Release configured browser"),
                "REPORT-CLEANUP: Repair hint: publish successful resource release only after the actual close returns.");

        JsonNode lifecycle = readEvidence(report, "lifecycle.json");
        Assertions.assertEquals(3, lifecycle.path("schemaVersion").asInt());
        for (var invocation : lifecycle.path("invocations")) {
            assertReleaseEvidence(invocation, release);
        }
        if (release == ExpectedRelease.DEFERRED) {
            assertBlockedReadAudit(report);
        }
    }

    private static void assertReleaseEvidence(JsonNode invocation, ExpectedRelease release) {
        Assertions.assertEquals(release.name(), invocation.path("releaseStatus").asText());
        Assertions.assertTrue(invocation.path("releaseMillis").asDouble(-1) >= 0);
        switch (release) {
            case RELEASED -> assertReleasePhases(invocation, "COMPLETED");
            case FAILED -> assertReleasePhases(invocation, "FAILED");
            case DEFERRED, NOT_ACQUIRED -> {
                var phases = invocation.path("releasePhases");
                Assertions.assertTrue(phases.isArray() && phases.isEmpty());
            }
        }
    }

    private static void assertBlockedReadAudit(Path report) throws Exception {
        var events = readEvidence(report, "audit.json").path("cases").get(0).path("events");
        Assertions.assertEquals(1, events.size(), "Publish one readiness failure without a lifecycle duplicate");
        var event = events.get(0);
        Assertions.assertEquals("FAILURE", event.path("kind").asText());
        Assertions.assertEquals("Observe blocked browser read", event.path("title").asText());
        Assertions.assertTrue(event.path("screenshotSha256").asText().isEmpty());
    }

    private static JsonNode readEvidence(Path report, String fileName) throws Exception {
        return JSON.readTree(report.resolveSibling(fileName).toFile());
    }

    private static void assertReleasePhases(JsonNode invocation, String browserStatus) {
        var phases = invocation.path("releasePhases");
        Assertions.assertEquals(3, phases.size());
        Assertions.assertEquals("context-close", phases.get(0).path("phase").asText());
        Assertions.assertEquals("browser-close", phases.get(1).path("phase").asText());
        Assertions.assertEquals("playwright-stop", phases.get(2).path("phase").asText());
        Assertions.assertEquals(browserStatus, phases.get(1).path("status").asText());
        Assertions.assertEquals("COMPLETED", phases.get(2).path("status").asText());
        for (var phase : phases) {
            Assertions.assertTrue(phase.path("elapsedMillis").asDouble(-1) >= 0);
        }
    }

    private static void restore(String name, String value) {
        if (value == null) {
            System.clearProperty(name);
        } else {
            System.setProperty(name, value);
        }
    }
}
