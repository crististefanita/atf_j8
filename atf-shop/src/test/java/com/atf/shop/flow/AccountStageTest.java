package com.atf.shop.flow;

import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.core.UiAuditEvent;
import com.atf.shop.config.ShopCredentials;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AccountStageTest {
    @TempDir Path root;

    @Test public void anUnsettledUiRetainsTheOriginalLoginExchangeWithoutReplacingTheNativeCause() throws Exception {
        Path account = root.resolve("account.local.properties");
        ShopCredentials.synthetic().saveNew(account);
        var settings = new ShopSettings(URI.create("https://api.example.invalid"), "Pliers", 2, "Cash on Delivery",
                new ShopSettings.Guest("fixture@example.test", "Fixture", "Customer"),
                new ShopSettings.Billing("United States", "90210", "1", "Fixture Street", "Fixture City", "CA"), account);
        var exchange = new NetworkExchange(7, "POST", settings.api().resolve("/users/login"), 200,
                "{\"email\":\"[redacted]\",\"password\":\"[redacted]\"}", "{\"access_token\":\"[redacted]\"}", "application/json", 1);
        var events = new ArrayList<UiAuditEvent>();
        int[] clicks = {0};
        var engine = (UiEngine)Proxy.newProxyInstance(UiEngine.class.getClassLoader(), new Class<?>[]{UiEngine.class}, (proxy, method, args) -> switch (method.getName()) {
            case "navigate", "fill", "close" -> null;
            case "click" -> {
                clicks[0]++;
                yield null;
            }
            case "observe" -> new ElementState(args[0].equals("h1") ? "Login" : "", "", "", "", "block", "visible", true, true, 1, 100, 20);
            case "screenshot" -> new byte[0];
            case "trafficMarker" -> 0L;
            case "trafficSince" -> List.of(exchange);
            case "currentUrl" -> URI.create("https://ui.example.invalid/auth/login");
            case "description" -> "Component port";
            default -> throw new AssertionError("Unexpected port operation: " + method.getName());
        });
        var ui = new UiActions(engine, events::add, Duration.ofMillis(20));
        var stage = new AccountStage(ui, settings, new ShopEvidence(ui, false), URI.create("https://ui.example.invalid"));
        var original = Assertions.assertThrows(AssertionError.class, () -> stage.prepare(ShopScenario.EXISTING_ACCOUNT));
        Assertions.assertTrue(original.getMessage().contains("Account page is displayed"));
        Assertions.assertEquals(1, clicks[0]);
        var context = events.stream().filter(event -> event.title().equals("Customer session did not become ready")).findFirst().orElseThrow();
        Assertions.assertSame(exchange, context.exchanges().getFirst().exchange());
        Assertions.assertTrue(context.exchanges().getFirst().passed());
        Assertions.assertFalse(context.comparisons().getFirst().passed());
        Assertions.assertEquals("Login", context.comparisons().getFirst().actual());
        Assertions.assertEquals(1, original.getSuppressed().length,
                "SHOP-LOGIN-CONTEXT: Repair hint: retain both observed boundaries, preserve the UI timeout as primary and never repeat login to manufacture evidence.");
    }
}
