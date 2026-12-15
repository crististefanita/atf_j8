package com.atf.playwright;

import com.atf.core.Closeables;
import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngineProvider;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import java.util.Map;

public final class PlaywrightProvider implements UiEngineProvider {
    private static final String BROWSER_LOCALE = "en-US";
    private static final String SKIP_BROWSER_DOWNLOAD = "PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD";

    @Override public Engine engine() { return Engine.PLAYWRIGHT; }

    @Override public UiEngine open(RunConfiguration configuration) {
        if (configuration.engine() != engine()) throw new IllegalArgumentException("PlaywrightProvider requires ui.engine=playwright");
        Playwright runtime = null;
        Browser browser = null;
        BrowserContext context = null;
        try {
            runtime = Playwright.create(runtimeOptions());
            browser = runtime.chromium().launch(launchOptions(configuration));
            context = browser.newContext(contextOptions(configuration));
            long timeoutMillis = configuration.timeout().toMillis();
            var page = openPage(context, timeoutMillis);
            return new PlaywrightEngine(runtime, browser, context, page, timeoutMillis);
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, context);
            Closeables.suppress(failure, browser);
            Closeables.suppress(failure, runtime);
            throw failure;
        }
    }

    static Playwright.CreateOptions runtimeOptions() {
        return new Playwright.CreateOptions().setEnv(Map.of(SKIP_BROWSER_DOWNLOAD, "1"));
    }

    static BrowserType.LaunchOptions launchOptions(RunConfiguration configuration) {
        var options = new BrowserType.LaunchOptions().setHeadless(configuration.headless())
                .setTimeout(configuration.timeout().toMillis());
        if (configuration.browserBinary() != null) options.setExecutablePath(configuration.browserBinary());
        return options;
    }

    private static Browser.NewContextOptions contextOptions(RunConfiguration configuration) {
        return new Browser.NewContextOptions().setLocale(BROWSER_LOCALE)
                .setViewportSize(configuration.width(), configuration.height());
    }

    private static Page openPage(BrowserContext context, long timeoutMillis) {
        var page = context.newPage();
        page.setDefaultTimeout(timeoutMillis);
        page.setDefaultNavigationTimeout(timeoutMillis);
        return page;
    }
}
