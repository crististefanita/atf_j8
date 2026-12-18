package com.atf.shop.config;

import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Application fixtures stay project-relative and separate from reusable browser configuration. */
public record ShopSettings(URI api, String product, int quantity, String paymentMethod,
                            Guest guest, Billing billing, Path accountFile) {
    public ShopSettings {
        java.util.Objects.requireNonNull(api);
        java.util.Objects.requireNonNull(product);
        java.util.Objects.requireNonNull(paymentMethod);
        java.util.Objects.requireNonNull(guest);
        java.util.Objects.requireNonNull(billing);
        java.util.Objects.requireNonNull(accountFile);
        if (api.getHost() == null || !"https".equals(api.getScheme()) || api.getUserInfo() != null
                || api.getQuery() != null || api.getFragment() != null || !(api.getPath().isEmpty() || api.getPath().equals("/"))
                || quantity < 1 || quantity > 99 || product.isBlank() || !paymentMethod.equals("Cash on Delivery")) {
            throw new IllegalArgumentException("Shop fixtures require an HTTPS API, a product, quantity 1..99 and the configured demo payment method");
        }
    }

    public static ShopSettings load(Path projectRoot) {
        try {
            Path root = projectRoot.toAbsolutePath().normalize();
            var values = new Properties();
            try (var reader = Files.newBufferedReader(root.resolve("config/practice-shop.properties"))) { values.load(reader); }
            var allowed = java.util.Set.of("api.url", "product.name", "quantity", "payment.method", "guest.email", "guest.firstName", "guest.lastName",
                    "billing.country", "billing.postalCode", "billing.houseNumber", "billing.street", "billing.city", "billing.state", "account.file");
            if (values.stringPropertyNames().stream().anyMatch(key -> !key.startsWith("shop.") || !allowed.contains(key.substring(5)))) {
                throw new IllegalArgumentException("Unknown Shop setting; repair the project-owned configuration instead of ignoring a typo");
            }
            Path account = root.resolve(required(values, "account.file")).normalize();
            if (!account.startsWith(root) || Path.of(required(values, "account.file")).isAbsolute()) {
                throw new IllegalArgumentException("Shop account fixture must stay project-relative");
            }
            String product = System.getenv().getOrDefault("ATF_SHOP_PRODUCT_NAME", required(values, "product.name")).strip();
            String api = System.getenv().getOrDefault("ATF_SHOP_API_URL", required(values, "api.url")).strip();
            return new ShopSettings(URI.create(api), product,
                    Integer.parseInt(required(values, "quantity")), required(values, "payment.method"),
                    new Guest(required(values, "guest.email"), required(values, "guest.firstName"), required(values, "guest.lastName")),
                    new Billing(required(values, "billing.country"), required(values, "billing.postalCode"), required(values, "billing.houseNumber"),
                            required(values, "billing.street"), required(values, "billing.city"), required(values, "billing.state")), account);
        } catch (java.io.IOException invalid) { throw new IllegalStateException("Cannot read the project-owned Shop configuration", invalid); }
    }

    private static String required(Properties values, String name) {
        String value = values.getProperty("shop." + name, "").strip();
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Missing Shop setting: shop." + name);
        }
        return value;
    }

    public record Guest(String email, String firstName, String lastName) { }
    public record Billing(String country, String postalCode, String houseNumber, String street, String city, String state) { }
}
