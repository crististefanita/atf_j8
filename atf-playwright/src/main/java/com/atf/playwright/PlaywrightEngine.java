package com.atf.playwright;

import com.atf.api.ChromiumNetwork;
import com.atf.api.TrafficJournal;
import com.atf.core.Closeables;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.ui.DomSnapshot;
import com.atf.ui.ReleasePhase;
import com.atf.ui.UiEngine;
import com.google.gson.JsonObject;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.CDPSession;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.PlaywrightException;
import com.microsoft.playwright.options.SelectOption;
import com.microsoft.playwright.options.WaitUntilState;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

final class PlaywrightEngine implements UiEngine {
    private static final String BROWSER_VERSION = "Browser.getVersion";
    private static final String NAVIGATION_CONTEXT_LOST = "Execution context was destroyed, most likely because of a navigation";

    private final Playwright runtime;
    private final Browser browser;
    private final BrowserContext context;
    private final Page page;
    private final CDPSession.SendOptions protocolBudget;
    private final List<ReleasePhase> releasePhases = new ArrayList<>();
    private CDPSession eventPump;
    private PlaywrightTraffic traffic;
    private boolean closed;

    PlaywrightEngine(Playwright runtime, Browser browser, BrowserContext context, Page page, long timeoutMillis) {
        if (timeoutMillis <= 0) throw new IllegalArgumentException("Protocol timeout must be positive");
        this.runtime = runtime;
        this.browser = browser;
        this.context = context;
        this.page = page;
        protocolBudget = new CDPSession.SendOptions().setTimeout(timeoutMillis);
    }

    @Override public void navigate(URI url) {
        page.navigate(url.toString(), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED));
    }

    @Override public void click(String css) { firstMatch(css).click(); }

    @Override public void fill(String css, String value) { firstMatch(css).fill(value); }

    @Override public String text(String css) {
        var match = firstMatch(css);
        match.waitFor();
        return match.innerText().strip();
    }

    @Override public void select(String css, String label) {
        firstMatch(css).selectOption(new SelectOption().setLabel(label));
    }

    private Locator firstMatch(String selector) {
        return page.locator(selector).first();
    }

    @Override public ElementState observe(String css) {
        try {
            return DomSnapshot.from((Map<?, ?>) page.evaluate(DomSnapshot.SCRIPT, css));
        } catch (PlaywrightException failure) {
            // Navigation can invalidate this read. The caller owns the bounded wait.
            if (failure.getMessage() != null && failure.getMessage().contains(NAVIGATION_CONTEXT_LOST)) {
                return ElementState.absent();
            }
            throw failure;
        }
    }

    @Override public void captureTraffic(URI origin) {
        if (traffic != null) throw new IllegalStateException("Traffic capture is already active");
        var journal = new TrafficJournal(origin, ChromiumNetwork.CAPTURE_HISTORY_LIMIT);
        var capture = new PlaywrightTraffic(context.newCDPSession(page), journal, protocolBudget);
        try {
            browserEvents();
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, capture);
            throw failure;
        }
        traffic = capture;
    }

    @Override public long trafficMarker() { return observeTraffic().marker(); }

    @Override public List<NetworkExchange> trafficSince(long marker) { return observeTraffic().since(marker); }

    @Override public List<TrafficJournal.Diagnostic> trafficDiagnosticsSince(long marker) {
        return requireTraffic().diagnosticsSince(marker);
    }

    private PlaywrightTraffic observeTraffic() {
        var active = requireTraffic();
        dispatchEvents();
        active.flush();
        return active;
    }

    private PlaywrightTraffic requireTraffic() {
        if (traffic == null) throw new IllegalStateException("Traffic capture is not active");
        return traffic;
    }

    private CDPSession browserEvents() {
        if (eventPump == null) eventPump = browser.newBrowserCDPSession();
        return eventPump;
    }

    private void dispatchEvents() {
        // A browser-scoped read dispatches events when the page context is changing.
        browserEvents().send(BROWSER_VERSION, new JsonObject(), protocolBudget);
    }

    @Override public URI currentUrl() {
        dispatchEvents();
        return URI.create(page.url());
    }

    @Override public byte[] screenshot() { return page.screenshot(new Page.ScreenshotOptions().setFullPage(false)); }

    @Override public String description() { return "Chromium " + browser.version(); }

    @Override public List<ReleasePhase> releasePhases() { return List.copyOf(releasePhases); }

    @Override public void close() {
        if (closed) return;
        closed = true;
        Closeables.closeAll(traffic, eventPump == null ? null : eventPump::detach,
                context == null ? null : ReleasePhase.measure(releasePhases, "context-close", context::close),
                browser == null ? null : ReleasePhase.measure(releasePhases, "browser-close", browser::close),
                runtime == null ? null : ReleasePhase.measure(releasePhases, "playwright-stop", runtime::close));
    }
}
