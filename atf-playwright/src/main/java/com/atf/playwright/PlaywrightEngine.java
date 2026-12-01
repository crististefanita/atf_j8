package com.atf.playwright;

import com.atf.core.Closeables;
import com.atf.ui.UiEngine;
import com.atf.ui.DomSnapshot;
import com.atf.api.TrafficJournal;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.WaitUntilState;
import java.net.URI;

final class PlaywrightEngine implements UiEngine {
    private final Playwright runtime;
    private final Browser browser;
    private final BrowserContext context;
    private final Page page;
    private boolean closed;
    private TrafficJournal traffic;
    private com.microsoft.playwright.CDPSession eventPump;
    private final java.util.Map<com.microsoft.playwright.Request,TrafficJournal.Pending> pending = new java.util.HashMap<>();

    PlaywrightEngine(Playwright runtime, Browser browser, BrowserContext context, Page page) {
        this.runtime = runtime; this.browser = browser; this.context = context; this.page = page;
        page.onRequest(request -> {
            if (traffic != null) {
                var captured = traffic.request(request.method(), request.url(), request.postData());
                if (captured != null) pending.put(request, captured);
                if (pending.size() > 256) throw new IllegalStateException("Pending traffic capture exceeds its budget");
            }
        });
        page.onRequestFinished(request -> {
            var captured = pending.remove(request);
            if (captured == null) return;
            var response = request.response();
            if (response == null) return;
            String body;
            try { body = response.text(); } catch (RuntimeException unavailable) { body = "{\"capture\":\"unavailable\"}"; }
            traffic.complete(captured, response.status(), body, java.util.Objects.requireNonNullElse(response.headerValue("content-type"), ""),
                    Math.max(0, System.nanoTime() - captured.started()));
        });
        page.onRequestFailed(pending::remove);
    }

    @Override public void navigate(URI url) { page.navigate(url.toString(), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED)); }
    @Override public void click(String css) { page.locator(css).first().click(); }
    @Override public void fill(String css, String value) { page.locator(css).first().fill(value); }
    @Override public String text(String css) { var locator = page.locator(css).first(); locator.waitFor(); return locator.innerText().strip(); }
    @Override public void select(String css, String label) { page.locator(css).first().selectOption(new com.microsoft.playwright.options.SelectOption().setLabel(label)); }
    @Override public ElementState observe(String css) { return DomSnapshot.from((java.util.Map<?,?>)page.evaluate(DomSnapshot.SCRIPT, css)); }
    @Override public void captureTraffic(URI origin) {
        if (traffic != null) throw new IllegalStateException("Traffic capture is already active");
        traffic = new TrafficJournal(origin, 128);
        eventPump = browser.newBrowserCDPSession();
    }
    @Override public long trafficMarker() { pumpTraffic(); return traffic.marker(); }
    @Override public java.util.List<NetworkExchange> trafficSince(long marker) { pumpTraffic(); return traffic.since(marker); }

    private void pumpTraffic() {
        if (traffic == null) throw new IllegalStateException("Traffic capture is not active");
        // A browser-scoped read dispatches events without borrowing a navigation-scoped JS context.
        eventPump.send("Browser.getVersion");
    }
    @Override public URI currentUrl() { return URI.create(page.url()); }
    @Override public byte[] screenshot() { return page.screenshot(new Page.ScreenshotOptions().setFullPage(false)); }
    @Override public String description() { return "Chromium " + browser.version(); }
    @Override public void close() {
        if (!closed) {
            closed = true;
            Closeables.closeAll(() -> { if (eventPump != null) eventPump.detach(); }, context, browser, runtime);
        }
    }
}
