package com.atf.shop.pages;

import com.atf.ui.UiActions;
import java.net.URI;

/** Application selectors stay with the consumer, outside the browser adapters. */
public final class CatalogPage {
    private static final String CARD = "a[data-test^='product-']";
    private static final String NAME = CARD + " [data-test='product-name']";
    private final UiActions ui;

    public CatalogPage(UiActions ui) { this.ui = ui; }

    public void open(URI baseUrl) { ui.open(baseUrl); }

    public String firstProductName() { return ui.readText("Observe first catalog product", NAME); }

    public void openFirstProduct() { ui.click("Open the selected product", CARD); }
}
