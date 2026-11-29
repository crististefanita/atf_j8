package com.atf.testng;

import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URI;
import javax.imageio.ImageIO;
import org.testng.SkipException;
import org.testng.annotations.Test;

/** Explicitly selected native TestNG probes; never discovered as the enclosing component suite. */
final class LifecycleFixtures {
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
        @Test public void declaresSkippedExecution() { throw new SkipException("Component skip control"); }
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

    static final class RecordingPort implements UiEngine {
        static int closed;
        static boolean rejectCleanup;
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
        @Override public void close() { closed++; if (rejectCleanup) throw new IllegalStateException("component close failure"); }
    }
}
