package com.atf.playwright;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ProviderTest {
    @Test public void providerIdentityAndWrongEngineAdmissionDoNotLaunchABrowser() {
        var provider = new PlaywrightProvider(); Assertions.assertEquals(Engine.PLAYWRIGHT, provider.engine());
        var configuration = new RunConfiguration(Path.of("."), Engine.SELENIUM, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> provider.open(configuration));
    }
}
