package com.atf.shop.ui;

import com.atf.junit.BaseUiTest;
import com.atf.shop.pages.CatalogPage;
import com.atf.shop.pages.ProductPage;
import org.junit.jupiter.api.Test;

public final class CatalogUiIT extends BaseUiTest {
    @Test
    @org.junit.jupiter.api.DisplayName("Catalog navigation preserves the selected product")
    public void selectedProductKeepsItsIdentityOnTheDetailPage() {
        var catalog = new CatalogPage(ui());
        catalog.open(baseUrl());
        String selected = catalog.firstProductName();
        ui().expectNonBlank("Catalog product has a name", selected);
        catalog.openFirstProduct();
        new ProductPage(ui()).expectProductDetailsFor(selected);
    }
}
