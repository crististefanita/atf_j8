package com.atf.shop.flow;

import com.atf.core.ElementState;
import com.atf.shop.pages.ProductPage;
import com.atf.shop.pages.ShopControl;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

final class ProductNameTest {
    @ParameterizedTest
    @CsvSource({
            "Wood Saw ECO, true, ECO, Wood Saw",
            "Other Saw ECO, true, ECO, Other Saw",
            "Wood Saw ECO, false, ECO, Wood Saw ECO",
            "Wood Saw ECO, true, SALE, Wood Saw ECO",
            "Wood Saw ECOPRO, true, ECO, Wood Saw ECOPRO"
    })
    void projectsOnlyAnObservedEcoBadge(String heading, boolean visible, String badge, String name) {
        var fixture = new ShopStageFixture(null);
        var selector = ShopControl.PRODUCT_NAME.selector();
        var ui = fixture.actions(Duration.ofSeconds(1), value -> {
            if (value.equals(selector)) return state(heading, true);
            Assertions.assertEquals(selector + " > [data-test='eco-badge']", value);
            return state(badge, visible);
        });
        Assertions.assertEquals(name, new ProductPage(ui).observedName());
    }

    private static ElementState state(String text, boolean visible) {
        return new ElementState(text, "", "", "", "block", "visible", visible, true, 1, 100, 20);
    }
}
