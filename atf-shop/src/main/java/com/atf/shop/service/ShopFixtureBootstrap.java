package com.atf.shop.service;

import com.atf.api.ApiClient;
import com.atf.api.JsonEvidence;
import com.atf.core.RunConfiguration;
import com.atf.shop.config.ShopCredentials;
import com.atf.shop.config.ShopSettings;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/** Explicit preparation of the existing-account fixture, independent of test ordering. */
public final class ShopFixtureBootstrap {
    private ShopFixtureBootstrap() { }

    public static void main(String[] args) throws Exception {
        Path root = args.length == 0 ? RunConfiguration.findRoot() : Path.of(args[0]).toAbsolutePath().normalize();
        ShopSettings settings = ShopSettings.load(root);
        if (Files.exists(settings.accountFile())) {
            ShopCredentials.load(settings.accountFile());
            System.out.println("Existing local Shop fixture retained; no account was created"); return;
        }
        ShopCredentials account = ShopCredentials.synthetic();
        var body = JsonEvidence.object().put("first_name", account.firstName()).put("last_name", account.lastName())
                .put("email", account.email()).put("password", account.password()).put("dob", "1990-01-15").put("phone", "2025550108");
        body.set("address", JsonEvidence.object().put("street", settings.billing().street()).put("city", settings.billing().city())
                .put("state", settings.billing().state()).put("country", "US").put("postal_code", settings.billing().postalCode()));
        var response = new ApiClient(settings.api(), Duration.ofSeconds(30)).post("/users/register", body);
        if (response.status() < 200 || response.status() >= 300) throw new IllegalStateException("Fixture registration failed with HTTP " + response.status() + "; no retry was attempted");
        account.saveNew(settings.accountFile());
        System.out.println("Synthetic Shop fixture created once in the ignored local configuration file; credential values withheld");
    }
}
