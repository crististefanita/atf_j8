package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.pages.ShopControl;
import com.atf.shop.contracts.OrderExpectation;
import com.atf.shop.contracts.ShopApiRules;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import com.atf.ui.api.BrowserApi;
import java.net.URI;
import java.util.List;

/** Preserves the reference home, filters, grid, product and cart preconditions. */
final class CatalogStage {
    private final UiActions ui;
    private final ShopEvidence evidence;
    private final ShopSettings settings;
    private final boolean api;

    CatalogStage(UiActions ui, ShopEvidence evidence, ShopSettings settings, boolean api) {
        this.ui = ui;
        this.evidence = evidence;
        this.settings = settings;
        this.api = api;
    }

    PreparedProduct prepare(URI baseUrl) {
        ui.open(baseUrl);
        home();
        filters();
        grid();
        long searchFence = ui.trafficMarker();
        ui.fill("Search configured product", ShopControl.SEARCH.selector(), settings.product());
        ui.click("Submit product search", ShopControl.SEARCH_SUBMIT.selector());
        var browserApi = new BrowserApi(ui, api);
        var search = browserApi.await(searchFence, row -> List.of("GET", "QUERY").contains(row.method())
                && row.url().getPath().equals("/products/search"), "catalog search");
        String selector = selectedProduct(settings.product());
        var selected = ui.await("Configured product appears", selector, () -> ui.observe(selector), state -> state.visible());
        String path = baseUrl.resolve(selected.href()).getRawPath();
        String id = path.substring(path.lastIndexOf('/') + 1);
        long detailFence = ui.trafficMarker();
        ui.click("Open configured product", selector);
        var product = ui.await("Product identity settles", ShopControl.PRODUCT_NAME.selector(), () -> ui.observe(ShopControl.PRODUCT_NAME.selector()), state -> state.visible() && state.text().equals(settings.product()));
        var rows = evidence.rendered(ShopControl.PRODUCT_NAME, ShopControl.PRICE, ShopControl.DESCRIPTION, ShopControl.QUANTITY, ShopControl.ADD_TO_CART);
        rows.addAll(evidence.interactive(ShopControl.QUANTITY, ShopControl.ADD_TO_CART));
        rows.add(Comparison.text("Configured product name", settings.product(), product.text()));
        String actualPath = ui.currentUrl().getRawPath();
        boolean routeMatches = path.startsWith("/product/") && !id.isBlank() && path.equals(actualPath);
        rows.add(new Comparison("Selected product route", path, actualPath, routeMatches));
        List<NetworkValidation> network = List.of();
        if (api && routeMatches) {
            var detail = browserApi.await(detailFence, row -> BrowserApi.route(row, "GET", "/products/" + id), "selected product detail");
            network = List.of(ShopApiRules.search(search, settings.product(), id), ShopApiRules.product(detail, settings.product(), id));
        }
        evidence.checkpoint("Configured product is ready to buy", rows, network);
        var expected = OrderExpectation.fromUi(ui.observe(ShopControl.PRICE.selector()).text(), settings.quantity());
        ui.fill("Set configured product quantity", ShopControl.QUANTITY.selector(), Integer.toString(settings.quantity()));
        long additionFence = ui.trafficMarker();
        ui.click("Add configured product to cart", ShopControl.ADD_TO_CART.selector());
        return new PreparedProduct(id, expected, additionFence);
    }

    private void home() {
        var rows = evidence.rendered(ShopControl.NAVIGATION, ShopControl.BRAND, ShopControl.BANNER);
        rows.add(Comparison.text("Navigation display", "flex", ui.observe(ShopControl.NAVIGATION.selector()).display()));
        rows.add(Comparison.text("Banner visibility", "visible", ui.observe(ShopControl.BANNER.selector()).visibility()));
        evidence.checkpoint("Catalog home structure", rows, List.of());
    }

    private void filters() {
        var rows = evidence.rendered(ShopControl.SORT, ShopControl.PRICE_RANGE, ShopControl.SEARCH, ShopControl.SEARCH_RESET,
                ShopControl.SEARCH_SUBMIT, ShopControl.CATEGORIES, ShopControl.BRANDS, ShopControl.ECO);
        int ranges = ui.observe(ShopControl.PRICE_RANGE.selector()).count();
        rows.add(new Comparison("Price range controls", ">= 2", Integer.toString(ranges), ranges >= 2));
        rows.add(Comparison.text("Sort display", "block", ui.observe(ShopControl.SORT.selector()).display()));
        rows.add(Comparison.text("Search visibility", "visible", ui.observe(ShopControl.SEARCH.selector()).visibility()));
        evidence.checkpoint("Catalog filters", rows, List.of());
    }

    private void grid() {
        var rows = evidence.rendered(ShopControl.CARDS, ShopControl.CARD_NAMES, ShopControl.CARD_IMAGES, ShopControl.PAGINATION, ShopControl.FOOTER);
        int cards = ui.observe(ShopControl.CARDS.selector()).count();
        rows.add(Comparison.text("Product card names", Integer.toString(cards), Integer.toString(ui.observe(ShopControl.CARD_NAMES.selector()).count())));
        rows.add(Comparison.text("Product card images", Integer.toString(cards), Integer.toString(ui.observe(ShopControl.CARD_IMAGES.selector()).count())));
        rows.add(Comparison.text("Product card display", "flex", ui.observe(ShopControl.CARDS.selector()).display()));
        rows.add(Comparison.text("Footer display", "block", ui.observe(ShopControl.FOOTER.selector()).display()));
        evidence.checkpoint("Catalog product grid", rows, List.of());
    }

    private static String selectedProduct(String name) {
        String quoted = "concat('" + name.replace("'", "',\"'\",'") + "','')";
        return "xpath=//a[starts-with(@data-test,'product-')][.//*[@data-test='product-name' and normalize-space(.)=" + quoted + "]]";
    }

    record PreparedProduct(String id, OrderExpectation expected, long additionFence) { }
}
