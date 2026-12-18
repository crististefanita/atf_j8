package com.atf.junit;

import com.atf.core.ElementState;
import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import org.opentest4j.TestAbortedException;
import org.junit.jupiter.api.Test;

/** Explicitly selected native JUnit probes; never discovered as the enclosing component suite. */
final class LifecycleFixtures {
    public static final class ScenarioSetupProbe extends BaseUiTest {
        static IllegalStateException original;
        static boolean bodyExecuted;
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Override protected void prepareScenario() { throw original; }

        @Test public void mustNotExecute() { bodyExecuted = true; }
    }
    public static final class AbortedSetupProbe extends BaseUiTest {
        static TestAbortedException original;
        static boolean bodyExecuted;
        @Override protected UiEngine openEngine(RunConfiguration configuration) { throw original; }

        @Test public void mustNotExecute() { bodyExecuted = true; }
    }

    public static final class BeforeEachAbortProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @org.junit.jupiter.api.BeforeEach public void declaresAbort() { throw new TestAbortedException("consumer assumption"); }

        @Test public void mustNotExecute() { throw new AssertionError("Aborted fixture body executed"); }
    }
    public static final class BeforeEachProbe extends BaseUiTest {
        static boolean bodyExecuted;
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @org.junit.jupiter.api.BeforeEach public void rejectsSetup() { throw new IllegalStateException("consumer beforeEach failure"); }

        @Test public void mustNotExecute() { bodyExecuted = true; }
    }

    public static final class AfterEachProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Test public void observesExpectedState() { ui().expectText("Component state", "#state", "observed"); }

        @org.junit.jupiter.api.AfterEach public void rejectsTeardown() { throw new IllegalStateException("consumer afterEach failure"); }
    }

    public static final class DisabledProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { throw new AssertionError("Disabled test allocated a browser"); }

        @Test @org.junit.jupiter.api.Disabled("Native disabled control") public void mustNotExecute() { throw new AssertionError("Disabled body executed"); }
    }

    public static final class RepeatedProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @org.junit.jupiter.api.RepeatedTest(2) public void observesExpectedState() { ui().expectText("Component state", "#state", "observed"); }
    }
    public static final class FailureProbe extends BaseUiTest {
        static AssertionError original;
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Test public void rejectsMismatch() {
            try { ui().expectText("Component state", "#state", "required"); }
            catch (AssertionError failure) { original = failure; throw failure; }
        }
    }

    public static final class SuccessProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Test public void observesExpectedState() { ui().expectText("Component state", "#state", "observed"); }
    }

    public static final class SkipProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Test public void declaresSkippedExecution() { throw new TestAbortedException("Component skip control"); }
    }

    public static final class EmptyProbe extends BaseUiTest {
        @Override protected UiEngine openEngine(RunConfiguration configuration) { return new RecordingPort(); }

        @Test public void hasNoBusinessComparison() { }
    }

    public static final class SetupProbe extends BaseUiTest {
        static boolean bodyExecuted;
        @Override protected UiEngine openEngine(RunConfiguration configuration) { throw new IllegalStateException("component setup failure"); }

        @Test public void mustNotExecute() { bodyExecuted = true; }
    }

    public static final class BlockedReadProbe extends BaseUiTest {
        static CountDownLatch entered, drain, released;
        static final AtomicInteger screenshots = new AtomicInteger();

        @Override protected UiEngine openEngine(RunConfiguration configuration) {
            return new RecordingPort() {
                @Override public ElementState observe(String css) {
                    entered.countDown();
                    try { drain.await(); }
                    catch (InterruptedException interrupted) {
                        Thread.currentThread().interrupt();
                        throw new AssertionError("The live read must not be interrupted", interrupted);
                    }
                    return ElementState.absent();
                }

                @Override public byte[] screenshot() { screenshots.incrementAndGet(); return super.screenshot(); }

                @Override public void close() { released.countDown(); }
            };
        }

        @Test public void blockedReadOutlivesTheReadinessDeadline() {
            ui().await("Observe blocked browser read", "#state", () -> ui().observe("#state"), ElementState::visible);
        }
    }

    static class RecordingPort implements UiEngine {
        static int closed;
        static boolean rejectCleanup;
        private final java.util.List<com.atf.ui.ReleasePhase> releasePhases = new java.util.ArrayList<>();
        @Override public void navigate(URI url) { }

        @Override public void click(String css) { }

        @Override public void fill(String css, String value) { }

        @Override public String text(String css) { return "observed"; }

        @Override public URI currentUrl() { return URI.create("https://component.example.invalid"); }

        @Override public String description() { return "Recording component port"; }

        @Override public byte[] screenshot() {
            try {
                var bytes = new ByteArrayOutputStream();
                ImageIO.write(new BufferedImage(80,60,BufferedImage.TYPE_INT_RGB), "png", bytes);
                return bytes.toByteArray();
            } catch (java.io.IOException failure) { throw new IllegalStateException(failure); }
        }

        @Override public java.util.List<com.atf.ui.ReleasePhase> releasePhases() { return java.util.List.copyOf(releasePhases); }

        @Override public void close() {
            closed++;
            com.atf.core.Closeables.closeAll(com.atf.ui.ReleasePhase.measure(releasePhases, "context-close", () -> { }),
                    com.atf.ui.ReleasePhase.measure(releasePhases, "browser-close", () -> {
                        if (rejectCleanup) throw new IllegalStateException("component close failure");
                    }), com.atf.ui.ReleasePhase.measure(releasePhases, "playwright-stop", () -> { }));
        }
    }
}
