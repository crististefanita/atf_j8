package com.atf.tests.ui.shop;

import com.atf.core.RunConfiguration;
import com.atf.junit.BaseUiTest;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.flow.ShopJourney;
import com.atf.shop.flow.ShopScenario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public final class ShopUiOnlyPurchaseUiIT extends BaseUiTest {
    @Test
    @DisplayName("Configured guest completes a purchase using UI evidence only")
    public void configuredGuestCanCompletePurchaseWithUiEvidenceOnly() {
        var settings = ShopSettings.load(RunConfiguration.findRoot());
        new ShopJourney(ui(), baseUrl(), settings).purchase(ShopScenario.GUEST_UI);
    }
}
