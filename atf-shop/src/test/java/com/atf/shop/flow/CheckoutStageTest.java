package com.atf.shop.flow;

import com.atf.core.Comparison;
import com.atf.core.audit.UiAuditEvent;
import com.atf.shop.contracts.OrderExpectation;
import com.atf.shop.validation.ShopEvidence;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class CheckoutStageTest {
    @TempDir Path root;

    @Test public void rejectedOrderKeepsTheOriginalExchangeWithoutReplayingConfirmation() {
        var rejected = ShopStageFixture.exchange("/invoices/guest", 409,
                "{\"cart_id\":\"cart-a\"}", "{\"message\":\"The demo could not create the invoice\"}");
        var fixture = new ShopStageFixture(rejected, "");
        var ui = fixture.actions(Duration.ofSeconds(1));
        var order = OrderExpectation.fromUi("12.35", 2);
        var stage = new CheckoutStage(ui, ShopStageFixture.settings(root.resolve("fixture.properties")), new ShopEvidence(ui, false),
                ShopScenario.GUEST_API, new CatalogStage.PreparedProduct("product-a", order, 0));
        var primary = Assertions.assertThrows(AssertionError.class, () -> stage.order("cart-a"));
        var failure = fixture.event("Order and invoice are displayed");
        var proof = fixture.event("Order attempt did not settle");
        var orderValidation = proof.exchanges().getFirst();
        var status = orderValidation.comparisons().stream().filter(row -> row.name().equals("API HTTP status")).toList();
        Assertions.assertAll(
                () -> Assertions.assertTrue(primary.getMessage().contains("Original order request returned HTTP 409"), "Keep HTTP 409 as the primary reason"),
                () -> Assertions.assertEquals(UiAuditEvent.Kind.FAILURE, failure.kind(), "Publish a failed confirmation observation"),
                () -> Assertions.assertSame(primary, failure.failure(), "Keep the original rejection as the readiness cause"),
                () -> Assertions.assertEquals(1, fixture.clicks(), "Confirm the order once"),
                () -> Assertions.assertEquals(1, fixture.confirmationReads(), "Retain one snapshot before stopping on HTTP 409"),
                () -> Assertions.assertEquals(1, proof.exchanges().size(), "Keep one original order exchange"),
                () -> Assertions.assertSame(rejected, orderValidation.exchange(), "Retain the rejected exchange"),
                () -> Assertions.assertEquals(List.of(new Comparison("API HTTP status", "HTTP 2xx", "409", false)), status,
                        "Compare the expected and observed order statuses"),
                () -> Assertions.assertEquals(List.of(
                        new Comparison("Order confirmation", "Thanks for your order! and one complete invoice number", "", false),
                        new Comparison("Observed order mutations", "1", "1", true)), proof.comparisons(),
                        "Publish the missing confirmation and the captured mutation count"),
                () -> Assertions.assertArrayEquals(new Throwable[]{proof.failure()}, primary.getSuppressed(),
                        "Keep the audit rejection secondary"));
    }
}
