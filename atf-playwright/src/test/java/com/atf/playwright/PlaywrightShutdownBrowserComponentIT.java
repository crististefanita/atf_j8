package com.atf.playwright;

import com.microsoft.playwright.impl.driver.Driver;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Exercises the forced stop in the Node driver bundled with the Java SDK. */
public final class PlaywrightShutdownBrowserComponentIT {
    @Test void theDriverForcesItsOwnBrowserToExitWhenGracefulCloseStalls(@TempDir Path work) throws Exception {
        var driver = Driver.ensureDriverInstalled(Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"), false);
        Path script = work.resolve("forced-close.cjs");
        try (var source = getClass().getResourceAsStream("/playwright/forced-close.cjs")) {
            Files.copy(java.util.Objects.requireNonNull(source, "Missing forced close component fixture"), script);
        }
        var launcher = driver.createProcessBuilder();
        String node = launcher.command().getFirst();
        Path bundle = driver.driverDir().resolve("package/lib/coreBundle.js");
        Path result = work.resolve("forced-close.log");
        launcher.command(List.of(node, script.toString(), bundle.toString(), System.getProperty("ui.browser.binary", "")))
                .redirectErrorStream(true).redirectOutput(result.toFile());
        var process = launcher.start();
        try {
            Assertions.assertTrue(process.waitFor(90, TimeUnit.SECONDS), "The owned browser and driver must finish");
            var output = Files.readString(result);
            Assertions.assertEquals(0, process.exitValue(), output);
            Assertions.assertTrue(output.contains("ATF_PLAYWRIGHT_FORCED_CLOSE "), output);
            System.out.print(output);
        } finally {
            if (process.isAlive()) {
                process.descendants().forEach(ProcessHandle::destroyForcibly);
                process.destroyForcibly();
            }
        }
    }
}
