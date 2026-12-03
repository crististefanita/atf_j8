package com.atf.selenium;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.openqa.selenium.remote.http.HttpMethod;
import org.openqa.selenium.remote.http.HttpRequest;
import org.openqa.selenium.remote.http.HttpResponse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ProviderTest {
    @Test public void actionBudgetDoesNotShortenTheLifecycleTransportReadBudget() {
        var configuration = new RunConfiguration(Path.of("."), Engine.SELENIUM, true, Duration.ofSeconds(2),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        var client = SeleniumProvider.clientConfiguration(configuration);
        Assertions.assertEquals(Duration.ofSeconds(2), client.connectionTimeout());
        Assertions.assertEquals(org.openqa.selenium.remote.http.ClientConfig.defaultConfig().readTimeout(), client.readTimeout(),
                "The UI observation budget must not become the session creation or general command deadline");
        Assertions.assertTrue(client.readTimeout().compareTo(configuration.timeout()) > 0);
        var service = Assertions.assertInstanceOf(LocalChromeService.class, SeleniumProvider.driverService(configuration));
        Assertions.assertFalse(service.isRunning());
        Assertions.assertFalse(service.hasShutdownEndpoint(), "Close the owned process after W3C quit without an extra shutdown probe");
        service.close();
    }

    @Test public void onlyTerminalSessionDeletionUsesTheIndependentQuitBudget() throws Exception {
        var interrupted = new CountDownLatch(1);
        var calls = new java.util.concurrent.atomic.AtomicInteger();
        var filter = new SessionQuitFilter(Duration.ofMillis(300));
        var handler = filter.apply(request -> {
            calls.incrementAndGet();
            if (request.getUri().equals("/session/stalled")) {
                try { new CountDownLatch(1).await(); }
                catch (InterruptedException expected) { interrupted.countDown(); Thread.currentThread().interrupt(); }
            }
            return new HttpResponse().setStatus(200);
        });
        Assertions.assertEquals(200, handler.execute(new HttpRequest(HttpMethod.POST, "/session")).getStatus());
        Assertions.assertEquals(200, handler.execute(new HttpRequest(HttpMethod.DELETE, "/session/other/window")).getStatus());
        Assertions.assertEquals(200, handler.execute(new HttpRequest(HttpMethod.DELETE, "/session/healthy")).getStatus());
        var failure = Assertions.assertThrows(org.openqa.selenium.TimeoutException.class,
                () -> handler.execute(new HttpRequest(HttpMethod.DELETE, "/session/stalled")));
        Assertions.assertTrue(failure.getMessage().contains("quit response exceeded 300 ms"));
        Assertions.assertTrue(interrupted.await(2, TimeUnit.SECONDS), "Cancel the stalled terminal request");
        Assertions.assertEquals(4, calls.get(), "Execute each command only once, including a stalled quit");
    }

    @Test public void providerIdentityAndWrongEngineAdmissionDoNotLaunchABrowser() {
        var provider = new SeleniumProvider(); Assertions.assertEquals(Engine.SELENIUM, provider.engine());
        var configuration = new RunConfiguration(Path.of("."), Engine.PLAYWRIGHT, true, Duration.ofSeconds(1),
                800, 600, URI.create("https://example.invalid"), null, null, Path.of("target"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> provider.open(configuration));
    }
}
