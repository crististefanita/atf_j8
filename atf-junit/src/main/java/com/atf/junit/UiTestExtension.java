package com.atf.junit;

import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.reporting.ReportCase;
import com.atf.reporting.ReportRun;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.opentest4j.TestAbortedException;

/** Publishes one report per engine selection and preserves each invocation's resource and verdict ownership. */
public final class UiTestExtension implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback {
    private static final ExtensionContext.Namespace OWNER = ExtensionContext.Namespace.create(UiTestExtension.class);

    @Override public void beforeAll(ExtensionContext context) { requireSequential(context); }

    @Override public void beforeEach(ExtensionContext context) {
        requireSequential(context);
        var test = (BaseUiTest) context.getRequiredTestInstance();
        var owner = context.getRoot();
        var holder = owner.getStore(OWNER).getOrComputeIfAbsent("run",
                key -> new SelectionRun(RunConfiguration.load()), SelectionRun.class);
        var run = holder.run;
        if (!run.configuration().equals(RunConfiguration.load()))
            throw new IllegalStateException("UI-SELECTION: Keep one immutable engine configuration for the whole native selection.");
        var report = run.openCase(context.getRequiredTestClass().getSimpleName(),
                context.getRequiredTestClass().getPackageName(), context.getDisplayName(), context.getRequiredTestMethod().getName());
        var current = new Invocation(run.configuration(), report);
        current.holder = holder;
        current.identity = context.getRequiredTestClass().getName() + '#' + context.getRequiredTestMethod().getName();
        test.invocation = current;
        System.out.println("ATF_REPORT_RUN " + run.runId());
        try {
            long acquisition = System.nanoTime();
            try { current.engine = test.openEngine(current.configuration); }
            finally { current.acquireNanos = System.nanoTime() - acquisition; }
            current.actions = new UiActions(current.engine, report, current.configuration.timeout());
            report.beginSetup(current.engine.description());
            long preparation = System.nanoTime();
            try { test.prepareScenario(); }
            finally { current.prepareNanos = System.nanoTime() - preparation; }
            report.ready();
        } catch (RuntimeException | Error failure) {
            Throwable primary = failure instanceof TestAbortedException
                    ? new IllegalStateException("UI-SETUP: Browser initialization was aborted before a valid session existed", failure) : failure;
            current.setupFailure = primary;
            try {
                if (!report.hasReportedFailure(primary)) report.failure("Browser setup failed; test body was not executed", primary, null);
            }
            catch (RuntimeException | Error diagnostic) { preserve(primary, diagnostic); }
            if (primary instanceof Error error) throw error;
            throw (RuntimeException) primary;
        }
    }

    @Override public void afterEach(ExtensionContext context) throws Exception {
        var test = (BaseUiTest) context.getRequiredTestInstance();
        var current = test.invocation;
        if (current == null) return;

        Throwable nativeCause = context.getExecutionException().orElse(null);
        boolean aborted = nativeCause instanceof TestAbortedException && current.setupFailure == null;
        Throwable original = current.setupFailure != null ? current.setupFailure : aborted ? null : nativeCause;
        Throwable primary = original;
        try {
            primary = recordBodyOutcome(current, nativeCause, aborted, primary);
            primary = releaseBrowser(current, aborted, primary);
            primary = finishReport(current.report, aborted, primary);
        } finally {
            try {
                primary = closeReport(current, primary);
            } finally {
                test.invocation = null;
            }
        }
        // Jupiter owns the original body or setup failure.
        if (primary != null && original == null) rethrow(primary);
    }

    private static Throwable recordBodyOutcome(Invocation current, Throwable nativeCause, boolean aborted, Throwable primary) {
        if (aborted) {
            try { current.report.skipped(nativeCause.getMessage()); }
            catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
        }
        if (primary == null || current.setupFailure != null || current.report.hasReportedFailure(primary)) return primary;

        byte[] screenshot = null;
        if (current.engine != null && (current.actions == null || current.actions.browserAvailable())) {
            try { screenshot = current.engine.screenshot(); }
            catch (RuntimeException | Error capture) { preserve(primary, capture); }
        }
        try { current.report.failure("Test failure diagnostic", primary, screenshot); }
        catch (RuntimeException | Error diagnostic) { preserve(primary, diagnostic); }
        return primary;
    }

    private static Throwable releaseBrowser(Invocation current, boolean aborted, Throwable primary) {
        try { current.report.beginCleanup(outcome(primary, aborted)); }
        catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }

