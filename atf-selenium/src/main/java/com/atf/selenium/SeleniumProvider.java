package com.atf.selenium;

import com.atf.core.Closeables;
import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngineProvider;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.logging.Level;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.Platform;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeDriverService;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.remote.http.ClientConfig;

public final class SeleniumProvider implements UiEngineProvider {
    private static final boolean WINDOWS = Platform.getCurrent().is(Platform.WINDOWS);
    private static final String LOGGING_CAPABILITY = "goog:loggingPrefs";
    private static final String VIEWPORT_SIZE = "return [window.innerWidth, window.innerHeight];";

    @Override public Engine engine() { return Engine.SELENIUM; }

    @Override public UiEngine open(RunConfiguration configuration) {
        if (configuration.engine() != engine()) throw new IllegalArgumentException("SeleniumProvider requires ui.engine=selenium");
        var profile = SeleniumProfile.create(WINDOWS);
        try {
            return open(configuration, profile);
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, profile);
            throw failure;
        }
    }

    private static UiEngine open(RunConfiguration configuration, SeleniumProfile profile) {
        var service = driverService(configuration, WINDOWS ? profile.driverEnvironment() : Map.of());
        ChromeDriver driver = null;
        try {
            var options = launchOptions(configuration, profile);
            driver = new ChromeDriver(service, options, clientConfiguration(configuration));
            if (WINDOWS) {
                var capabilities = driver.getCapabilities();
                profile.requireOwned(capabilities.getCapability("chrome"), capabilities.getCapability("goog:processID"));
            }
            configureSession(driver, configuration);
            var owned = driver;
            return new SeleniumEngine(owned, configuration.timeout(),
                    () -> quit(owned, service, profile), profile);
        } catch (RuntimeException | Error failure) {
            var owned = driver;
            Closeables.suppress(failure, () -> quit(owned, service, profile));
            throw failure;
        }
    }

    private static void quit(ChromeDriver driver, ChromeDriverService service, SeleniumProfile profile) {
        Closeables.closeAll(profile::rememberChromeTree, driver == null ? null : driver::quit,
                () -> stopOwnedService(service));
    }

    private static ChromeOptions launchOptions(RunConfiguration configuration, SeleniumProfile profile) {
        var options = new ChromeOptions();
        var logging = new LoggingPreferences();
        logging.enable(LogType.PERFORMANCE, Level.ALL);
        options.setCapability(LOGGING_CAPABILITY, logging);
        if (configuration.headless()) options.addArguments("--headless=new");
        if (WINDOWS) {
            options.addArguments("--remote-debugging-pipe");
            options.setExperimentalOption("quitGracefully", true);
            options.setExperimentalOption("excludeSwitches", List.of("enable-logging"));
        } else {
            options.addArguments("--user-data-dir=" + profile.directory());
        }
        options.addArguments("--lang=en-US", "--force-device-scale-factor=1",
                "--window-size=" + configuration.width() + ',' + configuration.height());
        if (configuration.browserBinary() != null) options.setBinary(configuration.browserBinary().toString());
        return options;
    }

    private static void configureSession(ChromeDriver driver, RunConfiguration configuration) {
        driver.manage().timeouts().implicitlyWait(Duration.ZERO)
                .pageLoadTimeout(configuration.timeout()).scriptTimeout(configuration.timeout());
        if (WINDOWS && configuration.headless()) {
            driver.executeCdpCommand("Emulation.setDeviceMetricsOverride", Map.of(
                    "width", configuration.width(), "height", configuration.height(),
                    "deviceScaleFactor", 1, "mobile", false));
            return;
        }
        var viewport = (List<?>) driver.executeScript(VIEWPORT_SIZE);
        int innerWidth = ((Number) viewport.get(0)).intValue();
        int innerHeight = ((Number) viewport.get(1)).intValue();
        var window = driver.manage().window();
        Dimension outer = window.getSize();
        window.setSize(new Dimension(outer.getWidth() + configuration.width() - innerWidth,
                outer.getHeight() + configuration.height() - innerHeight));
    }

    private static void stopOwnedService(ChromeDriverService service) {
        if (service.isRunning()) service.stop();
        if (service.isRunning()) throw new IllegalStateException("The owned ChromeDriver service is still running after cleanup");
    }

    static ChromeDriverService driverService(RunConfiguration configuration) {
        return driverService(configuration, Map.of());
    }

    private static ChromeDriverService driverService(RunConfiguration configuration, Map<String, String> environment) {
        var builder = environment.isEmpty() ? new LocalChromeService.Builder() : new ChromeDriverService.Builder();
        builder.usingAnyFreePort().withTimeout(configuration.timeout()).withEnvironment(environment);
        if (configuration.driverBinary() != null) builder.usingDriverExecutable(configuration.driverBinary().toFile());
        return builder.build();
    }

    static ClientConfig clientConfiguration(RunConfiguration configuration) {
        return ClientConfig.defaultConfig().connectionTimeout(configuration.timeout());
    }
}
