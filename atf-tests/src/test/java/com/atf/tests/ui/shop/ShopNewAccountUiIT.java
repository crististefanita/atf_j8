package com.atf.tests.ui.shop;

import com.atf.core.RunConfiguration;
import com.atf.junit.BaseUiTest;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.flow.ShopJourney;
import com.atf.shop.flow.ShopScenario;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

public final class ShopNewAccountUiIT extends BaseUiTest {
    private ShopJourney journey;

    @Override protected void prepareScenario() {
        journey = new ShopJourney(ui(), baseUrl(), ShopSettings.load(RunConfiguration.findRoot()));
        journey.prepare(ShopScenario.NEW_ACCOUNT);
    }

    @Test
    @DisplayName("A newly registered and signed-in customer completes a purchase")
    public void newAccountCanCompletePurchase() {
        journey.purchase(ShopScenario.NEW_ACCOUNT);
    }
}
