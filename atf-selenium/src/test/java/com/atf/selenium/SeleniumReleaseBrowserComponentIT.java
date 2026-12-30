package com.atf.selenium;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.ReleasePhase;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Verifies the configured desktop viewport, passive capture and owned Chrome release. */
public final class SeleniumReleaseBrowserComponentIT {
    private static final String RESPONSE = "{\"mode\":\"desktop\"}";
    private static final String PAGE = """
            <!doctype html><main hidden></main><script>
            fetch('/probe').then(response => response.json()).then(data => {
              const main = document.querySelector('main');
              main.textContent = innerWidth + 'x' + innerHeight + ' ' + data.mode;
              main.hidden = false;
            });
            </script>
            """;

    @Test void theOwnedSessionAndProfileProduceSeparateReleaseMeasurements() throws Exception {
        var server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> respond(exchange, "text/html; charset=utf-8", PAGE));
        server.createContext("/probe", exchange -> respond(exchange, "application/json", RESPONSE));
        server.start();
        try {
            verifySession(URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/"));
        } finally {
            server.stop(0);
        }
    }

    private static void verifySession(URI origin) throws IOException {
        var configuration = new RunConfiguration(RunConfiguration.findRoot(), Engine.SELENIUM, true,
                Duration.ofSeconds(60), 907, 703, origin, binary("ui.browser.binary"), binary("ui.driver.binary"),
                Path.of("target/browser-components"));
        var engine = new SeleniumProvider().open(configuration);
        try (engine) {
            engine.captureTraffic(origin);
            long marker = engine.trafficMarker();
            engine.navigate(origin);
            Assertions.assertEquals("907x703 desktop", engine.text("main"));
            var screenshot = ImageIO.read(new ByteArrayInputStream(engine.screenshot()));
            Assertions.assertNotNull(screenshot);
            Assertions.assertEquals(configuration.width(), screenshot.getWidth());
            Assertions.assertEquals(configuration.height(), screenshot.getHeight());
            var exchanges = engine.trafficSince(marker).stream()
                    .filter(exchange -> exchange.url().equals(origin.resolve("/probe"))).toList();
            Assertions.assertEquals(1, exchanges.size(), "Capture the single original HTTP exchange");
            var exchange = exchanges.getFirst();
            Assertions.assertEquals(200, exchange.status());
            Assertions.assertEquals(RESPONSE, exchange.responseJson());
        }
        var phases = engine.releasePhases();
        engine.close();
        Assertions.assertEquals(List.of("webdriver-quit", "profile-cleanup"), phases.stream().map(ReleasePhase::phase).toList());
        Assertions.assertTrue(phases.stream().allMatch(row -> row.status() == ReleasePhase.Status.COMPLETED
                && Double.isFinite(row.elapsedMillis()) && row.elapsedMillis() >= 0));
        Assertions.assertTrue(phases.stream().mapToDouble(ReleasePhase::elapsedMillis).sum() < configuration.timeout().toMillis(),
                "The owned browser and profile must release within the component deadline");
        Assertions.assertEquals(phases, engine.releasePhases());
        System.out.println("ATF_SELENIUM_RELEASE " + phases);
    }

    private static void respond(HttpExchange exchange, String type, String body) throws IOException {
        try (exchange) {
            byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", type);
            exchange.sendResponseHeaders(200, bytes.length);
            exchange.getResponseBody().write(bytes);
        }
    }

    private static Path binary(String name) {
        String value = System.getProperty(name, "").strip();
        if (value.isEmpty()) throw new IllegalStateException("Prepare the local browser component binary and set " + name);
        return Path.of(value);
    }
}
