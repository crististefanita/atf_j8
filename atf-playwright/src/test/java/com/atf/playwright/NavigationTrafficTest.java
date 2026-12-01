package com.atf.playwright;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Page;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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

    private static <T> T port(Class<T> type, java.lang.reflect.InvocationHandler handler) {
        return type.cast(Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[]{type}, handler));
    }
}
