package com.atf.shop.pages;

import com.atf.ui.UiActions;

public final class ProductPage {
    private final UiActions ui;

    public ProductPage(UiActions ui) { this.ui = ui; }

    public void expectProductDetailsFor(String expected) {
        ui.expectPathPrefix("Product detail route", "/product/");
        ui.expectText("Selected product name is preserved", "[data-test='product-name']", expected);
        ui.expectText("Product detail offers its purchase action", "[data-test='add-to-cart']", "Add to cart");
    }
}
