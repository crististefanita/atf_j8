package com.atf.shop.flow;

import com.atf.shop.config.ShopSettings;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import java.net.URI;

/** Browser-independent composition of the five imported purchase propositions. */
public final class ShopJourney {
    private final UiActions ui;
    private final URI baseUrl;
    private final ShopSettings settings;
    private ShopEvidence evidence;
    private ShopScenario prepared;

    public ShopJourney(UiActions ui, URI baseUrl, ShopSettings settings) {
        this.ui = ui;
        this.baseUrl = baseUrl;
        this.settings = settings;
    }

    public void prepare(ShopScenario scenario) {
        if (prepared != null) {
            throw new IllegalStateException("A Shop journey cannot be prepared twice");
        }
        evidence = new ShopEvidence(ui, scenario.unified());
        // Passive browser observations also settle application-owned address lookup for UI-only flows.
        ui.captureTraffic(settings.api());
        if (scenario.authenticated()) {
            new AccountStage(ui, settings, evidence, baseUrl).prepare(scenario);
        }
        prepared = scenario;
    }

    public void purchase(ShopScenario scenario) {
        if (prepared == null) {
            prepare(scenario);
        }
        if (prepared != scenario) {
            throw new IllegalStateException("Prepared scenario does not match the purchase policy");
        }
        try {
            var product = new CatalogStage(ui, evidence, settings, scenario.api()).prepare(baseUrl);
            new CheckoutStage(ui, settings, evidence, scenario, product).complete();
            evidence.finish();
        } catch (RuntimeException | AssertionError failure) {
            evidence.interrupted(failure);
            throw failure;
        }
    }
}
