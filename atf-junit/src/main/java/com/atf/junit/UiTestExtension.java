package com.atf.junit;

import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.reporting.ReportCase;
import com.atf.reporting.ReportRun;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.BeforeEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.parallel.ExecutionMode;
import org.opentest4j.TestAbortedException;

/** Publishes one report per test class and preserves native failures through resource release. */
public final class UiTestExtension implements BeforeAllCallback, BeforeEachCallback, AfterEachCallback, AfterAllCallback {
    private static final ExtensionContext.Namespace OWNER = ExtensionContext.Namespace.create(UiTestExtension.class);

    @Override public void beforeAll(ExtensionContext context) { requireSequential(context); }

    @Override public void beforeEach(ExtensionContext context) {
        requireSequential(context);
        var test = (BaseUiTest) context.getRequiredTestInstance();
        var owner = classContext(context);
        var holder = owner.getStore(OWNER).getOrComputeIfAbsent("run",
                key -> new ClassRun(new ReportRun(RunConfiguration.load(), context.getRequiredTestClass().getSimpleName())), ClassRun.class);
        var run = holder.run;
        var report = run.openCase(context.getRequiredTestClass().getSimpleName(),
                context.getRequiredTestClass().getPackageName(), context.getDisplayName(), context.getRequiredTestMethod().getName());
        var current = new Invocation(run.configuration(), report);
        test.invocation = current;
        try {
            current.engine = test.openEngine(current.configuration);
            current.actions = new UiActions(current.engine, report, current.configuration.timeout());
            report.beginSetup(current.engine.description());
            test.prepareScenario();
            report.ready();
        } catch (RuntimeException | Error failure) {
            Throwable primary = failure instanceof TestAbortedException
                    ? new IllegalStateException("UI-SETUP: Browser initialization was aborted before a valid session existed", failure) : failure;
            current.setupFailure = primary;
            try { report.failure("Browser setup failed; test body was not executed", primary, null); }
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
        Throwable primary = current.setupFailure != null ? current.setupFailure : aborted ? null : nativeCause;
        Throwable original = primary;
        try {
            if (aborted) {
                try { current.report.skipped(nativeCause.getMessage()); }
                catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
            }
            if (primary != null && current.setupFailure == null) {
                byte[] screenshot = null;
                if (current.engine != null) try { screenshot = current.engine.screenshot(); }
                catch (RuntimeException | Error capture) { preserve(primary, capture); }
                try { current.report.failure("Test failure diagnostic", primary, screenshot); }
                catch (RuntimeException | Error diagnostic) { preserve(primary, diagnostic); }
            }
            try { current.report.beginCleanup(primary != null ? Outcome.FAIL : aborted ? Outcome.SKIP : Outcome.PASS); }
            catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
            boolean released = false;
            if (current.engine != null) try { current.engine.close(); released = true; }
            catch (RuntimeException | Error failure) {
                primary = preserve(primary, failure);
                try { current.report.failure("Browser cleanup failed", failure, null); }
                catch (RuntimeException | Error diagnostic) { preserve(primary, diagnostic); }
            }
            if (released) try { current.report.released(current.configuration.engine().id()); }
            catch (RuntimeException | Error diagnostic) { primary = preserve(primary, diagnostic); }
            try {
                Outcome requested = primary != null ? Outcome.FAIL : aborted ? Outcome.SKIP : Outcome.PASS;
                if (current.report.finish(requested) == Outcome.FAIL && primary == null)
                    primary = new AssertionError("The report contains a rejected or missing auditable comparison");
            } catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
        } finally {
            try { current.report.close(); }
            catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
            finally { test.invocation = null; }
        }
        // Jupiter already owns an existing cause. Only a new cleanup/contract failure is thrown here.
        if (primary != null && original == null) rethrow(primary);
    }

    @Override public void afterAll(ExtensionContext context) {
        var holder = context.getStore(OWNER).remove("run", ClassRun.class);
        if (holder != null) holder.close();
    }

    private static ExtensionContext classContext(ExtensionContext context) {
        while (context.getTestMethod().isPresent()) context = context.getParent().orElseThrow();
        return context;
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

    private static final class ClassRun implements AutoCloseable {
        final ReportRun run;
        ClassRun(ReportRun run) { this.run = run; }

        @Override public void close() { run.close(); }
    }

    static final class Invocation {
        final RunConfiguration configuration;
        final ReportCase report;
        UiEngine engine;
        UiActions actions;
        Throwable setupFailure;
        Invocation(RunConfiguration configuration, ReportCase report) { this.configuration = configuration; this.report = report; }
    }
}
