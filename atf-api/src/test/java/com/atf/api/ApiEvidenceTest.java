package com.atf.api;

import java.net.URI;
import java.time.Duration;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ApiEvidenceTest {
    @Test public void completeObservationKeepsItsPublishedFieldsAndAuthoredComparisons() {
        var journal = new TrafficJournal(URI.create("https://api.example.test"), 4);
        journal.complete(journal.request("POST", "https://api.example.test/users/register", "{}"), 201, "{}", "application/json", 1);
        var observed = journal.since(0).getFirst();
        var fields = new java.util.HashSet<String>(); JsonEvidence.read(JsonEvidence.write(observed)).fieldNames().forEachRemaining(fields::add);
        Assertions.assertEquals(java.util.Set.of("sequence", "method", "url", "status", "requestJson", "responseJson", "contentType", "elapsedNanos"), fields);
        var rows = java.util.List.of(com.atf.core.Comparison.text("HTTP status", "201", "201"));
        var validation = new com.atf.core.NetworkValidation(observed, rows);
        Assertions.assertEquals(rows, validation.comparisons()); Assertions.assertTrue(validation.passed());
    }

    @Test public void diagnosticOverflowDoesNotDiscardCompleteTrafficAndIsExplicitlyBounded() {
        var journal = new TrafficJournal(URI.create("https://api.example.test"), 1);
        journal.complete(journal.request("GET", "https://api.example.test/products/one", null), 200, "{}");
        var discarded = journal.request("GET", "https://api.example.test/background/one", null);
        journal.failed(discarded, "network-loading-failed");
        journal.failed(journal.request("GET", "https://api.example.test/background/two", null), "network-loading-failed");
        var exchanges = journal.since(0);
        var diagnostics = journal.diagnosticsSince(0);
        Assertions.assertEquals(1, exchanges.size());
        Assertions.assertEquals(2, diagnostics.size());
        Assertions.assertEquals("diagnostic-history-truncated", diagnostics.getFirst().reason());
        Assertions.assertThrows(IllegalStateException.class, () -> journal.complete(discarded, 200, "{}"));
        Assertions.assertThrows(IllegalStateException.class, () -> journal.failed(discarded, "response-metadata-unavailable"));
        Assertions.assertEquals(exchanges, journal.since(0));
        Assertions.assertEquals(diagnostics, journal.diagnosticsSince(0));
        Assertions.assertTrue(journal.diagnosticsSince(journal.marker()).isEmpty());
        Assertions.assertThrows(IllegalStateException.class, () -> journal.since(journal.marker() + 1));
    }

    @Test public void onlyTheIssuingJournalCanSettleARequestAndInvalidAttemptsLeaveItOpen() {
        var origin = URI.create("https://api.example.test");
        var journal = new TrafficJournal(origin, 1);
        var other = new TrafficJournal(origin, 1);
        var own = journal.request("GET", origin + "/products/one", null);
        var foreign = other.request("GET", origin + "/products/two", null);
        Assertions.assertEquals(own.sequence(), foreign.sequence());

        Assertions.assertThrows(IllegalArgumentException.class, () -> journal.complete(foreign, 200, "{}"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> journal.failed(foreign, "network-loading-failed"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> journal.complete(own, 0, "{}"));
        Assertions.assertThrows(IllegalArgumentException.class, () -> journal.failed(own, null));
        Assertions.assertThrows(IllegalArgumentException.class, () -> other.failed(foreign, "Unstable diagnostic"));
        Assertions.assertTrue(journal.since(0).isEmpty());
        Assertions.assertTrue(journal.diagnosticsSince(0).isEmpty());
        Assertions.assertTrue(other.diagnosticsSince(0).isEmpty());

        journal.complete(own, 200, "{}");
        other.failed(foreign, "network-loading-failed");
        Assertions.assertEquals(own.url(), journal.since(0).getFirst().url());
        Assertions.assertEquals(foreign.sequence(), other.diagnosticsSince(0).getFirst().sequence());
    }

    @Test public void duplicateTrailingAndOversizedJsonCannotBecomeTrustedEvidence() {
        for (String invalid : new String[]{"{\"status\":200,\"status\":500}", "{} {}", "[".repeat(70) + "]".repeat(70), "x".repeat(262_145)})
            Assertions.assertThrows(IllegalArgumentException.class, () -> JsonEvidence.read(invalid));
        Assertions.assertEquals(200, JsonEvidence.read("{\"status\":200}").path("status").asInt());
        Assertions.assertTrue(JsonEvidence.read(JsonEvidence.sanitized("not JSON")).has("capture"));
        Assertions.assertEquals("", JsonEvidence.sanitized(null), "Absent HTTP body must not become fabricated JSON");
    }

    @Test public void privateFieldsAreRemovedRecursivelyWithoutChangingBusinessIdentity() {
        String raw = "{\"password\":\"private-value\",\"guest_email\":\"person@example.test\",\"billing_street\":\"private street\","
                + "\"data\":[{\"access_token\":\"token-value\",\"name\":\"Pliers\",\"product_id\":\"product-a\"}]}";
        String safe = JsonEvidence.sanitized(raw);
        for (String privateValue : new String[]{"private-value", "person@example.test", "private street", "token-value"}) Assertions.assertFalse(safe.contains(privateValue));
        Assertions.assertEquals("Pliers", JsonEvidence.read(safe).path("data").get(0).path("name").asText());
        Assertions.assertEquals("product-a", JsonEvidence.read(safe).path("data").get(0).path("product_id").asText());
    }

    @Test public void aLateResponseCannotCrossARequestStartFenceOrAnOriginBoundary() {
        var journal = new TrafficJournal(URI.create("https://api.example.test"), 4);
        var old = journal.request("POST", "https://api.example.test/invoices", "{\"cart_id\":\"old\"}");
        long fence = journal.marker();
        var current = journal.request("POST", "https://api.example.test/invoices", "{\"cart_id\":\"current\"}");
        journal.complete(current, 201, "{\"id\":\"current\"}"); journal.complete(old, 201, "{\"id\":\"old\"}");
        Assertions.assertEquals(1, journal.since(fence).size());
        Assertions.assertTrue(journal.since(fence).getFirst().requestJson().contains("current"));
        for (String outside : new String[]{"https://api.example.test.attacker.invalid/invoices", "http://api.example.test/invoices",
                "https://api.example.test:8443/invoices", "https://person@api.example.test/invoices"})
            Assertions.assertNull(journal.request("POST", outside, "{}"));
        Assertions.assertEquals(fence + 1, journal.marker());
    }

    @Test public void boundedWindowsRejectLostEvidenceAndKeepPublicQueryIdentity() {
        var journal = new TrafficJournal(URI.create("https://api.example.test"), 1);
        var first = journal.request("GET", "https://api.example.test/products/search?q=Pliers&token=private-value", null);
        journal.complete(first, 200, "{}");
        var captured = journal.since(0).getFirst();
        Assertions.assertTrue(captured.url().toString().contains("q=Pliers"));
        Assertions.assertFalse(captured.url().toString().contains("private-value"));
        journal.complete(journal.request("GET", "https://api.example.test/products/next", null), 200, "{}");
        Assertions.assertThrows(IllegalStateException.class, () -> journal.since(0));
        var exchanges = journal.since(first.sequence());
        Assertions.assertEquals(1, exchanges.size());
        Assertions.assertThrows(IllegalStateException.class, () -> journal.complete(first, 200, "{}"));
        Assertions.assertThrows(IllegalStateException.class, () -> journal.failed(first, "network-loading-failed"));
        Assertions.assertEquals(exchanges, journal.since(first.sequence()));
        Assertions.assertTrue(journal.diagnosticsSince(0).isEmpty());
        Assertions.assertThrows(IllegalArgumentException.class, () -> new TrafficJournal(URI.create("https://api.example.test"), 0));
    }

    @Test public void serviceAdmissionRejectsUnsafeTargetsBeforeSendingAnything() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> new ApiClient(URI.create("http://api.example.test"), Duration.ofSeconds(1)));
        var client = new ApiClient(URI.create("https://api.example.invalid"), Duration.ofSeconds(1));
        for (String path : new String[]{"https://other.invalid/users", "//other.invalid/users", "/users#fragment", "\\users"})
            Assertions.assertThrows(IllegalArgumentException.class, () -> client.post(path, JsonEvidence.object()));
    }
}
