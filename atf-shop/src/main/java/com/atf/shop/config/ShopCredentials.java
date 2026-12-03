package com.atf.shop.config;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.UUID;

/** Synthetic credentials are local execution input, never a public artifact or action value. */
public record ShopCredentials(String email, String password, String firstName, String lastName) {
    public ShopCredentials {
        if (email == null || !email.contains("@") || password == null || password.length() < 8
                || firstName == null || firstName.isBlank() || lastName == null || lastName.isBlank()) {
            throw new IllegalArgumentException("Shop credentials are incomplete; values are redacted");
        }
    }

    public static ShopCredentials synthetic() {
        String id = UUID.randomUUID().toString().replace("-", "");
        return new ShopCredentials("atf-shop-" + id + "@example.test", "Atf!" + id, "ATF", "Customer");
    }

    public static ShopCredentials load(Path path) {
        var properties = new Properties();
        try (var reader = Files.newBufferedReader(path)) { properties.load(reader); }
        catch (java.io.IOException missing) {
            throw new IllegalStateException("Existing-account fixture is missing. Run the explicit Shop fixture bootstrap before qualification.");
        }
        return new ShopCredentials(properties.getProperty("email"), properties.getProperty("password"),
                properties.getProperty("firstName"), properties.getProperty("lastName"));
    }

    public void saveNew(Path path) throws java.io.IOException {
        Files.createDirectories(path.toAbsolutePath().getParent());
        String text = "email=" + email + "\npassword=" + password + "\nfirstName=" + firstName + "\nlastName=" + lastName + "\n";
        Files.writeString(path, text, java.nio.file.StandardOpenOption.CREATE_NEW);
    }

    @Override public String toString() { return "Synthetic Shop credentials [redacted]"; }
}
