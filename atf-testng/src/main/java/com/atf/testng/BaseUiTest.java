package com.atf.testng;

import com.atf.core.Closeables;
import com.atf.core.Outcome;
import com.atf.core.RunConfiguration;
import com.atf.reporting.ReportCase;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngines;
import java.lang.reflect.Method;
import java.net.URI;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

/** TestNG owns invocation outcomes; the adapter preserves original failure and cleanup evidence. */
@Listeners(UiSuiteListener.class)
public abstract class BaseUiTest {
    private final ThreadLocal<Invocation> invocation = new ThreadLocal<>();

    @BeforeMethod(alwaysRun = true)
    public final void acquireBrowser(Method method, ITestContext context) {
        var run = SuiteRuns.acquire(context.getSuite());
        Test annotation = method.getAnnotation(Test.class);
        String title = annotation == null || annotation.description().isBlank() ? method.getName() : annotation.description();
        var report = run.openCase(getClass().getSimpleName(), getClass().getPackageName(), title);
        var current = new Invocation(run.configuration(), report);
        invocation.set(current);
        try {
            current.engine = openEngine(current.configuration);
            current.actions = new UiActions(current.engine, current.report, current.configuration.timeout());
            report.ready(current.engine.description());
        } catch (RuntimeException | Error failure) {
            current.setupFailure = failure;
            try { report.failure("Browser setup failed; test body was not executed", failure, null); }
            catch (RuntimeException | Error reportingFailure) { if (reportingFailure != failure) failure.addSuppressed(reportingFailure); }
            throw failure;
        }
    }

    protected UiEngine openEngine(RunConfiguration configuration) { return UiEngines.open(configuration); }
    protected final UiActions ui() { return current().actions; }
    protected final URI baseUrl() { return current().configuration.baseUrl(); }

    @AfterMethod(alwaysRun = true)
    public final void releaseBrowser(ITestResult result) {
        var current = invocation.get();
        if (current == null) return;
        boolean skipped = result.getStatus() == ITestResult.SKIP && current.setupFailure == null;
        Throwable primary = current.setupFailure != null ? current.setupFailure : skipped ? null : result.getThrowable();
        boolean hadPrimary = primary != null;
        try {
            if (skipped) current.report.skipped(result.getThrowable() == null ? "TestNG skipped the invocation" : result.getThrowable().getMessage());
            if (primary != null && current.setupFailure == null) {
                byte[] screenshot = null;
                if (current.engine != null) try { screenshot = current.engine.screenshot(); }
                catch (RuntimeException | Error capture) { if (capture != primary) primary.addSuppressed(capture); }
                try { current.report.failure("Test failure diagnostic", primary, screenshot); }
                catch (RuntimeException | Error reportingFailure) { if (reportingFailure != primary) primary.addSuppressed(reportingFailure); }
            }
            try { current.report.beginCleanup(primary != null ? Outcome.FAIL : skipped ? Outcome.SKIP : Outcome.PASS); }
            catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
            if (current.engine != null) try { current.engine.close(); }
            catch (RuntimeException | Error failure) {
                primary = preserve(primary, failure);
                try { current.report.failure("Browser cleanup failed", failure, null); }
                catch (RuntimeException | Error reportingFailure) { if (reportingFailure != primary) primary.addSuppressed(reportingFailure); }
            }
            Outcome requested = primary != null ? Outcome.FAIL : result.getStatus() == ITestResult.SKIP ? Outcome.SKIP : Outcome.PASS;
            try {
                if (current.report.finish(requested) == Outcome.FAIL && primary == null)
                    primary = new AssertionError("The report contains a rejected or missing auditable comparison");
            } catch (RuntimeException | Error failure) { primary = preserve(primary, failure); }
            if (primary != null) { result.setThrowable(primary); result.setStatus(ITestResult.FAILURE); }
            if (!hadPrimary && current.setupFailure == null && primary != null) {
                if (primary instanceof Error failure) throw failure;
                if (primary instanceof RuntimeException failure) throw failure;
                throw new IllegalStateException("UI cleanup failed", primary);
            }
        } finally {
            try {
                if (primary != null) Closeables.suppress(primary, current.report);
                else current.report.close();
            } finally { invocation.remove(); }
        }
    }

    private Invocation current() {
        var value = invocation.get();
        if (value == null || value.actions == null) throw new IllegalStateException("No active UI invocation; use BaseUiTest through TestNG");
        return value;
    }

    private static Throwable preserve(Throwable primary, Throwable next) {
        if (primary == null) return next;
        if (primary != next) primary.addSuppressed(next);
        return primary;
    }

    private static final class Invocation {
        final RunConfiguration configuration;
        final ReportCase report;
        UiEngine engine;
        UiActions actions;
        Throwable setupFailure;
        Invocation(RunConfiguration configuration, ReportCase report) { this.configuration = configuration; this.report = report; }
    }
}
