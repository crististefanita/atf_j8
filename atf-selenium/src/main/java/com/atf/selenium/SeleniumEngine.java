package com.atf.selenium;

import com.atf.ui.UiEngine;
import com.atf.ui.DomSnapshot;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

final class SeleniumEngine implements UiEngine {
    private final ChromeDriver driver;
    private final WebDriverWait wait;
    private final Runnable release;
    private boolean closed;
    private SeleniumTraffic traffic;

    SeleniumEngine(ChromeDriver driver, Duration timeout) { this(driver, timeout, driver::quit); }

    SeleniumEngine(ChromeDriver driver, Duration timeout, Runnable release) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, timeout);
        this.release = release;
    }

    @Override public void navigate(URI url) { driver.get(url.toString()); }

    @Override public void click(String css) { wait.until(ExpectedConditions.elementToBeClickable(selector(css))).click(); }

    @Override public void fill(String css, String value) {
        var input = wait.until(ExpectedConditions.refreshed(current -> {
            var candidate = ExpectedConditions.elementToBeClickable(selector(css)).apply(current);
            return candidate != null && !Boolean.parseBoolean(candidate.getDomProperty("readOnly")) ? candidate : null;
        }));
        if ("date".equals(input.getDomAttribute("type"))) {
            driver.executeScript("if(arguments[0].matches(':disabled') || arguments[0].readOnly) throw new Error('Input is not editable');"
                    + "Object.getOwnPropertyDescriptor(HTMLInputElement.prototype,'value').set.call(arguments[0],arguments[1]);"
                    + "arguments[0].dispatchEvent(new Event('input',{bubbles:true}));arguments[0].dispatchEvent(new Event('change',{bubbles:true}));", input, value);
        } else { input.clear(); input.sendKeys(value); }
    }

    @Override public String text(String css) { return wait.until(ExpectedConditions.visibilityOfElementLocated(selector(css))).getText().strip(); }

    @Override public void select(String css, String label) { new org.openqa.selenium.support.ui.Select(wait.until(ExpectedConditions.elementToBeClickable(selector(css)))).selectByVisibleText(label); }

    @Override public ElementState observe(String css) {
        return DomSnapshot.from((java.util.Map<?,?>)driver.executeScript("return (" + DomSnapshot.SCRIPT + ")(arguments[0]);", css));
    }

    @Override public void captureTraffic(URI origin) {
        if (traffic != null) throw new IllegalStateException("Traffic capture is already active");
        traffic = new SeleniumTraffic(driver, origin);
    }

    @Override public long trafficMarker() { requireTraffic(); return traffic.marker(); }

    @Override public java.util.List<NetworkExchange> trafficSince(long marker) { requireTraffic(); return traffic.since(marker); }

    @Override public java.util.List<com.atf.api.TrafficJournal.Diagnostic> trafficDiagnosticsSince(long marker) { requireTraffic(); return traffic.diagnosticsSince(marker); }

    private void requireTraffic() { if (traffic == null) throw new IllegalStateException("Traffic capture is not active"); }

    private static By selector(String value) { return value.startsWith("xpath=") ? By.xpath(value.substring(6)) : By.cssSelector(value); }

    @Override public URI currentUrl() { return URI.create(driver.getCurrentUrl()); }

    @Override public byte[] screenshot() { return driver.getScreenshotAs(OutputType.BYTES); }

    @Override public String description() { return driver.getCapabilities().getBrowserName() + ' ' + driver.getCapabilities().getBrowserVersion(); }

    @Override public void close() { if (!closed) { closed = true; release.run(); } }
}
