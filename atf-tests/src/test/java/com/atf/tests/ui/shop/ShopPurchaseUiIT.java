package com.atf.tests.ui.shop;

import com.atf.core.RunConfiguration;
import com.atf.junit.BaseUiTest;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.flow.ShopJourney;
import com.atf.shop.flow.ShopScenario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public final class ShopPurchaseUiIT extends BaseUiTest {
    @Test
    @DisplayName("Configured guest can complete a demo purchase")
    public void configuredGuestCanCompletePurchase() {
        var settings = ShopSettings.load(RunConfiguration.findRoot());
        new ShopJourney(ui(), baseUrl(), settings).purchase(ShopScenario.GUEST_API);
    }
}
