package com.atf.selenium;

import com.atf.api.JsonEvidence;
import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class SeleniumTrafficTest {
    @Test public void delayedOriginalBodyIsReadWithoutReplayingTheMutation() {
        var fixture = new Fixture(); fixture.unreadable = 1;
        fixture.request("login", "POST", "https://api.example.test/users/login", 10);
        fixture.response("login", 200); fixture.finish("login", 11);
        Assertions.assertTrue(fixture.traffic.since(0).isEmpty());
        var observed = fixture.traffic.since(0).getFirst();
        Assertions.assertEquals("{\"access_token\":\"[redacted]\"}", observed.responseJson());
        Assertions.assertFalse(observed.requestJson().contains("private"));
        Assertions.assertEquals(1_000_000_000L, observed.elapsedNanos());
        Assertions.assertEquals(List.of("Network.enable", "Network.getResponseBody", "Network.getResponseBody"), fixture.commands,
                "Only original body reads are allowed; never issue/replay a login, fetch or navigation");
    }

    @Test public void unreadableResponseRetainsItsDiagnosticButCannotPassStatusOnlyValidation() {
        var fixture = new Fixture(); fixture.unreadable = 9;
        fixture.request("missing", "POST", "https://api.example.test/users/register", 10);
        fixture.response("missing", 201); fixture.finish("missing", 11);
        Assertions.assertTrue(fixture.traffic.since(0).isEmpty());
        var observed = fixture.traffic.since(0).getFirst();
        Assertions.assertTrue(observed.responseJson().contains("original-response-not-readable"));
        Assertions.assertFalse(new NetworkValidation(observed, List.of(Comparison.text("HTTP status", "201", "201"))).passed());
        fixture.traffic.since(0);
        Assertions.assertEquals(3, fixture.commands.size(), "Body settlement is bounded to two passive reads");
    }

    @Test public void originFilteringFencesAndLateCompletionKeepRequestStartOrder() {
        var fixture = new Fixture();
        fixture.request("old", "POST", "https://api.example.test/invoices", 10);
        long fence = fixture.traffic.marker();
        fixture.request("foreign", "POST", "https://api.example.test.attacker.invalid/invoices", 11);
        fixture.request("wrong-port", "POST", "https://api.example.test:8443/invoices", 11);
        fixture.request("preflight", "OPTIONS", "https://api.example.test/invoices", 11);
        fixture.request("current", "POST", "https://api.example.test:443/invoices", 11);
        fixture.response("current", 201); fixture.finish("current", 12);
        Assertions.assertEquals(List.of(2L), fixture.traffic.since(fence).stream().map(row -> row.sequence()).toList());
        fixture.response("old", 201); fixture.finish("old", 13);
        Assertions.assertEquals(List.of(1L, 2L), fixture.traffic.since(0).stream().map(row -> row.sequence()).toList());
        Assertions.assertEquals(1, fixture.traffic.since(fence).size());
    }

    @Test public void cancelledBackgroundRequestDoesNotPoisonAnotherCompletedExchange() {
        var fixture = new Fixture();
        fixture.request("cancelled", "GET", "https://api.example.test/background?token=private", 10);
        fixture.event("Network.loadingFailed", "{\"requestId\":\"cancelled\",\"errorText\":\"private diagnostic\"}");
        fixture.request("current", "POST", "https://api.example.test/invoices", 11);
        fixture.response("current", 201); fixture.finish("current", 12);
        Assertions.assertEquals(1, fixture.traffic.since(0).size());
        var diagnostics = fixture.traffic.diagnosticsSince(0);
        Assertions.assertEquals(1, diagnostics.size());
        Assertions.assertEquals("network-loading-failed", diagnostics.getFirst().reason());
        Assertions.assertFalse(diagnostics.toString().contains("private"));
        Assertions.assertTrue(fixture.traffic.diagnosticsSince(fixture.traffic.marker()).isEmpty());
    }

    @Test public void failedLogAdmissionDisablesCaptureAndPreservesTheOriginalFailure() {
        var commands = new ArrayList<String>();
        var failure = new IllegalStateException("Performance log unavailable");
        var cleanupFailure = new IllegalStateException("Cannot disable instrumentation");

        var thrown = Assertions.assertThrows(IllegalStateException.class, () ->
                new SeleniumTraffic(URI.create("https://api.example.test"), (command, arguments) -> {
                    commands.add(command);
                    if (command.equals("Network.disable")) throw cleanupFailure;
                    return Map.of();
                }, () -> { throw failure; }));

        Assertions.assertSame(failure, thrown);
        Assertions.assertArrayEquals(new Throwable[]{cleanupFailure}, thrown.getSuppressed());
        Assertions.assertEquals(List.of("Network.enable", "Network.disable"), commands);
    }

    private static final class Fixture {
        private final ArrayList<String> events = new ArrayList<>();
        private final ArrayList<String> commands = new ArrayList<>();
        private final SeleniumTraffic traffic;
        private int unreadable;

        private Fixture() {
            traffic = new SeleniumTraffic(URI.create("https://api.example.test"), (command, args) -> {
                commands.add(command);
                if (command.equals("Network.enable")) {
                    Assertions.assertEquals(true, args.get("enableDurableMessages"));
                    Assertions.assertEquals(262_144, args.get("maxResourceBufferSize"));
                    return Map.of();
                }
                Assertions.assertEquals("Network.getResponseBody", command);
                if (unreadable-- > 0) throw new IllegalStateException("Original body is not ready");
                return Map.of("body", Base64.getEncoder().encodeToString("{\"access_token\":\"private-token\"}".getBytes(StandardCharsets.UTF_8)), "base64Encoded", true);
            }, () -> { var batch = List.copyOf(events); events.clear(); return batch; });
        }

        private void event(String method, String params) {
            var message = JsonEvidence.object(); message.put("method", method); message.set("params", JsonEvidence.read(params));
            var wrapper = JsonEvidence.object(); wrapper.set("message", message); events.add(wrapper.toString());
        }

        private void request(String id, String method, String url, int time) {
            var params = JsonEvidence.object(); params.put("requestId", id); params.put("timestamp", time);
            var request = JsonEvidence.object(); request.put("method", method); request.put("url", url);
            request.put("postData", "{\"password\":\"private-password\"}"); params.set("request", request);
            event("Network.requestWillBeSent", params.toString());
        }

        private void response(String id, int status) {
            event("Network.responseReceived", "{\"requestId\":\"" + id + "\",\"response\":{\"status\":" + status + ",\"mimeType\":\"application/json\"}}");
        }

        private void finish(String id, int time) { event("Network.loadingFinished", "{\"requestId\":\"" + id + "\",\"timestamp\":" + time + "}"); }
    }
}
