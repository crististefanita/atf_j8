package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.pages.ShopControl;
import com.atf.shop.service.ShopBrowserApi;
import com.atf.shop.validation.OrderExpectation;
import com.atf.shop.validation.ShopApiRules;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import java.util.List;

/** Cart totals, checkout identity, billing, payment and invoice remain distinct business boundaries. */
final class CheckoutStage {
    private final UiActions ui;
    private final ShopSettings settings;
    private final ShopEvidence evidence;
    private final ShopScenario scenario;
    private final CatalogStage.PreparedProduct product;
    private String cartId;

    CheckoutStage(UiActions ui, ShopSettings settings, ShopEvidence evidence, ShopScenario scenario, CatalogStage.PreparedProduct product) {
        this.ui = ui;
        this.settings = settings;
        this.evidence = evidence;
        this.scenario = scenario;
        this.product = product;
    }

    void complete() {
        cart();
        identity();
        billing();
        payment();
    }

    private void cart() {
        var added = new ShopBrowserApi(ui, scenario.api()).singleMutation(product.additionFence(), row -> row.method().equals("POST") && row.url().getPath().matches("/carts/[^/]+"), "add configured cart item");
        cartId = added.url().getPath().substring("/carts/".length());
        ui.click("Open application cart", ShopControl.CART_LINK.selector());
        var line = evidence.ready(ShopControl.CART_PRODUCT);
        var rows = evidence.rendered(ShopControl.CART_PRODUCT, ShopControl.CART_QUANTITY, ShopControl.CART_PROCEED);
        rows.addAll(evidence.interactive(ShopControl.CART_QUANTITY, ShopControl.CART_PROCEED));
        rows.add(new Comparison("Cart product", settings.product(), line.text(), line.text().contains(settings.product())));
        rows.add(Comparison.text("Cart quantity", Integer.toString(settings.quantity()), ui.observe(ShopControl.CART_QUANTITY.selector()).value()));
        rows.add(money("Cart unit price", ShopControl.CART_PRICE, product.expected().unitPrice()));
        rows.add(money("Cart line total", ShopControl.LINE_TOTAL, product.expected().total()));
        rows.add(money("Cart total", ShopControl.CART_TOTAL, product.expected().total()));
        List<NetworkValidation> network = List.of();
        if (scenario.api()) {
            var state = new ShopBrowserApi(ui, scenario.api()).await(product.additionFence(), row -> ShopBrowserApi.route(row, "GET", "/carts/" + cartId), "cart state");
            network = List.of(ShopApiRules.cartAddition(added, product.id(), settings.quantity()), ShopApiRules.cartState(state, product.id(), settings.quantity()));
        }
        evidence.checkpoint("Cart contains the configured product and quantity", rows, network);
        ui.click("Proceed from cart", ShopControl.CART_PROCEED.selector());
    }

    private void identity() {
        if (scenario.authenticated()) {
            var rows = evidence.rendered(ShopControl.AUTHENTICATED_PROCEED);
            rows.addAll(evidence.interactive(ShopControl.AUTHENTICATED_PROCEED));
            evidence.checkpoint("Authenticated checkout is ready", rows, List.of());
            ui.click("Proceed as the authenticated customer", ShopControl.AUTHENTICATED_PROCEED.selector());
            return;
        }
        evidence.ready(ShopControl.GUEST_TAB);
        ui.click("Choose guest checkout", ShopControl.GUEST_TAB.selector());
        fill(ShopControl.GUEST_EMAIL, settings.guest().email());
        fill(ShopControl.GUEST_FIRST, settings.guest().firstName());
        fill(ShopControl.GUEST_LAST, settings.guest().lastName());
        var rows = evidence.rendered(ShopControl.GUEST_TAB, ShopControl.GUEST_EMAIL, ShopControl.GUEST_FIRST, ShopControl.GUEST_LAST, ShopControl.GUEST_SUBMIT);
        rows.addAll(evidence.interactive(ShopControl.GUEST_EMAIL, ShopControl.GUEST_FIRST, ShopControl.GUEST_LAST, ShopControl.GUEST_SUBMIT));
        rows.add(Comparison.text("Guest email", settings.guest().email(), ui.observe(ShopControl.GUEST_EMAIL.selector()).value()));
        rows.add(Comparison.text("Guest first name", settings.guest().firstName(), ui.observe(ShopControl.GUEST_FIRST.selector()).value()));
        rows.add(Comparison.text("Guest last name", settings.guest().lastName(), ui.observe(ShopControl.GUEST_LAST.selector()).value()));
        evidence.checkpoint("Guest identity is complete", rows, List.of());
        ui.click("Submit guest identity once", ShopControl.GUEST_SUBMIT.selector());
        evidence.ready(ShopControl.GUEST_PROCEED);
        ui.click("Proceed as the configured guest", ShopControl.GUEST_PROCEED.selector());
    }

