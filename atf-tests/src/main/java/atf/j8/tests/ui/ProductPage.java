package atf.j8.tests.ui;

import atf.j8.ui.UiActions;

public final class ProductPage {
    private final UiActions ui;

    public ProductPage(UiActions ui) { this.ui = ui; }

    public void expectSelectedName(String expected) {
        ui.expectPathPrefix("Product detail route", "/product/");
        ui.expectText("Selected product name is preserved", "[data-test='product-name']", expected);
        ui.expectText("Product detail offers its purchase action", "[data-test='add-to-cart']", "Add to cart");
    }
}
