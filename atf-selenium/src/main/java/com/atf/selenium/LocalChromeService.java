package com.atf.selenium;

import java.io.File;
import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.chrome.ChromeDriverService;

/** W3C quit closes the browser session. Selenium then stops the subprocess it started. */
final class LocalChromeService extends ChromeDriverService {
    private LocalChromeService(File executable, int port, Duration timeout, List<String> arguments,
                               Map<String, String> environment) throws IOException {
        super(executable, port, timeout, arguments, environment);
    }

    @Override protected boolean hasShutdownEndpoint() { return false; }

    static final class Builder extends ChromeDriverService.Builder {
        @Override protected ChromeDriverService createDriverService(File executable, int port, Duration timeout,
                                                                    List<String> arguments, Map<String, String> environment) {
            try { return new LocalChromeService(executable, port, timeout, arguments, environment); }
            catch (IOException failure) { throw new java.io.UncheckedIOException("Cannot own the local ChromeDriver service", failure); }
        }
    }
}
