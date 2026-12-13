package com.atf.shop.pages;

import com.atf.core.Comparison;
import com.atf.core.ElementState;
import com.atf.ui.UiActions;
import java.net.URI;
import java.util.List;

/** Application selectors stay with the consumer, outside the browser adapters. */
public final class CatalogPage {
    private static final String CARD = "a[data-test^='product-']";
    private static final String NAME = CARD + " [data-test='product-name']";
    private final UiActions ui;

    public CatalogPage(UiActions ui) { this.ui = ui; }

    public void open(URI baseUrl) { ui.open(baseUrl); }

    public String firstProductName() { return ui.readText("Observe first catalog product", NAME); }

    public void openFirstProduct() {
        var card = ui.await("Selected product card appears", CARD, () -> ui.observe(CARD), ElementState::visible);
        String expected = ui.currentUrl().resolve(card.href()).getRawPath();
        ui.click("Open the selected product", CARD);
        String actual = ui.await("Product page opens", "page URL", "path starts with /product/",
                () -> ui.currentUrl().getRawPath(), path -> path.startsWith("/product/"));
        ui.checkpoint("Product detail preserves catalog route", "Practice Shop",
                List.of(Comparison.text("Selected product route", expected, actual)), List.of());
    }
}
