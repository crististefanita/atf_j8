package com.atf.selenium;

import com.atf.api.TrafficJournal;
import com.atf.core.Closeables;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.ui.DomSnapshot;
import com.atf.ui.ReleasePhase;
import com.atf.ui.UiEngine;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

final class SeleniumEngine implements UiEngine {
    private static final String XPATH_PREFIX = "xpath=";
    private static final String READ_ONLY = "readOnly";
    private static final String INPUT_TYPE = "type";
    private static final String DATE_INPUT = "date";
    private static final String OBSERVE_SELECTOR = "return (" + DomSnapshot.SCRIPT + ")(arguments[0]);";
    private static final String FILL_DATE_INPUT = """
            const [input, value] = arguments;
            if (input.matches(':disabled') || input.readOnly) throw new Error('Input is not editable');
            Object.getOwnPropertyDescriptor(HTMLInputElement.prototype, 'value').set.call(input, value);
            input.dispatchEvent(new Event('input', {bubbles: true}));
            input.dispatchEvent(new Event('change', {bubbles: true}));
            """;

    private final ChromeDriver driver;
    private final WebDriverWait wait;
    private final AutoCloseable quit;
    private final AutoCloseable profile;
    private final List<ReleasePhase> releasePhases = new ArrayList<>();
    private SeleniumTraffic traffic;
    private boolean closed;

    SeleniumEngine(ChromeDriver driver, Duration timeout) {
        this(driver, timeout, driver::quit, null);
    }

    SeleniumEngine(ChromeDriver driver, Duration timeout, AutoCloseable quit, AutoCloseable profile) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
        this.quit = quit;
        this.profile = profile;
    }

    @Override public void navigate(URI url) { driver.get(url.toString()); }

    @Override public void click(String css) { clickable(css).click(); }

    @Override public void fill(String css, String value) {
        var input = editable(css);
        if (DATE_INPUT.equals(input.getDomAttribute(INPUT_TYPE))) {
            driver.executeScript(FILL_DATE_INPUT, input, value);
        } else {
            input.clear();
            input.sendKeys(value);
        }
    }

    private WebElement editable(String selector) {
        var ready = ExpectedConditions.elementToBeClickable(locate(selector));
        return wait.until(ExpectedConditions.refreshed(current -> {
            var candidate = ready.apply(current);
            return candidate != null && !Boolean.parseBoolean(candidate.getDomProperty(READ_ONLY)) ? candidate : null;
        }));
    }

    private WebElement clickable(String selector) {
        return wait.until(ExpectedConditions.elementToBeClickable(locate(selector)));
    }

    @Override public String text(String css) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locate(css))).getText().strip();
    }

    @Override public void select(String css, String label) {
        new Select(clickable(css)).selectByVisibleText(label);
    }

    @Override public ElementState observe(String css) {
        return DomSnapshot.from((Map<?, ?>) driver.executeScript(OBSERVE_SELECTOR, css));
    }

    private static By locate(String selector) {
        return selector.startsWith(XPATH_PREFIX)
                ? By.xpath(selector.substring(XPATH_PREFIX.length()))
                : By.cssSelector(selector);
    }

    @Override public void captureTraffic(URI origin) {
        if (traffic != null) throw new IllegalStateException("Traffic capture is already active");
        traffic = new SeleniumTraffic(driver, origin);
    }

    @Override public long trafficMarker() { return requireTraffic().marker(); }

    @Override public List<NetworkExchange> trafficSince(long marker) { return requireTraffic().since(marker); }

    @Override public List<TrafficJournal.Diagnostic> trafficDiagnosticsSince(long marker) {
        return requireTraffic().diagnosticsSince(marker);
    }

    private SeleniumTraffic requireTraffic() {
        if (traffic == null) throw new IllegalStateException("Traffic capture is not active");
        return traffic;
    }

    @Override public URI currentUrl() { return URI.create(driver.getCurrentUrl()); }

    @Override public byte[] screenshot() { return driver.getScreenshotAs(OutputType.BYTES); }

    @Override public String description() {
        var capabilities = driver.getCapabilities();
        return capabilities.getBrowserName() + ' ' + capabilities.getBrowserVersion();
    }

    @Override public List<ReleasePhase> releasePhases() { return List.copyOf(releasePhases); }

    @Override public void close() {
        if (closed) return;
        closed = true;
        Closeables.closeAll(ReleasePhase.measure(releasePhases, "webdriver-quit", quit),
                profile == null ? null : ReleasePhase.measure(releasePhases, "profile-cleanup", profile));
    }
}
