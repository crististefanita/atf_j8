package com.atf.selenium;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class ProviderTest {
    @Test public void providerIdentityAndWrongEngineAdmissionDoNotLaunchABrowser() {
        var provider = new SeleniumProvider(); Assert.assertEquals(provider.engine(), Engine.SELENIUM);
        var configuration = new RunConfiguration(Path.of("."), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        Assert.expectThrows(IllegalArgumentException.class, () -> provider.open(configuration));
    }
}
