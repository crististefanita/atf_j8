package com.atf.selenium;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.ReleasePhase;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Verifies release phases on the local ChromeDriver provider. */
public final class SeleniumReleaseBrowserComponentIT {
    @Test void theOwnedSessionAndProfileProduceSeparateReleaseMeasurements() throws IOException {
        Path root = RunConfiguration.findRoot();
        var configuration = new RunConfiguration(root, Engine.SELENIUM, true, Duration.ofSeconds(60), 900, 700,
                URI.create("https://component.invalid"), binary("ui.browser.binary"), binary("ui.driver.binary"),
                Path.of("target/browser-components"));
        var engine = new SeleniumProvider().open(configuration);
        try (engine) {
            engine.navigate(URI.create("about:blank"));
            var image = ImageIO.read(new ByteArrayInputStream(engine.screenshot()));
            Assertions.assertEquals(configuration.width(), image.getWidth());
            Assertions.assertEquals(configuration.height(), image.getHeight());
        }
        var phases = engine.releasePhases();
        engine.close();
        Assertions.assertEquals(List.of("webdriver-quit", "profile-cleanup"), phases.stream().map(ReleasePhase::phase).toList());
        Assertions.assertTrue(phases.stream().allMatch(row -> row.status() == ReleasePhase.Status.COMPLETED
                && Double.isFinite(row.elapsedMillis()) && row.elapsedMillis() >= 0));
        Assertions.assertEquals(phases, engine.releasePhases());
        System.out.println("ATF_SELENIUM_RELEASE " + phases);
    }

    private static Path binary(String name) {
        String value = System.getProperty(name, "").strip();
        if (value.isEmpty()) throw new IllegalStateException("Prepare the local browser component binary and set " + name);
        return Path.of(value);
    }
}
