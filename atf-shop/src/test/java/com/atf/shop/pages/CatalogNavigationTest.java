package com.atf.shop.pages;

import com.atf.core.Comparison;
import com.atf.core.ElementState;
import com.atf.core.audit.UiAuditEvent;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class CatalogNavigationTest {
    @Test
    void refusesDifferentProductIdEvenWhenTheNameMatches() {
        URI catalog = URI.create("https://ui.example.invalid/");
        String selectedRoute = "/product/catalog-a";
        String redirectedRoute = "/product/catalog-b";
        String productName = "Pliers";
        var currentUrl = new AtomicReference<>(catalog);
        var events = new ArrayList<UiAuditEvent>();
        var engine = (UiEngine) Proxy.newProxyInstance(UiEngine.class.getClassLoader(), new Class<?>[]{UiEngine.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "text" -> {
                        Assertions.assertEquals(ShopControl.CARD_NAMES.selector(), args[0]);
                        yield productName;
                    }
                    case "observe" -> {
                        if (ShopControl.CARDS.selector().equals(args[0])) yield visible("", selectedRoute);
                        Assertions.assertEquals(ShopControl.PRODUCT_NAME.selector(), args[0]);
                        Assertions.assertEquals(redirectedRoute, currentUrl.get().getRawPath());
                        yield visible(productName, "");
                    }
                    case "click" -> {
                        Assertions.assertEquals(ShopControl.CARDS.selector(), args[0]);
                        currentUrl.set(catalog.resolve(redirectedRoute));
                        yield null;
                    }
                    case "currentUrl" -> currentUrl.get();
                    case "screenshot" -> new byte[0];
                    default -> throw new AssertionError("Unexpected catalog operation: " + method.getName());
                });
        var ui = new UiActions(engine, events::add, Duration.ofSeconds(2));
        var page = new CatalogPage(ui);
        String selectedName = page.firstProductName();

        var refusal = Assertions.assertThrows(AssertionError.class, page::openFirstProduct);

        var route = events.getLast();
        Assertions.assertAll(
                () -> Assertions.assertEquals(selectedName, new ProductPage(ui).observedName()),
                () -> Assertions.assertEquals("Product detail preserves catalog route", route.title()),
                () -> Assertions.assertSame(refusal, route.failure()),
                () -> Assertions.assertEquals(
                        List.of(new Comparison("Selected product route", selectedRoute, redirectedRoute, false)),
                        route.comparisons()));
    }

    private static ElementState visible(String text, String href) {
        return new ElementState(text, "", href, "", "block", "visible", true, true, 1, 100, 20);
    }
}
