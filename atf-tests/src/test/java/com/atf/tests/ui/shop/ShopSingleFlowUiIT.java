package com.atf.tests.ui.shop;

import com.atf.core.RunConfiguration;
import com.atf.junit.BaseUiTest;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.flow.ShopJourney;
import com.atf.shop.flow.ShopScenario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public final class ShopSingleFlowUiIT extends BaseUiTest {
    @Test
    @DisplayName("Configured guest completes one auditable UI purchase flow")
    public void configuredGuestCompletesOneUiOnlyFlow() {
        var settings = ShopSettings.load(RunConfiguration.findRoot());
        new ShopJourney(ui(), baseUrl(), settings).purchase(ShopScenario.GUEST_SINGLE_FLOW);
    }
}
