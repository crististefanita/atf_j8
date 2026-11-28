package atf.j8.testng;

import static atf.j8.testng.LifecycleFixtures.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;
import org.testng.Assert;
import org.testng.ITestListener;
import org.testng.ITestResult;
import org.testng.TestNG;
import org.testng.annotations.Test;
import org.testng.xml.XmlSuite;

public final class TestNgAdapterTest {
    @Test public void businessFailureRemainsPrimaryWhenBrowserCleanupAlsoFails() throws Exception {
        FailureProbe.original = null; RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        var observed = execute(FailureProbe.class);
        Assert.assertEquals(observed.getStatus(), ITestResult.FAILURE);
        Assert.assertSame(observed.getThrowable(), FailureProbe.original);
        Assert.assertTrue(java.util.Arrays.stream(observed.getThrowable().getSuppressed())
                .anyMatch(failure -> "component close failure".equals(failure.getMessage())));
        Assert.assertEquals(RecordingPort.closed, 1);
    }

    @Test public void nativeTestNgSuccessAndSkipRemainDistinctAndReleaseTheirResources() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = false;
        Assert.assertEquals(execute(SuccessProbe.class).getStatus(), ITestResult.SUCCESS);
        Assert.assertEquals(execute(SkipProbe.class).getStatus(), ITestResult.SKIP);
        Assert.assertEquals(RecordingPort.closed, 2);
    }

    @Test public void unsupportedParallelModeFailsBeforeAcquiringAReportOrBrowser() {
        var xml = new XmlSuite(); xml.setParallel(XmlSuite.ParallelMode.METHODS);
        var failure = Assert.expectThrows(IllegalArgumentException.class, () -> SuiteRuns.requireSequential(xml));
        Assert.assertTrue(failure.getMessage().contains("sequential"));
    }

    @Test public void aCleanupOnlyFailureOrAnEmptyTestCannotProduceNativeSuccess() throws Exception {
        RecordingPort.closed = 0; RecordingPort.rejectCleanup = true;
        Assert.assertEquals(execute(SuccessProbe.class).getStatus(), ITestResult.FAILURE);
        Assert.assertEquals(RecordingPort.closed, 1);
        RecordingPort.rejectCleanup = false;
        Assert.assertEquals(execute(EmptyProbe.class).getStatus(), ITestResult.FAILURE);
        Assert.assertEquals(RecordingPort.closed, 2);
    }

    @Test public void setupFailureKeepsTheBodyUnexecutedAndDoesNotPublishSuccess() throws Exception {
        SetupProbe.bodyExecuted = false;
        Assert.assertNotEquals(execute(SetupProbe.class).getStatus(), ITestResult.SUCCESS);
        Assert.assertFalse(SetupProbe.bodyExecuted);
    }

    private static ITestResult execute(Class<?> probe) throws Exception {
        String previousOutput = System.getProperty("reports.directory"), previousUrl = System.getProperty("app.base.url");
        Path output = Files.createTempDirectory(Path.of("target"), "testng-component-").toAbsolutePath();
        var captured = new AtomicReference<ITestResult>();
        try {
            System.setProperty("reports.directory", output.toString());
            System.setProperty("app.base.url", "https://component.example.invalid");
            var runner = new TestNG(); runner.setUseDefaultListeners(false); runner.setVerbose(0);
            runner.setTestClasses(new Class<?>[]{probe}); runner.addListener(new UiSuiteListener());
            runner.addListener(new ITestListener() {
                @Override public void onTestSuccess(ITestResult result) { captured.set(result); }
                @Override public void onTestFailure(ITestResult result) { captured.set(result); }
                @Override public void onTestSkipped(ITestResult result) { captured.set(result); }
            });
            runner.run();
            Assert.assertNotNull(captured.get(), "The native TestNG invocation must actually execute");
            try (var files = Files.walk(output)) { Assert.assertEquals(files.filter(file -> file.getFileName().toString().equals("index.html")).count(), 1L); }
            return captured.get();
        } finally {
            restore("reports.directory", previousOutput); restore("app.base.url", previousUrl);
        }
    }

    private static void restore(String name, String value) { if (value == null) System.clearProperty(name); else System.setProperty(name, value); }

}