        Throwable releaseFailure = current.releaseBrowser();
        if (releaseFailure != null) {
            primary = preserve(primary, releaseFailure);
            try { current.report.failure("Browser cleanup failed", releaseFailure, null, current.releaseNanos); }
            catch (RuntimeException | Error diagnostic) { preserve(primary, diagnostic); }
        }
        if (current.releaseStatus == ReleaseStatus.RELEASED) {
            try {
                current.report.released(current.configuration.engine().id() + " · " + current.releaseNanos / 1_000_000 + " ms");
            } catch (RuntimeException | Error diagnostic) {
                primary = preserve(primary, diagnostic);
            }
        }
        return primary;
    }

    private static Throwable finishReport(ReportCase report, boolean aborted, Throwable primary) {
        try {
            if (report.finish(outcome(primary, aborted)) == Outcome.FAIL && primary == null) {
                return new AssertionError("The report contains a rejected or missing auditable comparison");
            }
        } catch (RuntimeException | Error failure) {
            return preserve(primary, failure);
        }
        return primary;
    }

    private static Throwable closeReport(Invocation current, Throwable primary) {
        try {
            current.report.close();
            return primary;
        } catch (RuntimeException | Error failure) {
            return preserve(primary, failure);
        } finally {
            current.holder.timings.add(current.timings());
        }
    }

    private static Outcome outcome(Throwable failure, boolean aborted) {
        if (failure != null) return Outcome.FAIL;
        return aborted ? Outcome.SKIP : Outcome.PASS;
    }

    private static void requireSequential(ExtensionContext context) {
        requireSequential(context.getConfigurationParameter("junit.jupiter.execution.parallel.enabled")
                .map(Boolean::parseBoolean).orElse(false), context.getExecutionMode());
    }

    static void requireSequential(boolean parallelEnabled, ExecutionMode mode) {
        if (parallelEnabled || mode != ExecutionMode.SAME_THREAD)
            throw new IllegalArgumentException("UI-SEQUENTIAL: Repair hint: disable Jupiter parallel execution and use SAME_THREAD before allocating reports or browsers.");
    }

    private static Throwable preserve(Throwable primary, Throwable next) {
        if (primary == null) return next;
        if (primary != next) primary.addSuppressed(next);
        return primary;
    }

    private static void rethrow(Throwable cause) throws Exception {
        if (cause instanceof Error failure) throw failure;
        if (cause instanceof Exception failure) throw failure;
        throw new IllegalStateException("UI cleanup failed", cause);
    }

    private static final class SelectionRun implements AutoCloseable {
        final ReportRun run;
        final java.util.List<java.util.Map<String,Object>> timings = new java.util.ArrayList<>();
        final long openNanos;
        SelectionRun(RunConfiguration configuration) {
            long start = System.nanoTime();
            run = new ReportRun(configuration, "Application acceptance");
            openNanos = System.nanoTime() - start;
        }

        @Override public void close() throws Exception {
            long start = System.nanoTime();
            Throwable primary = null;
            try { run.close(); }
            catch (RuntimeException | Error failure) { primary = failure; }
            finally {
                var receipt = java.util.Map.of("schemaVersion", 3, "engine", run.configuration().engine().id(),
                        "clock", "System.nanoTime", "reportOpenMillis", openNanos / 1e6,
                        "reportCloseMillis", (System.nanoTime() - start) / 1e6, "invocations", timings);
                try { java.nio.file.Files.writeString(run.path().resolveSibling("lifecycle.json"),
                        new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(receipt) + "\n"); }
                catch (Exception diagnostic) { primary = preserve(primary, diagnostic); }
            }
            if (primary != null) rethrow(primary);
        }
    }

    enum ReleaseStatus { NOT_ACQUIRED, RELEASED, DEFERRED, FAILED }

    static final class Invocation {
        final RunConfiguration configuration;
        final ReportCase report;
        UiEngine engine;
        UiActions actions;
        Throwable setupFailure;
        SelectionRun holder;
        String identity;
        long acquireNanos, prepareNanos, releaseNanos;
        ReleaseStatus releaseStatus = ReleaseStatus.NOT_ACQUIRED;
        Invocation(RunConfiguration configuration, ReportCase report) { this.configuration = configuration; this.report = report; }

        private java.util.Map<String, Object> timings() {
            var phases = releaseStatus == ReleaseStatus.RELEASED || releaseStatus == ReleaseStatus.FAILED
                    ? engine.releasePhases() : java.util.List.of();
            return java.util.Map.of("identity", identity,
                    "acquireMillis", acquireNanos / 1e6, "prepareMillis", prepareNanos / 1e6,
                    "releaseMillis", releaseNanos / 1e6, "releaseStatus", releaseStatus.name(), "releasePhases", phases);
        }

        Throwable releaseBrowser() {
            if (engine == null) return null;
            long started = System.nanoTime();
            try {
                if (actions == null) {
                    engine.close();
                    releaseStatus = ReleaseStatus.RELEASED;
                } else {
                    releaseStatus = actions.releaseBrowser() ? ReleaseStatus.RELEASED : ReleaseStatus.DEFERRED;
                }
                return null;
            } catch (RuntimeException | Error failure) {
                releaseStatus = ReleaseStatus.FAILED;
                return failure;
            } finally { releaseNanos = System.nanoTime() - started; }
        }
    }
}
