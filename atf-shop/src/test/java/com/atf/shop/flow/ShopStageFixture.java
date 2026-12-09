package com.atf.shop.flow;

import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.core.audit.UiAuditEvent;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.pages.ShopControl;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;

final class ShopStageFixture {
    static final URI UI_ORIGIN = URI.create("https://ui.example.invalid");
    private static final URI API_ORIGIN = URI.create("https://api.example.invalid");
    private final NetworkExchange captured;
    private final List<String> accountHeadings;
    private final List<UiAuditEvent> events = new ArrayList<>();
    private int clicks;
    private int accountReads;
    private int confirmationReads;

    ShopStageFixture(NetworkExchange captured, String... accountHeadings) {
        this.captured = captured;
        this.accountHeadings = List.of(accountHeadings);
    }

    UiActions actions(Duration budget) {
        var engine = (UiEngine) Proxy.newProxyInstance(UiEngine.class.getClassLoader(), new Class<?>[]{UiEngine.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "navigate", "fill", "close" -> null;
                    case "click" -> {
                        clicks++;
                        yield null;
                    }
                    case "observe" -> observe((String) args[0]);
                    case "screenshot" -> new byte[0];
                    case "trafficMarker" -> 0L;
                    case "trafficSince" -> List.of(captured);
                    case "currentUrl" -> UI_ORIGIN.resolve("/auth/login");
                    case "description" -> "Shop stage component port";
                    default -> throw new AssertionError("Unexpected port operation: " + method.getName());
                });
        return new UiActions(engine, events::add, budget);
    }

    private ElementState observe(String selector) {
        String text = "";
        if (ShopControl.ACCOUNT.selector().equals(selector)) {
            text = accountHeadings.get(Math.min(accountReads++, accountHeadings.size() - 1));
        } else if (ShopControl.CONFIRMATION.selector().equals(selector)) {
            confirmationReads++;
        }
        return new ElementState(text, "", "", "", "block", "visible", true, true, 1, 100, 20);
    }

    UiAuditEvent event(String title) {
        var matching = events.stream().filter(event -> event.title().equals(title)).toList();
        Assertions.assertEquals(1, matching.size(), "Publish one audit event for " + title);
        return matching.getFirst();
    }

    int clicks() { return clicks; }

    int accountReads() { return accountReads; }

    int confirmationReads() { return confirmationReads; }

    static NetworkExchange exchange(String path, int status, String request, String response) {
        return new NetworkExchange(1, "POST", API_ORIGIN.resolve(path), status, request, response, "application/json", 100);
    }

    static ShopSettings settings(Path account) {
        return new ShopSettings(API_ORIGIN, "Pliers", 2, "Cash on Delivery",
                new ShopSettings.Guest("fixture@example.test", "Fixture", "Customer"),
                new ShopSettings.Billing("United States", "90210", "1", "Fixture Street", "Fixture City", "CA"), account);
    }
}
