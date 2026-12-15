package com.atf.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Page;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

public final class NavigationTrafficTest {
    @Test public void passiveDispatchSurvivesNavigationWithoutEvaluatingTheDestroyedPageContext() {
        var calls = new ArrayList<String>();
        String[] cachedUrl = {"https://ui.example.invalid/auth/register"}; boolean[] queued = {false}; int[] sessions = {0};
        var network = port(CDPSession.class, (proxy, method, args) -> {
            if (method.getName().equals("send")) calls.add(String.valueOf(args[0]));
            else if (method.getName().equals("detach")) calls.add("network.detach");
            return null;
        });
        var session = port(CDPSession.class, (proxy, method, args) -> {
            calls.add(method.getName().equals("send") ? String.valueOf(args[0]) : method.getName());
            if (method.getName().equals("send") && queued[0]) cachedUrl[0] = "https://ui.example.invalid/auth/login";
            return null;
        });
        var browser = port(Browser.class, (proxy, method, args) -> {
            if (method.getName().equals("newBrowserCDPSession")) { sessions[0]++; return session; }
            calls.add("browser." + method.getName()); return null;
        });
        var context = port(BrowserContext.class, (proxy, method, args) -> {
            if (method.getName().equals("newCDPSession")) return network;
            calls.add("context." + method.getName()); return null;
        });
        var page = port(Page.class, (proxy, method, args) -> {
            if (method.getName().equals("evaluate")) throw new AssertionError("Navigation destroyed this execution context");
            if (method.getName().equals("url")) return cachedUrl[0];
            return null;
        });
        var engine = new PlaywrightEngine(null, browser, context, page, 1000);
        Assertions.assertEquals("/auth/register", engine.currentUrl().getPath());
        engine.captureTraffic(URI.create("https://api.example.invalid"));
        Assertions.assertEquals(0, engine.trafficMarker()); Assertions.assertTrue(engine.trafficSince(0).isEmpty());
        Assertions.assertThrows(IllegalStateException.class, () -> engine.captureTraffic(URI.create("https://api.example.invalid")));
        queued[0] = true; Assertions.assertEquals("/auth/login", engine.currentUrl().getPath()); Assertions.assertEquals(1, sessions[0]);
        engine.close(); engine.close();
        Assertions.assertEquals(List.of("Browser.getVersion", "Network.enable", "Browser.getVersion", "Browser.getVersion", "Browser.getVersion", "network.detach", "detach", "context.close", "browser.close"), calls,
                "TRAFFIC-NAVIGATION: Repair hint: dispatch through the owned browser session and detach it once; never evaluate page readiness to pump passive events.");
    }

    @Test public void aNavigationInvalidatedReadIsAbsentWithoutRetryingActionsOrMaskingOtherFailures() {
        int[] reads = {0};
        var terminal = new com.microsoft.playwright.PlaywrightException("Target page, context or browser has been closed");
        var page = port(Page.class, (proxy, method, args) -> {
            if (!method.getName().equals("evaluate")) throw new AssertionError("Only one read is allowed per observation");
            return switch (++reads[0]) {
                case 1 -> throw new com.microsoft.playwright.PlaywrightException(
                        "Execution context was destroyed, most likely because of a navigation");
                case 2 -> java.util.Map.of("text", "My account", "visible", true, "enabled", true,
                        "count", 1, "width", 100, "height", 24);
                default -> throw terminal;
            };
        });
        var engine = new PlaywrightEngine(null, null, null, page, 1000);
        Assertions.assertEquals(com.atf.core.ElementState.absent(), engine.observe("h1"));
        Assertions.assertEquals(1, reads[0], "DOM-NAVIGATION: Repair hint: defer a fresh read to the caller's existing bounded wait; never replay an action.");
        Assertions.assertEquals("My account", engine.observe("h1").text());
        Assertions.assertSame(terminal, Assertions.assertThrows(com.microsoft.playwright.PlaywrightException.class, () -> engine.observe("h1")));
        Assertions.assertEquals(3, reads[0]);
    }

    private enum FailedStart { PAGE_ENABLE, BROWSER_SESSION }

    @ParameterizedTest
    @EnumSource(FailedStart.class)
    void failedCaptureDetachesItsPageSessionAndLeavesTheEngineReadyToRetry(FailedStart step) {
        var failure = new IllegalStateException("Capture setup failed");
        var calls = new ArrayList<String>();
        var pages = new ArrayDeque<CDPSession>();
        pages.add(pageSession("first", calls, step == FailedStart.PAGE_ENABLE ? failure : null));
        pages.add(pageSession("retry", calls, null));
        var pump = port(CDPSession.class, (proxy, method, args) -> {
            if (method.getName().equals("detach")) calls.add("browser.detach");
            return null;
        });
        var browser = port(Browser.class, (proxy, method, args) -> {
            if (!method.getName().equals("newBrowserCDPSession")) return null;
            if (step == FailedStart.BROWSER_SESSION && !pages.isEmpty()) throw failure;
            return pump;
        });
        var context = port(BrowserContext.class, (proxy, method, args) ->
                method.getName().equals("newCDPSession") ? pages.removeFirst() : null);
        var origin = URI.create("https://api.example.invalid");

        try (var engine = new PlaywrightEngine(null, browser, context, null, 1000)) {
            Assertions.assertSame(failure, Assertions.assertThrows(IllegalStateException.class, () -> engine.captureTraffic(origin)));
            Assertions.assertEquals(List.of("first.enable", "first.detach"), calls);
            var inactive = Assertions.assertThrows(IllegalStateException.class,
                    () -> engine.trafficDiagnosticsSince(0));
            Assertions.assertEquals("Traffic capture is not active", inactive.getMessage());

            engine.captureTraffic(origin);
            Assertions.assertEquals(0, engine.trafficMarker());
        }
        Assertions.assertEquals(List.of("first.enable", "first.detach", "retry.enable", "retry.detach", "browser.detach"), calls);
    }

    private static CDPSession pageSession(String label, List<String> calls, RuntimeException enableFailure) {
        return port(CDPSession.class, (proxy, method, args) -> {
            switch (method.getName()) {
                case "send" -> {
                    Assertions.assertEquals("Network.enable", args[0]);
                    calls.add(label + ".enable");
                    if (enableFailure != null) throw enableFailure;
                }
                case "detach" -> calls.add(label + ".detach");
                default -> { }
            }
            return null;
        });
    }

    private static <T> T port(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
