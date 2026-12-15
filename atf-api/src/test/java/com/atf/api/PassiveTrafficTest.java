package com.atf.api;

import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class PassiveTrafficTest {
    @Test public void delayedBodyHasNoCompletedExchangeUntilTheOriginalReadSettles() {
        var fixture = new Fixture(); fixture.unreadable.put("late", 1);
        fixture.request("late", "https://api.example.test/users/login", 10);
        fixture.response("late", 200); fixture.capture.flush();
        Assertions.assertTrue(fixture.reads.isEmpty(), "Headers are not a completed response body");
        fixture.finish("late", 11); fixture.capture.flush();
        Assertions.assertTrue(fixture.journal.since(0).isEmpty());
        fixture.capture.flush();
        var observed = fixture.journal.since(0).getFirst();
        Assertions.assertEquals("{\"id\":\"late\"}", observed.responseJson());
        Assertions.assertEquals(1_000_000_000L, observed.elapsedNanos());
        fixture.finish("late", 12); fixture.capture.flush();
        Assertions.assertEquals(List.of("late", "late"), fixture.reads, "A duplicate terminal event must not read or publish again");
    }

    @Test public void lateHeadersDoNotEraseAnAlreadyFinishedRequest() {
        var fixture = new Fixture(); fixture.request("late", "https://api.example.test/products/one", 10);
        fixture.finish("late", 11); fixture.capture.flush();
        Assertions.assertTrue(fixture.journal.since(0).isEmpty());
        fixture.response("late", 200); fixture.capture.flush();
        Assertions.assertEquals("late", JsonEvidence.read(fixture.journal.since(0).getFirst().responseJson()).path("id").asText());
        Assertions.assertEquals(1, fixture.reads.size());
    }

    @Test public void permanentUnavailabilityRemainsExplicitAndCannotPassStatusOnlyChecks() {
        var fixture = new Fixture(); fixture.unreadable.put("missing", 9);
        fixture.request("missing", "https://api.example.test/users/register", 10);
        fixture.response("missing", 201); fixture.finish("missing", 11);
        fixture.capture.flush(); fixture.capture.flush(); fixture.capture.flush();
        var exchange = fixture.journal.since(0).getFirst();
        var validation = new NetworkValidation(exchange, List.of(Comparison.text("HTTP status", "201", "201")));
        Assertions.assertFalse(validation.passed());
        Assertions.assertTrue(validation.comparisons().stream().anyMatch(row -> row.name().equals("API response capture") && !row.passed()));
        Assertions.assertTrue(exchange.responseJson().contains("original-response-not-readable"));
        Assertions.assertEquals(2, fixture.reads.size());
    }

    @Test public void loadingFailureIsPrivateScopedDiagnosticWithoutPoisoningOtherRowsOrLaterFences() {
        var fixture = new Fixture(); fixture.request("cancelled", "https://api.example.test/background?token=private", 10);
        fixture.capture.accept("Network.loadingFailed", JsonEvidence.read("{\"requestId\":\"cancelled\",\"errorText\":\"private message\"}"));
        fixture.request("good", "https://api.example.test/invoices", 11);
        fixture.response("good", 201); fixture.finish("good", 12); fixture.capture.flush();
        Assertions.assertEquals(1, fixture.journal.since(0).size());
        var diagnostics = fixture.journal.diagnosticsSince(0);
        Assertions.assertEquals(List.of(new TrafficJournal.Diagnostic(1, "POST", "network-loading-failed")), diagnostics);
        Assertions.assertFalse(diagnostics.toString().contains("private"));
        Assertions.assertTrue(fixture.journal.diagnosticsSince(fixture.journal.marker()).isEmpty());
        Assertions.assertEquals(List.of("good"), fixture.reads);
    }

    @Test public void outOfOriginIdReuseCannotBorrowTheOldRequestOrReadTheForeignBody() {
        var fixture = new Fixture(); fixture.request("redirect", "https://api.example.test/users/login", 10);
        long fence = fixture.journal.marker();
        fixture.request("redirect", "https://attacker.invalid/users/login", 11);
        fixture.response("redirect", 200); fixture.finish("redirect", 12); fixture.capture.flush();
        Assertions.assertTrue(fixture.journal.since(0).isEmpty());
        Assertions.assertTrue(fixture.reads.isEmpty());
        Assertions.assertEquals("request-id-reused-before-completion", fixture.journal.diagnosticsSince(0).getFirst().reason());
        Assertions.assertTrue(fixture.journal.diagnosticsSince(fence).isEmpty());
    }

    @Test public void missingMetadataAndMissingRequestBodyStayDiagnosticRatherThanQualifying() {
        var fixture = new Fixture(); fixture.request("no-status", "https://api.example.test/products/one", 10);
        fixture.finish("no-status", 11); fixture.capture.flush(); fixture.capture.flush();
        Assertions.assertTrue(fixture.journal.since(0).isEmpty());
        Assertions.assertEquals("response-metadata-unavailable", fixture.journal.diagnosticsSince(0).getFirst().reason());
        fixture.capture.accept("Network.requestWillBeSent", JsonEvidence.read("{\"requestId\":\"no-post\",\"timestamp\":12,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.test/users/register\",\"hasPostData\":true}}"));
        fixture.response("no-post", 201); fixture.finish("no-post", 13); fixture.capture.flush();
        var observed = fixture.journal.since(0).getFirst();
        Assertions.assertFalse(observed.requestCaptured());
        var validation = new NetworkValidation(observed, List.of(Comparison.text("HTTP status", "201", "201")));
        Assertions.assertFalse(validation.passed());
        Assertions.assertTrue(validation.comparisons().stream().anyMatch(row -> row.name().equals("API request capture") && !row.passed()));
    }

    @Test public void aProtocolCallbackCannotMakeTheSameFlushReadAReplacedRequestId() {
        var fixture = new Fixture();
        fixture.request("first", "https://api.example.test/invoices", 10);
        fixture.response("first", 201);
        fixture.finish("first", 11);
        fixture.request("replaced", "https://api.example.test/invoices", 12);
        fixture.response("replaced", 201);
        fixture.finish("replaced", 13);
        fixture.beforeBodyRead = id -> {
            if (id.equals("first")) fixture.request("replaced", "https://foreign.example.invalid/invoices", 14);
        };

        fixture.capture.flush();

        Assertions.assertEquals(List.of("first"), fixture.reads);
        Assertions.assertEquals(1, fixture.journal.since(0).size());
        Assertions.assertEquals("request-id-reused-before-completion",
                fixture.journal.diagnosticsSince(0).getFirst().reason());
    }

    private static final class Fixture {
        private final TrafficJournal journal = new TrafficJournal(URI.create("https://api.example.test"), 8);
        private final ArrayList<String> reads = new ArrayList<>();
        private final HashMap<String,Integer> unreadable = new HashMap<>();
        private java.util.function.Consumer<String> beforeBodyRead = id -> { };
        private final PassiveTraffic capture = new PassiveTraffic(journal, id -> {
            reads.add(id);
            beforeBodyRead.accept(id);
            int failures = unreadable.getOrDefault(id, 0);
            if (failures > 0) { unreadable.put(id, failures - 1); throw new IllegalStateException("Original body is not readable yet"); }
            return new PassiveTraffic.Body("{\"id\":\"" + id + "\"}", false);
        });

        private void request(String id, String url, int time) {
            var params = JsonEvidence.object(); params.put("requestId", id); params.put("timestamp", time);
            var request = JsonEvidence.object(); request.put("method", "POST"); request.put("url", url); request.put("postData", "{}");
            params.set("request", request); capture.accept("Network.requestWillBeSent", params);
        }

        private void response(String id, int status) {
            capture.accept("Network.responseReceived", JsonEvidence.read("{\"requestId\":\"" + id + "\",\"response\":{\"status\":" + status + ",\"mimeType\":\"application/json\"}}"));
        }

        private void finish(String id, int time) {
            capture.accept("Network.loadingFinished", JsonEvidence.read("{\"requestId\":\"" + id + "\",\"timestamp\":" + time + "}"));
        }
    }
}