    private void billing() {
        evidence.ready(ShopControl.COUNTRY);
        long fence = ui.trafficMarker();
        ui.select("Select billing country", ShopControl.COUNTRY.selector(), settings.billing().country());
        fill(ShopControl.POSTAL_CODE, settings.billing().postalCode());
        fill(ShopControl.HOUSE_NUMBER, settings.billing().houseNumber());
        new ShopBrowserApi(ui, scenario.api()).await(fence, row -> row.url().getPath().equals("/postcode-lookup") && row.status() == 200, "billing address settlement");
        ui.await("Billing address lookup populates fields", "billing address", () -> List.of(ShopControl.STREET, ShopControl.CITY, ShopControl.STATE)
                .stream().allMatch(control -> !ui.observe(control.selector()).value().isBlank()), Boolean.TRUE::equals);
        fill(ShopControl.STREET, settings.billing().street());
        fill(ShopControl.CITY, settings.billing().city());
        fill(ShopControl.STATE, settings.billing().state());
        var controls = new ShopControl[]{ShopControl.COUNTRY, ShopControl.POSTAL_CODE, ShopControl.HOUSE_NUMBER, ShopControl.STREET, ShopControl.CITY, ShopControl.STATE, ShopControl.BILLING_PROCEED};
        var rows = evidence.rendered(controls);
        rows.addAll(evidence.interactive(controls));
        rows.add(Comparison.text("Billing country", settings.billing().country(), ui.observe(ShopControl.COUNTRY.selector()).selectedText()));
        rows.add(Comparison.text("Billing postal code", settings.billing().postalCode(), ui.observe(ShopControl.POSTAL_CODE.selector()).value()));
        rows.add(Comparison.text("Billing house number", settings.billing().houseNumber(), ui.observe(ShopControl.HOUSE_NUMBER.selector()).value()));
        rows.add(Comparison.text("Billing street", settings.billing().street(), ui.observe(ShopControl.STREET.selector()).value()));
        rows.add(Comparison.text("Billing city", settings.billing().city(), ui.observe(ShopControl.CITY.selector()).value()));
        rows.add(Comparison.text("Billing state", settings.billing().state(), ui.observe(ShopControl.STATE.selector()).value()));
        evidence.checkpoint("Billing address is complete", rows, List.of());
        ui.click("Proceed to demo payment", ShopControl.BILLING_PROCEED.selector());
    }

    private void payment() {
        evidence.ready(ShopControl.PAYMENT_METHOD);
        ui.select("Choose configured demo payment", ShopControl.PAYMENT_METHOD.selector(), settings.paymentMethod());
        var rows = evidence.rendered(ShopControl.PAYMENT_METHOD, ShopControl.PAYMENT_CHECK);
        rows.addAll(evidence.interactive(ShopControl.PAYMENT_METHOD, ShopControl.PAYMENT_CHECK));
        rows.add(Comparison.text("Payment method", settings.paymentMethod(), ui.observe(ShopControl.PAYMENT_METHOD.selector()).selectedText()));
        evidence.checkpoint("Configured payment method is selected", rows, List.of());
        long paymentFence = ui.trafficMarker();
        ui.click("Check configured demo payment once", ShopControl.PAYMENT_CHECK.selector());
        String confirmation = ui.await("Payment acceptance is displayed", ShopControl.PAYMENT_SUCCESS.selector(),
                "Visible text contains Payment was successful", () -> ui.observe(ShopControl.PAYMENT_SUCCESS.selector()),
                state -> state.visible() && state.text().contains("Payment was successful")).text();
        rows = evidence.rendered(ShopControl.PAYMENT_SUCCESS);
        rows.add(new Comparison("Payment check", "Payment was successful", confirmation, confirmation.contains("Payment was successful")));
        var payment = scenario.api() ? new ShopBrowserApi(ui, scenario.api()).singleMutation(paymentFence, row -> ShopBrowserApi.route(row, "POST", "/payment/check"), "payment check") : null;
        evidence.checkpoint("Demo payment is accepted", rows, payment == null ? List.of() : List.of(ShopApiRules.payment(payment, settings.paymentMethod())));
        long orderFence = ui.trafficMarker();
        ui.click("Confirm the demo order once", ShopControl.CONFIRM.selector());
        String orderText = ui.await("Order and invoice are displayed", ShopControl.CONFIRMATION.selector(),
                "Visible order confirmation with a complete invoice number", () -> ui.observe(ShopControl.CONFIRMATION.selector()),
                state -> state.visible() && state.text().contains("Thanks for your order!") && !OrderExpectation.invoice(state.text()).isBlank()).text();
        rows = evidence.rendered(ShopControl.CONFIRMATION);
        rows.add(new Comparison("Order confirmation", "Thanks for your order! and one complete invoice number", orderText,
                orderText.contains("Thanks for your order!") && !OrderExpectation.invoice(orderText).isBlank()));
        var order = scenario.api() ? new ShopBrowserApi(ui, scenario.api()).singleMutation(orderFence, row -> row.method().equals("POST")
                && List.of("/invoices", "/invoices/guest").contains(row.url().getPath()), "order creation") : null;
        evidence.checkpoint("Order confirmation and invoice", rows, order == null ? List.of() : List.of(ShopApiRules.order(order, orderText, product.expected(), cartId)));
    }

    private Comparison money(String title, ShopControl control, java.math.BigDecimal expected) {
        String actual = ui.observe(control.selector()).text();
        return new Comparison(title, "$" + expected.toPlainString(), actual, OrderExpectation.money(actual, expected));
    }

    private void fill(ShopControl control, String value) { ui.fill("Enter " + control.label(), control.selector(), value); }
}
