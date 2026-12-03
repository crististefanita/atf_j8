package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import com.atf.shop.config.ShopCredentials;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.pages.ShopControl;
import com.atf.shop.service.ShopBrowserApi;
import com.atf.shop.validation.ShopApiRules;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import java.net.URI;
import java.util.List;

/** Each account journey owns explicit registration or local-fixture reuse before sign-in. */
final class AccountStage {
    private final UiActions ui;
    private final ShopSettings settings;
    private final ShopEvidence evidence;
    private final URI base;
    private boolean includeCaptureDiagnostics;

    AccountStage(UiActions ui, ShopSettings settings, ShopEvidence evidence, URI base) {
        this.ui = ui;
        this.settings = settings;
        this.evidence = evidence;
        this.base = base;
    }

    void prepare(ShopScenario scenario) {
        includeCaptureDiagnostics = scenario.api();
        ShopCredentials account = scenario == ShopScenario.NEW_ACCOUNT ? ShopCredentials.synthetic() : ShopCredentials.load(settings.accountFile());
        if (scenario == ShopScenario.NEW_ACCOUNT) {
            register(account);
        }
        ui.open(base.resolve("/auth/login"));
        evidence.ready(ShopControl.LOGIN_EMAIL);
        evidence.ready(ShopControl.LOGIN_PASSWORD);
        evidence.checkpoint("Customer sign-in controls are ready", evidence.rendered(ShopControl.LOGIN_EMAIL, ShopControl.LOGIN_PASSWORD, ShopControl.LOGIN_SUBMIT), List.of());
        ui.fill("Enter account email securely", ShopControl.LOGIN_EMAIL.selector(), account.email());
        ui.fill("Enter account password securely", ShopControl.LOGIN_PASSWORD.selector(), account.password());
        long fence = ui.trafficMarker();
        ui.click("Submit credentials once", ShopControl.LOGIN_SUBMIT.selector());
        var login = new ShopBrowserApi(ui, includeCaptureDiagnostics).singleMutation(fence, row -> ShopBrowserApi.route(row, "POST", "/users/login"), "account login");
        if (login.status() != 200) {
            evidence.checkpoint("Customer sign-in is rejected", List.of(
                    Comparison.text("Account heading", "My account", ui.observe(ShopControl.ACCOUNT.selector()).text())), List.of(ShopApiRules.login(login)));
        }
        transition(() -> ui.await("Account page is displayed", ShopControl.ACCOUNT.selector(), () -> ui.observe(ShopControl.ACCOUNT.selector()),
                        state -> state.visible() && state.text().equals("My account")),
                "Customer session did not become ready", () -> List.of(Comparison.text("Account heading", "My account", ui.observe(ShopControl.ACCOUNT.selector()).text())),
                ShopApiRules.login(login));
        evidence.checkpoint("Customer session is confirmed", List.of(Comparison.text("Account heading", "My account", ui.observe(ShopControl.ACCOUNT.selector()).text())),
                List.of(ShopApiRules.login(login)));
    }

    private void register(ShopCredentials account) {
        ui.open(base.resolve("/auth/register"));
        evidence.ready(ShopControl.REGISTER_FIRST);
        fill(ShopControl.REGISTER_FIRST, account.firstName());
        fill(ShopControl.REGISTER_LAST, account.lastName());
        fill(ShopControl.REGISTER_DOB, "1990-01-15");
        ui.select("Select registration country", ShopControl.REGISTER_COUNTRY.selector(), settings.billing().country());
        fill(ShopControl.REGISTER_POSTAL, settings.billing().postalCode());
        fill(ShopControl.REGISTER_HOUSE, settings.billing().houseNumber());
        ui.await("Registration address lookup populates fields", "registration address", () -> List.of(ShopControl.REGISTER_STREET, ShopControl.REGISTER_CITY, ShopControl.REGISTER_STATE)
                .stream().allMatch(control -> !ui.observe(control.selector()).value().isBlank()), Boolean.TRUE::equals);
        fill(ShopControl.REGISTER_STREET, settings.billing().street());
        fill(ShopControl.REGISTER_CITY, settings.billing().city());
        fill(ShopControl.REGISTER_STATE, settings.billing().state());
        fill(ShopControl.REGISTER_PHONE, "2025550108");
        fill(ShopControl.REGISTER_EMAIL, account.email());
        fill(ShopControl.REGISTER_PASSWORD, account.password());
        long fence = ui.trafficMarker();
        ui.click("Submit registration once", ShopControl.REGISTER_SUBMIT.selector());
        var registration = new ShopBrowserApi(ui, includeCaptureDiagnostics).singleMutation(fence, row -> ShopBrowserApi.route(row, "POST", "/users/register"), "new account registration");
        transition(() -> ui.expectPathPrefix("Registration returns to sign in", "/auth/login"), "Registration did not reach sign in", () -> {
            var state = ui.observe(ShopControl.LOGIN_SUBMIT.selector());
            return List.of(new Comparison("Sign-in form", "visible and enabled", "visible=" + state.visible() + "; enabled=" + state.enabled(), state.visible() && state.enabled()));
        }, ShopApiRules.registration(registration));
        evidence.checkpoint("A new synthetic account is registered", evidence.rendered(ShopControl.LOGIN_EMAIL, ShopControl.LOGIN_PASSWORD, ShopControl.LOGIN_SUBMIT),
                List.of(ShopApiRules.registration(registration)));
    }

    private void transition(Runnable expectedUi, String title, java.util.function.Supplier<List<Comparison>> observations, NetworkValidation original) {
        try { expectedUi.run(); }
        catch (RuntimeException | Error failure) {
            try { evidence.checkpoint(title, observations.get(), List.of(original)); }
            catch (RuntimeException | Error diagnostic) {
                if (diagnostic != failure) {
                    failure.addSuppressed(diagnostic);
                }
            }
            throw failure;
        }
    }

    private void fill(ShopControl control, String value) { ui.fill("Enter " + control.label() + " securely", control.selector(), value); }
}
