package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.audit.UiAuditEvent;
import com.atf.shop.config.ShopCredentials;
import com.atf.shop.validation.ShopEvidence;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class AccountStageTest {
    @TempDir Path root;

    @Test public void unsettledUiRetainsTheOriginalLoginExchangeWithoutReplacingTheNativeCause() throws IOException {
        var accepted = ShopStageFixture.exchange("/users/login", 200,
                "{\"email\":\"[redacted]\",\"password\":\"[redacted]\"}", "{\"access_token\":\"[redacted]\"}");
        var fixture = new ShopStageFixture(accepted, "Login");
        var stage = account(fixture, Duration.ofSeconds(1));
        var primary = Assertions.assertThrows(AssertionError.class, () -> stage.prepare(ShopScenario.EXISTING_ACCOUNT));
        var failure = fixture.event("Account page is displayed");
        var context = fixture.event("Customer session did not become ready");
        var login = context.exchanges().getFirst();
        Assertions.assertAll(
                () -> Assertions.assertTrue(primary.getMessage().contains("Account page is displayed"), "Keep the account readiness failure"),
                () -> Assertions.assertEquals(UiAuditEvent.Kind.FAILURE, failure.kind(), "Publish a failed readiness observation"),
                () -> Assertions.assertSame(primary, failure.failure(), "Keep the original readiness cause"),
                () -> Assertions.assertEquals(1, fixture.clicks(), "Submit credentials once"),
                () -> Assertions.assertEquals(1, context.exchanges().size(), "Keep one original login exchange"),
                () -> Assertions.assertSame(accepted, login.exchange(), "Retain the accepted login in the failure checkpoint"),
                () -> Assertions.assertTrue(login.passed(), "Preserve the accepted API verdict"),
                () -> Assertions.assertEquals(List.of(new Comparison("Account heading", "My account", "Login", false)),
                        context.comparisons(), "Explain the unresolved account heading"),
                () -> Assertions.assertArrayEquals(new Throwable[]{context.failure()}, primary.getSuppressed(),
                        "Keep the diagnostic failure secondary"));
    }

    @Test public void settledAccountHeadingStaysBoundToTheOriginalLoginExchange() throws IOException {
        var accepted = ShopStageFixture.exchange("/users/login", 200, "{}", "{\"access_token\":\"[redacted]\"}");
        var fixture = new ShopStageFixture(accepted, "", "Sign in", "My account", "");
        account(fixture, Duration.ofSeconds(2)).prepare(ShopScenario.EXISTING_ACCOUNT);
        var proof = fixture.event("Customer session is confirmed");
        Assertions.assertAll(
                () -> Assertions.assertEquals(1, proof.comparisons().size(), "Publish one settled heading comparison"),
                () -> Assertions.assertEquals(new Comparison("Account heading", "My account", "My account", true),
                        proof.comparisons().getFirst(), "Publish the bounded settled snapshot"),
                () -> Assertions.assertEquals(1, proof.exchanges().size(), "Publish one linked login exchange"),
                () -> Assertions.assertSame(accepted, proof.exchanges().getFirst().exchange(), "Link the original login exchange"),
                () -> Assertions.assertTrue(proof.exchanges().getFirst().passed(), "Retain the accepted status and token proof"),
                () -> Assertions.assertEquals(3, fixture.accountReads(), "Publish without rereading the heading"),
                () -> Assertions.assertEquals(1, fixture.clicks(), "Submit credentials once"));
    }

    @Test public void rejectedLoginReportsItsHttpStatusAndDoesNotReplayCredentials() throws IOException {
        var rejected = ShopStageFixture.exchange("/users/login", 401, "{}", "{}");
        var fixture = new ShopStageFixture(rejected, "");
        var stage = account(fixture, Duration.ofSeconds(1));
        var primary = Assertions.assertThrows(AssertionError.class, () -> stage.prepare(ShopScenario.EXISTING_ACCOUNT));
        var proof = fixture.event("Customer sign-in is rejected");
        var login = proof.exchanges().getFirst();
        var status = login.comparisons().stream().filter(row -> row.name().equals("API HTTP status")).toList();
        Assertions.assertAll(
                () -> Assertions.assertTrue(primary.getMessage().contains("Original login request returned HTTP 401"), "Keep HTTP 401 as the primary reason"),
                () -> Assertions.assertEquals(1, proof.exchanges().size(), "Publish one rejected login exchange"),
                () -> Assertions.assertSame(rejected, login.exchange(), "Bind the failed comparison to the original login"),
                () -> Assertions.assertEquals(List.of(new Comparison("API HTTP status", "200", "401", false)), status,
                        "Compare the expected and observed login statuses"),
                () -> Assertions.assertEquals(List.of(new Comparison("Account heading", "My account", "", false)),
                        proof.comparisons(), "Record the heading seen when login was rejected"),
                () -> Assertions.assertEquals(1, fixture.accountReads(), "Record one rejected-state snapshot without waiting for a session"),
                () -> Assertions.assertEquals(1, fixture.clicks(), "Submit credentials once"),
                () -> Assertions.assertArrayEquals(new Throwable[]{proof.failure()}, primary.getSuppressed(),
                        "Keep the audit rejection secondary"));
    }

    private AccountStage account(ShopStageFixture fixture, Duration budget) throws IOException {
        Path account = root.resolve("account.local.properties");
        ShopCredentials.synthetic().saveNew(account);
        var ui = fixture.actions(budget);
        return new AccountStage(ui, ShopStageFixture.settings(account), new ShopEvidence(ui, false), ShopStageFixture.UI_ORIGIN);
    }
}
