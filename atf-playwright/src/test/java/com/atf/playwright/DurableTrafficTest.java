package com.atf.playwright;

import com.atf.api.TrafficJournal;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.CDPSession;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.function.Consumer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DurableTrafficTest {
    @Test public void originalLoginBodySurvivesNavigationAndIsRedactedWithoutHttpReplay() {
        var handlers = new HashMap<String,Consumer<JsonObject>>(); var commands = new ArrayList<String>();
        boolean[] durable = {false}; boolean[] readable = {true};
        var session = (CDPSession)Proxy.newProxyInstance(CDPSession.class.getClassLoader(), new Class<?>[]{CDPSession.class}, (proxy, method, args) -> {
            if (method.getName().equals("on")) {
                @SuppressWarnings("unchecked") var handler = (Consumer<JsonObject>)args[1]; handlers.put((String)args[0], handler); return null;
            }
            if (!method.getName().equals("send")) return null;
            String command = (String)args[0]; commands.add(command);
            Assertions.assertEquals(1000d, ((CDPSession.SendOptions)args[2]).timeout);
            if (command.equals("Network.enable")) {
                var options = (JsonObject)args[1]; durable[0] = options.get("enableDurableMessages").getAsBoolean();
                Assertions.assertTrue(options.get("maxTotalBufferSize").getAsInt() > 0); return new JsonObject();
            }
            if (!durable[0]) throw new IllegalStateException("Renderer navigation discarded the response buffer");
            if (!readable[0]) throw new IllegalStateException("Original response buffer is unavailable");
            var response = new JsonObject(); response.addProperty("body", "{\"access_token\":\"private-token\"}");
            response.addProperty("base64Encoded", false); return response;
        });
        var journal = new TrafficJournal(URI.create("https://api.example.invalid"), 8);
        Assertions.assertThrows(IllegalArgumentException.class, () -> new PlaywrightTraffic(session, journal, new CDPSession.SendOptions().setTimeout(0)));
        var traffic = new PlaywrightTraffic(session, journal, new CDPSession.SendOptions().setTimeout(1000));
        handlers.get("Network.requestWillBeSent").accept(json("{\"requestId\":\"login\",\"timestamp\":10,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.invalid/users/login\",\"postData\":\"{\\\"email\\\":\\\"private@example.test\\\",\\\"password\\\":\\\"private-password\\\"}\"}}"));
        handlers.get("Network.responseReceived").accept(json("{\"requestId\":\"login\",\"response\":{\"status\":200,\"mimeType\":\"application/json\"}}"));
        handlers.get("Network.loadingFinished").accept(json("{\"requestId\":\"login\",\"timestamp\":11}"));
        traffic.flush();
        var exchange = journal.since(0).getFirst();
        Assertions.assertEquals("{\"access_token\":\"[redacted]\"}", exchange.responseJson());
        Assertions.assertFalse(exchange.requestJson().contains("private")); Assertions.assertEquals(1_000_000_000L, exchange.elapsedNanos());
        readable[0] = false;
        handlers.get("Network.requestWillBeSent").accept(json("{\"requestId\":\"missing\",\"timestamp\":12,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.invalid/users/login\"}}"));
        handlers.get("Network.responseReceived").accept(json("{\"requestId\":\"missing\",\"response\":{\"status\":200,\"mimeType\":\"application/json\"}}"));
        handlers.get("Network.loadingFinished").accept(json("{\"requestId\":\"missing\",\"timestamp\":13}"));
        traffic.flush();
        Assertions.assertTrue(journal.since(1).isEmpty(), "An unreadable original body must not be published before its bounded settlement read");
        traffic.flush();
        Assertions.assertTrue(journal.since(1).getFirst().responseJson().contains("original-response-not-readable"));
        Assertions.assertFalse(journal.since(1).getFirst().responseCaptured());
        Assertions.assertEquals(List.of("Network.enable", "Network.getResponseBody", "Network.getResponseBody", "Network.getResponseBody"), commands,
                "TRAFFIC-DURABLE: Repair hint: preserve the original passive response across navigation; never reconstruct it with a second login.");
    }

    @Test public void delayedBodyIsSettledOnTheNextPassiveObservationWithoutReplay() {
        var fixture = new Fixture(); fixture.unreadable = 1;
        fixture.emit("Network.requestWillBeSent", "{\"requestId\":\"late\",\"timestamp\":10,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.test/users/login\"}}");
        fixture.emit("Network.responseReceived", "{\"requestId\":\"late\",\"response\":{\"status\":200,\"mimeType\":\"application/json\"}}");
        fixture.emit("Network.loadingFinished", "{\"requestId\":\"late\",\"timestamp\":11}");
        fixture.traffic.flush(); Assertions.assertTrue(fixture.journal.since(0).isEmpty());
        fixture.traffic.flush();
        Assertions.assertEquals("{\"id\":\"original\"}", fixture.journal.since(0).getFirst().responseJson());
        Assertions.assertEquals(List.of("Network.enable", "Network.getResponseBody", "Network.getResponseBody"), fixture.commands);
    }

    @Test public void cancelledAndForeignRequestsDoNotPoisonTheCurrentRequestFence() {
        var fixture = new Fixture();
        fixture.emit("Network.requestWillBeSent", "{\"requestId\":\"old\",\"timestamp\":10,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.test/users/login\"}}");
        long fence = fixture.journal.marker();
        fixture.emit("Network.loadingFailed", "{\"requestId\":\"old\",\"errorText\":\"private diagnostic\"}");
        fixture.emit("Network.requestWillBeSent", "{\"requestId\":\"foreign\",\"timestamp\":11,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.test.attacker.invalid/users/login\"}}");
        fixture.emit("Network.responseReceived", "{\"requestId\":\"foreign\",\"response\":{\"status\":200}}");
        fixture.emit("Network.loadingFinished", "{\"requestId\":\"foreign\",\"timestamp\":12}");
        fixture.emit("Network.requestWillBeSent", "{\"requestId\":\"new\",\"timestamp\":11,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.test:443/invoices\"}}");
        fixture.emit("Network.responseReceived", "{\"requestId\":\"new\",\"response\":{\"status\":201,\"mimeType\":\"application/json\"}}");
        fixture.emit("Network.loadingFinished", "{\"requestId\":\"new\",\"timestamp\":12}"); fixture.traffic.flush();
        Assertions.assertEquals(1, fixture.journal.since(fence).size());
        Assertions.assertEquals(1, fixture.journal.diagnosticsSince(0).size());
        Assertions.assertTrue(fixture.journal.diagnosticsSince(fence).isEmpty());
        Assertions.assertFalse(fixture.journal.diagnosticsSince(0).toString().contains("private"));
        Assertions.assertEquals(List.of("Network.enable", "Network.getResponseBody"), fixture.commands);
    }

    private static final class Fixture {
        private final HashMap<String,Consumer<JsonObject>> handlers = new HashMap<>();
        private final ArrayList<String> commands = new ArrayList<>();
        private final TrafficJournal journal = new TrafficJournal(URI.create("https://api.example.test"), 8);
        private final PlaywrightTraffic traffic;
        private int unreadable;

        private Fixture() {
            var session = (CDPSession)Proxy.newProxyInstance(CDPSession.class.getClassLoader(), new Class<?>[]{CDPSession.class}, (proxy, method, args) -> {
                if (method.getName().equals("on")) {
                    @SuppressWarnings("unchecked") var handler = (Consumer<JsonObject>)args[1]; handlers.put((String)args[0], handler); return null;
                }
                if (!method.getName().equals("send")) return null;
                String command = (String)args[0]; commands.add(command);
                if (command.equals("Network.enable")) return new JsonObject();
                Assertions.assertEquals("Network.getResponseBody", command);
                if (unreadable-- > 0) throw new IllegalStateException("Original body is not ready");
                var response = new JsonObject(); response.addProperty("body", "{\"id\":\"original\"}"); return response;
            });
            traffic = new PlaywrightTraffic(session, journal, new CDPSession.SendOptions().setTimeout(1000));
        }

        private void emit(String event, String params) { handlers.get(event).accept(json(params)); }
    }

    private static JsonObject json(String value) { return JsonParser.parseString(value).getAsJsonObject(); }
}
