package com.atf.playwright;

import com.atf.core.Closeables;
import com.atf.ui.UiEngine;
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

    PlaywrightEngine(Playwright runtime, Browser browser, BrowserContext context, Page page) {
        this.runtime = runtime; this.browser = browser; this.context = context; this.page = page;
    }

    @Override public void navigate(URI url) { page.navigate(url.toString(), new Page.NavigateOptions().setWaitUntil(WaitUntilState.DOMCONTENTLOADED)); }
    @Override public void click(String css) { page.locator(css).first().click(); }
    @Override public void fill(String css, String value) { page.locator(css).first().fill(value); }
    @Override public String text(String css) { var locator = page.locator(css).first(); locator.waitFor(); return locator.innerText().strip(); }
    @Override public URI currentUrl() { return URI.create(page.url()); }
    @Override public byte[] screenshot() { return page.screenshot(new Page.ScreenshotOptions().setFullPage(false)); }
    @Override public String description() { return "Chromium " + browser.version(); }
    @Override public void close() { if (!closed) { closed = true; Closeables.closeAll(context, browser, runtime); } }
}
