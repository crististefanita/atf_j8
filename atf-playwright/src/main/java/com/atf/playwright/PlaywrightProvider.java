package com.atf.playwright;

import com.atf.core.Closeables;
import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngineProvider;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Playwright;

public final class PlaywrightProvider implements UiEngineProvider {
    @Override public Engine engine() { return Engine.PLAYWRIGHT; }

    @Override public UiEngine open(RunConfiguration configuration) {
        if (configuration.engine() != engine()) throw new IllegalArgumentException("PlaywrightProvider requires ui.engine=playwright");
        Playwright runtime = null; Browser browser = null; BrowserContext context = null;
        try {
            runtime = Playwright.create(runtimeOptions());
            browser = runtime.chromium().launch(launchOptions(configuration));
            context = browser.newContext(new Browser.NewContextOptions()
                    .setViewportSize(configuration.width(), configuration.height()).setLocale("en-US"));
            var page = context.newPage();
            page.setDefaultTimeout(configuration.timeout().toMillis());
            page.setDefaultNavigationTimeout(configuration.timeout().toMillis());
            return new PlaywrightEngine(runtime, browser, context, page, configuration.timeout().toMillis());
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, context); Closeables.suppress(failure, browser); Closeables.suppress(failure, runtime);
            throw failure;
        }
    }

    static Playwright.CreateOptions runtimeOptions() {
        return new Playwright.CreateOptions().setEnv(java.util.Map.of("PLAYWRIGHT_SKIP_BROWSER_DOWNLOAD", "1"));
    }

    static BrowserType.LaunchOptions launchOptions(RunConfiguration configuration) {
        var options = new BrowserType.LaunchOptions().setHeadless(configuration.headless())
                .setTimeout(configuration.timeout().toMillis());
        if (configuration.browserBinary() != null) options.setExecutablePath(configuration.browserBinary());
        return options;
    }
}
