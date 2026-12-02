package com.atf.playwright;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ProviderTest {
    @Test public void startupUsesPreparedBrowsersAndTheConfiguredLaunchBudget() {
        var configuration = new RunConfiguration(Path.of("."), Engine.PLAYWRIGHT, true, Duration.ofSeconds(2),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        Assertions.assertEquals("1", PlaywrightProvider.runtimeOptions().env.get("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD"),
                "BROWSER-PREPARATION: Prepare Chromium before the test; opening a provider must not install browsers.");
        var options = PlaywrightProvider.launchOptions(configuration);
        Assertions.assertEquals(2000.0, options.timeout);
        Assertions.assertEquals(true, options.headless);
        Assertions.assertNull(options.executablePath, "An absent override must preserve the SDK-selected binary.");
    }

    @Test public void providerIdentityAndWrongEngineAdmissionDoNotLaunchABrowser() {
        var provider = new PlaywrightProvider(); Assertions.assertEquals(Engine.PLAYWRIGHT, provider.engine());
        var configuration = new RunConfiguration(Path.of("."), Engine.SELENIUM, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> provider.open(configuration));
    }
}
