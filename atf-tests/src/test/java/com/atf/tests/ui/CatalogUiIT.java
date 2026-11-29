package com.atf.tests.ui;

import com.atf.testng.BaseUiTest;
import org.testng.annotations.Test;

public final class CatalogUiIT extends BaseUiTest {
    @Test(description = "Catalog navigation preserves the selected product")
    public void selectedProductKeepsItsIdentityOnTheDetailPage() {
        var catalog = new CatalogPage(ui());
        catalog.open(baseUrl());
        String selected = catalog.firstProductName();
        ui().expectNonBlank("Catalog product has a name", selected);
        catalog.openFirstProduct();
        new ProductPage(ui()).expectSelectedName(selected);
    }
}
