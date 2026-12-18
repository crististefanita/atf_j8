package com.atf.shop.contracts;

import com.atf.api.JsonEvidence;
import com.atf.core.Comparison;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Pure business comparisons over the browser's actual sanitized exchanges. */
public final class ShopApiRules {
    private ShopApiRules() { }

    public static NetworkValidation product(NetworkExchange detail, String expectedName, String expectedId) {
        var json = JsonEvidence.read(detail.responseJson());
        var rows = response(detail, 200);
        rows.add(Comparison.text("API product id", expectedId, json.path("id").asText()));
        rows.add(Comparison.text("API product name", expectedName, json.path("name").asText()));
        return new NetworkValidation(detail, rows);
    }

    public static NetworkValidation search(NetworkExchange search, String name, String id) {
        var rows = response(search, 200);
        var request = search.requestJson().isBlank() ? JsonEvidence.object() : JsonEvidence.read(search.requestJson());
        String query = request.path("q").asText(query(search, "q"));
        rows.add(Comparison.text("API search query", name, query));
        var products = JsonEvidence.read(search.responseJson()).path("data");
        boolean found = false;
        for (var product : products) {
            if (product.path("id").asText().equals(id) && product.path("name").asText().equals(name)) {
                found = true;
            }
        }
        rows.add(new Comparison("API selected product belongs to search", name + " / " + id, found ? name + " / " + id : "missing from search result", found));
        return new NetworkValidation(search, rows);
    }

    public static NetworkValidation registration(NetworkExchange exchange) {
        var rows = response(exchange, 0);
        rows.add(new Comparison("Registration request route", "POST /users/register", exchange.method() + " " + exchange.url().getPath(),
                exchange.method().equals("POST") && exchange.url().getPath().equals("/users/register")));
        return new NetworkValidation(exchange, rows);
    }

    public static NetworkValidation login(NetworkExchange exchange) {
        var rows = response(exchange, 200);
        var body = JsonEvidence.read(exchange.responseJson());
        boolean token = List.of("access_token", "accessToken", "token").stream().anyMatch(key -> body.path(key).asText().equals("[redacted]"));
        rows.add(new Comparison("API login token", "present token, value redacted", token ? "present token, value redacted" : "token unavailable", token));
        return new NetworkValidation(exchange, rows);
    }

    public static NetworkValidation cartAddition(NetworkExchange exchange, String productId, int quantity) {
        var rows = response(exchange, 200);
        var body = JsonEvidence.read(exchange.requestJson());
        rows.add(Comparison.text("API cart request product", productId, body.path("product_id").asText()));
        rows.add(new Comparison("API cart request quantity", Integer.toString(quantity), body.path("quantity").asText(),
                quantityMatches(body.path("quantity"), quantity)));
        return new NetworkValidation(exchange, rows);
    }

    public static NetworkValidation cartState(NetworkExchange exchange, String productId, int quantity) {
        var rows = response(exchange, 200);
        var items = JsonEvidence.read(exchange.responseJson()).path("cart_items");
        boolean found = false;
        for (var item : items) {
            if (item.path("product_id").asText().equals(productId) && quantityMatches(item.path("quantity"), quantity)) {
                found = true;
            }
        }
        rows.add(new Comparison("API cart contains configured line", productId + " quantity=" + quantity,
                found ? productId + " quantity=" + quantity : "matching line absent", found));
        return new NetworkValidation(exchange, rows);
    }

    private static boolean quantityMatches(JsonNode observed, int expected) {
        return observed.isIntegralNumber() && observed.canConvertToInt() && observed.intValue() == expected;
    }

    public static NetworkValidation payment(NetworkExchange exchange, String configured) {
        var rows = response(exchange, 200);
        String expected = configured.toLowerCase(java.util.Locale.ROOT).replace(' ', '-');
        rows.add(Comparison.text("API payment method", expected, JsonEvidence.read(exchange.requestJson()).path("payment_method").asText()));
        rows.add(Comparison.text("API payment confirmation", "Payment was successful", JsonEvidence.read(exchange.responseJson()).path("message").asText()));
        return new NetworkValidation(exchange, rows);
    }

    public static NetworkValidation order(NetworkExchange exchange, String confirmation, OrderExpectation expected, String cartId) {
        var rows = response(exchange, 0);
        var body = JsonEvidence.read(exchange.responseJson());
        var orderId = body.path("id");
        rows.add(Comparison.nonBlank("API order id", orderId.isTextual() ? orderId.textValue() : ""));
        rows.add(Comparison.nonBlank("API invoice number", body.path("invoice_number").asText()));
        rows.add(Comparison.text("UI/API invoice correlation", body.path("invoice_number").asText(), OrderExpectation.invoice(confirmation)));
        var total = body.path("total");
        rows.add(new Comparison("API order total", expected.total().toPlainString(), total.asText(), total.isNumber() && total.decimalValue().compareTo(expected.total()) == 0));
        rows.add(Comparison.text("API order uses active cart", cartId, JsonEvidence.read(exchange.requestJson()).path("cart_id").asText()));
        return new NetworkValidation(exchange, rows);
    }

    private static ArrayList<Comparison> response(NetworkExchange exchange, int expectedStatus) {
        var rows = new ArrayList<Comparison>();
        rows.add(new Comparison("API HTTP status", expectedStatus == 0 ? "HTTP 2xx" : Integer.toString(expectedStatus), Integer.toString(exchange.status()),
                expectedStatus == 0 ? exchange.status() >= 200 && exchange.status() < 300 : exchange.status() == expectedStatus));
        rows.add(new Comparison("API response content type", "application/json", exchange.contentType(), exchange.contentType().toLowerCase(java.util.Locale.ROOT).contains("application/json")));
        return rows;
    }

    private static String query(NetworkExchange exchange, String key) {
        if (exchange.url().getRawQuery() == null) {
            return "";
        }
        for (String part : exchange.url().getRawQuery().split("&")) {
            String[] pair = part.split("=", 2);
            if (pair.length == 2 && pair[0].equals(key)) {
                return java.net.URLDecoder.decode(pair[1], java.nio.charset.StandardCharsets.UTF_8);
            }
        }
        return "";
    }
}
