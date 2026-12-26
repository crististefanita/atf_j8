package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import com.atf.shop.config.ShopSettings;
import com.atf.shop.pages.ShopControl;
import com.atf.shop.contracts.OrderExpectation;
import com.atf.shop.contracts.ShopApiRules;
import com.atf.shop.validation.ShopEvidence;
import com.atf.ui.UiActions;
import com.atf.ui.api.BrowserApi;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

/** Cart totals, checkout identity, billing, payment and invoice remain distinct business boundaries. */
final class CheckoutStage {
    private static final String ORDER_MESSAGE = "Thanks for your order!";
    private static final String ORDER_EXPECTED = ORDER_MESSAGE + " and one complete invoice number";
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
        order(cartId);
    }

    private void cart() {
        var added = new BrowserApi(ui, scenario.api()).singleMutation(product.additionFence(), row -> row.method().equals("POST") && row.url().getPath().matches("/carts/[^/]+"), "add configured cart item");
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
            var state = new BrowserApi(ui, scenario.api()).await(product.additionFence(), row -> BrowserApi.route(row, "GET", "/carts/" + cartId), "cart state");
            network = List.of(ShopApiRules.cartAddition(added, product.id(), settings.quantity()), ShopApiRules.cartState(state, product.id(), settings.quantity()));
        }
        evidence.checkpoint("Cart contains the configured product and quantity", rows, network);
        ui.click("Proceed from cart", ShopControl.CART_PROCEED.selector());
    }

    private void identity() {
        if (scenario.authenticated()) {
            // The address form is already mounted. Let it hydrate before step entry can start a second load.
            String postalCode = ShopControl.POSTAL_CODE.selector();
            ui.await("Saved billing address is populated", postalCode, () -> ui.observe(postalCode),
                    field -> !field.value().isBlank());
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
        new BrowserApi(ui, scenario.api()).await(fence, row -> row.url().getPath().equals("/postcode-lookup") && row.status() == 200, "billing address settlement");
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
        var payment = scenario.api() ? new BrowserApi(ui, scenario.api()).singleMutation(paymentFence, row -> BrowserApi.route(row, "POST", "/payment/check"), "payment check") : null;
        evidence.checkpoint("Demo payment is accepted", rows, payment == null ? List.of() : List.of(ShopApiRules.payment(payment, settings.paymentMethod())));
    }

    void order(String cartId) {
        long fence = ui.trafficMarker();
        ui.click("Confirm the demo order once", ShopControl.CONFIRM.selector());
        var confirmation = awaitOrder(fence, cartId);
        var rows = evidence.rendered(ShopControl.CONFIRMATION);
        rows.add(new Comparison("Order confirmation", ORDER_EXPECTED, confirmation.text(), isOrderConfirmed(confirmation)));
        List<NetworkValidation> network = List.of();
        if (scenario.api()) {
            var order = new BrowserApi(ui, true).singleMutation(fence, CheckoutStage::isOrderExchange, "order creation");
            network = List.of(ShopApiRules.order(order, confirmation.text(), product.expected(), cartId));
        }
        evidence.checkpoint("Order confirmation and invoice", rows, network);
    }

    private ElementState awaitOrder(long fence, String cartId) {
        if (!scenario.api()) {
            return ui.await("Order and invoice are displayed", ShopControl.CONFIRMATION.selector(),
                    "Visible order confirmation with a complete invoice number", () -> ui.observe(ShopControl.CONFIRMATION.selector()),
                    CheckoutStage::isOrderConfirmed);
        }
        var observed = new AtomicReference<>(new OrderObservation(ElementState.absent(), List.of()));
        try {
            return ui.await("Order and invoice are displayed", ShopControl.CONFIRMATION.selector(), ORDER_EXPECTED, () ->
                    new OrderObservation(ui.observe(ShopControl.CONFIRMATION.selector()), orderExchanges(fence)), current -> {
                observed.set(current);
                requireAcceptedOrder(current.exchanges());
                return isOrderConfirmed(current.confirmation());
            }).confirmation();
        } catch (AssertionError primary) {
            retainIncompleteOrder(fence, cartId, observed.get(), primary);
            throw primary;
        }
    }

    private void retainIncompleteOrder(long fence, String cartId, OrderObservation observation, AssertionError primary) {
        try {
            var exchanges = observation.exchanges().isEmpty() ? orderExchanges(fence) : observation.exchanges();
            var state = observation.confirmation();
            String actual = state.visible() ? String.valueOf(state.text()) : "confirmation region unavailable";
            var comparisons = List.of(new Comparison("Order confirmation", ORDER_EXPECTED, actual, false),
                    new Comparison("Observed order mutations", "1", Integer.toString(exchanges.size()), exchanges.size() == 1));
            var network = exchanges.stream().limit(2).map(row -> ShopApiRules.order(row, state.text(), product.expected(), cartId)).toList();
            evidence.checkpoint("Order attempt did not settle", comparisons, network);
        } catch (RuntimeException | AssertionError secondary) {
            if (secondary != primary) primary.addSuppressed(secondary);
        }
    }

    private List<NetworkExchange> orderExchanges(long fence) {
        return ui.trafficSince(fence).stream().filter(CheckoutStage::isOrderExchange).toList();
    }

    private static boolean isOrderExchange(NetworkExchange row) {
        return BrowserApi.route(row, "POST", "/invoices") || BrowserApi.route(row, "POST", "/invoices/guest");
    }

    private static boolean isOrderConfirmed(ElementState state) {
        return state.visible() && state.text().contains(ORDER_MESSAGE) && !OrderExpectation.invoice(state.text()).isBlank();
    }

    private static void requireAcceptedOrder(List<NetworkExchange> exchanges) {
        if (exchanges.size() > 1) throw new AssertionError("Expected one order mutation, observed " + exchanges.size() + ".");
        if (exchanges.size() == 1) {
            int status = exchanges.getFirst().status();
            if (status < 200 || status >= 300) throw new AssertionError("Original order request returned HTTP " + status + ".");
        }
    }

    private record OrderObservation(ElementState confirmation, List<NetworkExchange> exchanges) { }

    private Comparison money(String title, ShopControl control, java.math.BigDecimal expected) {
        String actual = ui.observe(control.selector()).text();
        return new Comparison(title, "$" + expected.toPlainString(), actual, OrderExpectation.money(actual, expected));
    }

    private void fill(ShopControl control, String value) { ui.fill("Enter " + control.label(), control.selector(), value); }
}
