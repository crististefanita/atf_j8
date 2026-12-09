package com.atf.shop.contracts;

import com.atf.api.JsonEvidence;
import com.atf.core.NetworkExchange;
import com.atf.core.RunConfiguration;
import java.net.URI;
import java.nio.file.Files;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class ShopApiRulesTest {
    @Test public void successfulHttpStatusCannotQualifyAnUnavailableRegistrationBody() {
        var validation = ShopApiRules.registration(exchange("POST", "/users/register", 201, "{}",
                "{\"capture\":\"unavailable\",\"reason\":\"original-response-not-readable\"}"));
        Assertions.assertFalse(validation.passed());
        Assertions.assertTrue(validation.comparisons().stream().anyMatch(row -> row.name().equals("API response capture") && !row.passed()));
    }

    @Test public void aRejectedOrTokenlessLoginCannotProveAnAuthenticatedSession() {
        var accepted = exchange("POST", "/users/login", 200, "{}", "{\"access_token\":\"[redacted]\"}");
        Assertions.assertTrue(ShopApiRules.login(accepted).passed());
        Assertions.assertFalse(ShopApiRules.login(exchange("POST", "/users/login", 401, "{}", accepted.responseJson())).passed());
        Assertions.assertFalse(ShopApiRules.login(exchange("POST", "/users/login", 200, "{}", "{}" )).passed());
        Assertions.assertFalse(ShopApiRules.login(exchange("POST", "/users/login", 200, "{}", "{\"access_token\":\"[absent]\"}" )).passed());
    }

    @Test public void anOrderMustMatchItsUiInvoiceActiveCartAndIndependentTotal() {
        var expected = OrderExpectation.fromUi("12.35", 2);
        String request = "{\"cart_id\":\"cart-a\"}";
        String response = "{\"id\":\"order-a\",\"invoice_number\":\"INV-123\",\"total\":24.70}";
        Assertions.assertTrue(ShopApiRules.order(exchange("POST", "/invoices", 201, request, response), "Thanks for your order! INV-123", expected, "cart-a").passed());
        for (String wrong : new String[]{response.replace("24.70", "12.35"), response.replace("INV-123", "INV-other"), response.replace("\"order-a\"", "\"\"")}) {
            Assertions.assertFalse(ShopApiRules.order(exchange("POST", "/invoices", 201, request, wrong), "Thanks for your order! INV-123", expected, "cart-a").passed());
        }
        Assertions.assertFalse(ShopApiRules.order(exchange("POST", "/invoices", 201, request.replace("cart-a", "cart-b"), response), "INV-123", expected, "cart-a").passed());
        Assertions.assertTrue(ShopApiRules.order(exchange("POST", "/invoices", 200, request, response), "INV-123", expected, "cart-a").passed(), "Reference order contract admits successful 2xx responses");
    }

    @Test public void cartRequestAndReadStateMustAgreeOnProductAndQuantity() {
        var added = exchange("POST", "/carts/cart-a", 200, "{\"product_id\":\"p1\",\"quantity\":2}", "{}");
        Assertions.assertTrue(ShopApiRules.cartAddition(added, "p1", 2).passed());
        Assertions.assertFalse(ShopApiRules.cartAddition(added, "p2", 2).passed());
        Assertions.assertFalse(ShopApiRules.cartAddition(added, "p1", 1).passed());
        var state = exchange("GET", "/carts/cart-a", 200, "", "{\"cart_items\":[{\"product_id\":\"p1\",\"quantity\":2}]}");
        Assertions.assertTrue(ShopApiRules.cartState(state, "p1", 2).passed());
        Assertions.assertFalse(ShopApiRules.cartState(state, "p1", 3).passed());
    }

    @Test public void productAndPaymentEvidenceCannotBorrowAnUnrelatedObservation() {
        var detail = exchange("GET", "/products/p1", 200, "", "{\"id\":\"p1\",\"name\":\"Pliers\"}");
        Assertions.assertTrue(ShopApiRules.product(detail, "Pliers", "p1").passed());
        Assertions.assertFalse(ShopApiRules.product(detail, "Pliers", "p2").passed());
        var payment = exchange("POST", "/payment/check", 200, "{\"payment_method\":\"cash-on-delivery\"}", "{\"message\":\"Payment was successful\"}");
        Assertions.assertTrue(ShopApiRules.payment(payment, "Cash on Delivery").passed());
        Assertions.assertFalse(ShopApiRules.payment(payment, "Other method").passed());
    }

    @Test public void sharedShopFixturesKeepTheReferenceVerdicts() throws Exception {
        var path = RunConfiguration.findRoot().resolve("atf-governance/contracts/shop/shop-acceptance.json");
        var fixture = JsonEvidence.read(Files.readString(path));
        Assertions.assertEquals(1, fixture.path("schemaVersion").asInt());
        for (var cart : fixture.path("cart")) {
            String line = "{\"product_id\":" + cart.path("product") + ",\"quantity\":" + cart.path("quantity").asText() + "}";
            var request = exchange("POST", "/carts/cart-a", 200, line, "{}");
            var state = exchange("GET", "/carts/cart-a", 200, "", "{\"cart_items\":[" + line + "]}");
            boolean accepted = cart.path("accepted").asBoolean();
            Assertions.assertEquals(accepted, ShopApiRules.cartAddition(request, "product-a", 1).passed(), line);
            Assertions.assertEquals(accepted, ShopApiRules.cartState(state, "product-a", 1).passed(), line);
        }
        for (var order : fixture.path("orders")) {
            String request = "{\"cart_id\":" + order.path("cart") + "}";
            String response = "{\"id\":" + order.path("orderId") + ",\"invoice_number\":" + order.path("invoice") + ",\"total\":10}";
            var observed = exchange("POST", "/invoices", 201, request, response);
            var result = ShopApiRules.order(observed, "Thanks for your order! INV-123", OrderExpectation.fromUi("10.00", 1), "cart-a");
            Assertions.assertEquals(order.path("accepted").asBoolean(), result.passed(), response);
        }
    }

    private static NetworkExchange exchange(String method, String path, int status, String request, String response) {
        return new NetworkExchange(1, method, URI.create("https://api.example.test" + path), status, request, response, "application/json", 1);
    }
}
