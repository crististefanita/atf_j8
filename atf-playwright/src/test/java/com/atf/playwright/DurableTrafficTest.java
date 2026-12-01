package com.atf.playwright;

import com.atf.api.TrafficJournal;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Request;
import com.microsoft.playwright.Response;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.function.Consumer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DurableTrafficTest {
    @Test public void originalLoginBodyIsReadAtHeadersBeforeNavigationWithoutHttpReplay() {
        var handlers = new HashMap<String,Consumer<Object>>(); var calls = new ArrayList<String>();
        var page = port(Page.class, (proxy, method, args) -> {
            calls.add(method.getName());
            if (method.getName().startsWith("on")) {
                @SuppressWarnings("unchecked") var handler = (Consumer<Object>)args[0]; handlers.put(method.getName(), handler);
            }
            return null;
        });
        var request = port(Request.class, (proxy, method, args) -> switch (method.getName()) {
            case "method" -> "POST";
            case "url" -> "https://api.example.invalid/users/login";
            case "postData" -> "{\"email\":\"private@example.test\",\"password\":\"private-password\"}";
            case "timing" -> {
                var timing = method.getReturnType().getDeclaredConstructor().newInstance();
                method.getReturnType().getField("responseEnd").setDouble(timing, 1000); yield timing;
            }
            default -> throw new AssertionError("Unexpected request operation: " + method.getName());
        });
        boolean[] readable = {true};
        var response = port(Response.class, (proxy, method, args) -> switch (method.getName()) {
            case "request" -> request;
            case "status" -> 200;
            case "headerValue" -> "application/json";
            case "text" -> { if (!readable[0]) throw new IllegalStateException("Navigation discarded the response"); yield "{\"access_token\":\"private-token\"}"; }
            default -> throw new AssertionError("Unexpected response operation: " + method.getName());
        });
        var journal = new TrafficJournal(URI.create("https://api.example.invalid"), 8);
        var capture = new PlaywrightTraffic(page, journal);
        handlers.get("onRequest").accept(request); handlers.get("onResponse").accept(response);
        readable[0] = false;
        var exchange = journal.since(0).getFirst();
        Assertions.assertEquals("{\"access_token\":\"[redacted]\"}", exchange.responseJson());
        Assertions.assertFalse(exchange.requestJson().contains("private")); Assertions.assertEquals(1_000_000_000L, exchange.elapsedNanos());
        handlers.get("onRequest").accept(request); handlers.get("onResponse").accept(response);
        Assertions.assertTrue(journal.since(1).getFirst().responseJson().contains("original-response-not-readable"));
        capture.detach();
        Assertions.assertEquals(java.util.List.of("onRequest", "onResponse", "onRequestFailed", "offRequest", "offResponse", "offRequestFailed"), calls,
                "TRAFFIC-ORIGINAL: Repair hint: read the original response at headers, release listeners and keep capture gaps explicit; never send a replacement login or defer capture until later navigation.");
    }

    private static <T> T port(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
