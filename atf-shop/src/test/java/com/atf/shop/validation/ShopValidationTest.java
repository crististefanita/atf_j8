package com.atf.shop.validation;

import com.atf.core.NetworkExchange;
import java.math.BigDecimal;
import java.net.URI;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ShopValidationTest {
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

    @Test public void totalsAreFixedBeforeTheCreatedOrderIsObserved() {
        var expected = OrderExpectation.fromUi("12.35", 2);
        Assertions.assertEquals(new BigDecimal("24.70"), expected.total());
        Assertions.assertTrue(OrderExpectation.money("$24.70", expected.total()));
        for (String invalid : new String[]{"$24.71", "24.70", "$2,470", "$24.70 extra"}) {
            Assertions.assertFalse(OrderExpectation.money(invalid, expected.total()));
        }
        Assertions.assertThrows(IllegalArgumentException.class, () -> OrderExpectation.fromUi("1,234.50", 2));
        Assertions.assertThrows(IllegalArgumentException.class, () -> OrderExpectation.fromUi("0.00", 2));
    }

    @Test public void invoiceTokensRejectPrefixesAmbiguityAndDamagedIdentifiers() {
        Assertions.assertEquals("INV-202600001", OrderExpectation.invoice("Thanks for your order! INV-202600001."));
        for (String invalid : new String[]{"INV-", "prefixINV-123", "X-INV-123", "INV-1/extra", "INV-1 INV-2", "Thanks for your order!"}) {
            Assertions.assertEquals("", OrderExpectation.invoice(invalid), invalid);
        }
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

    private static NetworkExchange exchange(String method, String path, int status, String request, String response) {
        return new NetworkExchange(1, method, URI.create("https://api.example.test" + path), status, request, response, "application/json", 1);
    }
}
