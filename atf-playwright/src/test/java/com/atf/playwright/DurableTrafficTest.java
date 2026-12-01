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
        new PlaywrightTraffic(session, journal, new CDPSession.SendOptions().setTimeout(1000));
        handlers.get("Network.requestWillBeSent").accept(json("{\"requestId\":\"login\",\"timestamp\":10,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.invalid/users/login\",\"postData\":\"{\\\"email\\\":\\\"private@example.test\\\",\\\"password\\\":\\\"private-password\\\"}\"}}"));
        handlers.get("Network.responseReceived").accept(json("{\"requestId\":\"login\",\"response\":{\"status\":200,\"mimeType\":\"application/json\"}}"));
        handlers.get("Network.loadingFinished").accept(json("{\"requestId\":\"login\",\"timestamp\":11}"));
        var exchange = journal.since(0).getFirst();
        Assertions.assertEquals("{\"access_token\":\"[redacted]\"}", exchange.responseJson());
        Assertions.assertFalse(exchange.requestJson().contains("private")); Assertions.assertEquals(1_000_000_000L, exchange.elapsedNanos());
        readable[0] = false;
        handlers.get("Network.requestWillBeSent").accept(json("{\"requestId\":\"missing\",\"timestamp\":12,\"request\":{\"method\":\"POST\",\"url\":\"https://api.example.invalid/users/login\"}}"));
        handlers.get("Network.responseReceived").accept(json("{\"requestId\":\"missing\",\"response\":{\"status\":200,\"mimeType\":\"application/json\"}}"));
        handlers.get("Network.loadingFinished").accept(json("{\"requestId\":\"missing\",\"timestamp\":13}"));
        Assertions.assertTrue(journal.since(1).getFirst().responseJson().contains("original-response-not-readable"));
        Assertions.assertEquals(List.of("Network.enable", "Network.getResponseBody", "Network.getResponseBody"), commands,
                "TRAFFIC-DURABLE: Repair hint: preserve the original passive response across navigation; never reconstruct it with a second login.");
    }

    private static JsonObject json(String value) { return JsonParser.parseString(value).getAsJsonObject(); }
}
