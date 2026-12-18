package com.atf.shop.pages;

import com.atf.core.Comparison;
import com.atf.ui.UiActions;
import java.util.List;

public final class ProductPage {
    private final UiActions ui;

    public ProductPage(UiActions ui) { this.ui = ui; }

    public String observedName() {
        String selector = ShopControl.PRODUCT_NAME.selector();
        var heading = ui.observe(selector);
        if (!heading.visible()) return "";
        String text = heading.text();
        if (!text.endsWith("ECO")) return text;
        var badge = ui.observe(selector + " > [data-test='eco-badge']");
        return badge.visible() && badge.text().equals("ECO") ? text.replaceFirst("\\s+ECO$", "") : text;
    }

    public void expectProductDetailsFor(String expected) {
        String name = ui.await("Product detail name appears", ShopControl.PRODUCT_NAME.selector(),
                this::observedName, value -> !value.isBlank());
        ui.checkpoint("Selected product name is preserved", ShopControl.PRODUCT_NAME.selector(),
                List.of(Comparison.text("Selected product name is preserved", expected, name)), List.of());
        ui.expectText("Product detail offers its purchase action", "[data-test='add-to-cart']", "Add to cart");
    }
}
