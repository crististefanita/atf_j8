package com.atf.shop.flow;

import com.atf.shop.config.ShopSettings;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class ShopJourneyTest {
    @TempDir Path root;

    @Test public void preparingTwiceCannotRepeatBrowserTrafficSetup() {
        var captures = new AtomicInteger();
        var journey = journey(captures);
        journey.prepare(ShopScenario.GUEST_API);
        Assertions.assertThrows(IllegalStateException.class, () -> journey.prepare(ShopScenario.GUEST_API));
        Assertions.assertEquals(1, captures.get());
    }

    @Test public void preparedScenarioCannotBeReplacedBeforePurchaseActions() {
        var captures = new AtomicInteger();
        var journey = journey(captures);
        journey.prepare(ShopScenario.GUEST_UI);
        Assertions.assertThrows(IllegalStateException.class, () -> journey.purchase(ShopScenario.GUEST_API));
        Assertions.assertEquals(1, captures.get());
    }

    private ShopJourney journey(AtomicInteger captures) {
        var engine = (UiEngine) Proxy.newProxyInstance(UiEngine.class.getClassLoader(), new Class<?>[]{UiEngine.class}, (proxy, method, args) -> {
            if (method.getName().equals("captureTraffic")) {
                captures.incrementAndGet();
                return null;
            }
            throw new AssertionError("Unexpected browser operation before scenario admission: " + method.getName());
        });
        var settings = new ShopSettings(URI.create("https://api.example.invalid"), "Pliers", 2, "Cash on Delivery",
                new ShopSettings.Guest("fixture@example.test", "Fixture", "Customer"),
                new ShopSettings.Billing("United States", "90210", "1", "Fixture Street", "Fixture City", "CA"), root.resolve("account.local.properties"));
        var ui = new UiActions(engine, event -> {
            throw new AssertionError("Preparation emitted unexpected evidence");
        }, Duration.ofMillis(20));
        return new ShopJourney(ui, URI.create("https://ui.example.invalid"), settings);
    }
}
