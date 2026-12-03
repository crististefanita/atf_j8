package com.atf.selenium;

import com.atf.core.Closeables;
import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngineProvider;
import java.time.Duration;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.http.ClientConfig;

public final class SeleniumProvider implements UiEngineProvider {
    private static final Duration QUIT_RESPONSE_BUDGET = Duration.ofSeconds(30);

    @Override public Engine engine() { return Engine.SELENIUM; }

    @Override public UiEngine open(RunConfiguration configuration) {
        if (configuration.engine() != engine()) throw new IllegalArgumentException("SeleniumProvider requires ui.engine=selenium");
        var service = driverService(configuration);
        ChromeDriver driver = null;
        try {
            var options = new ChromeOptions();
            var logging = new org.openqa.selenium.logging.LoggingPreferences();
            logging.enable(org.openqa.selenium.logging.LogType.PERFORMANCE, java.util.logging.Level.ALL);
            options.setCapability("goog:loggingPrefs", logging);
            if (configuration.headless()) options.addArguments("--headless=new");
            options.addArguments("--lang=en-US", "--force-device-scale-factor=1", "--window-size=" + configuration.width() + ',' + configuration.height());
            if (configuration.browserBinary() != null) options.setBinary(configuration.browserBinary().toString());
            driver = new ChromeDriver(service, options, clientConfiguration(configuration));
            driver.manage().timeouts().implicitlyWait(Duration.ZERO).pageLoadTimeout(configuration.timeout()).scriptTimeout(configuration.timeout());
            int innerWidth = ((Number)((JavascriptExecutor)driver).executeScript("return window.innerWidth")).intValue();
            int innerHeight = ((Number)((JavascriptExecutor)driver).executeScript("return window.innerHeight")).intValue();
            Dimension outer = driver.manage().window().getSize();
            driver.manage().window().setSize(new Dimension(outer.getWidth() + configuration.width() - innerWidth,
                    outer.getHeight() + configuration.height() - innerHeight));
            var owned = driver;
            return new SeleniumEngine(owned, configuration.timeout(),
                    () -> Closeables.closeAll(owned::quit, () -> stopOwnedService(service)));
        } catch (RuntimeException | Error failure) {
            if (driver != null) { var owned = driver; Closeables.suppress(failure, owned::quit); }
            Closeables.suppress(failure, service::stop);
            throw failure;
        }
    }

    private static void stopOwnedService(ChromeDriverService service) {
        if (service.isRunning()) service.stop();
        if (service.isRunning()) throw new IllegalStateException("The owned ChromeDriver service is still running after cleanup");
    }

    static ChromeDriverService driverService(RunConfiguration configuration) {
        var builder = new LocalChromeService.Builder().usingAnyFreePort().withTimeout(configuration.timeout());
        if (configuration.driverBinary() != null) builder.usingDriverExecutable(configuration.driverBinary().toFile());
        return builder.build();
    }

    static ClientConfig clientConfiguration(RunConfiguration configuration) {
        var client = ClientConfig.defaultConfig().connectionTimeout(configuration.timeout());
        return client.withFilter(client.filter().andThen(new SessionQuitFilter(QUIT_RESPONSE_BUDGET)));
    }
}
