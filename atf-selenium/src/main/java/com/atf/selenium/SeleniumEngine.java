package com.atf.selenium;

import com.atf.ui.UiEngine;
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
    private boolean closed;

    SeleniumEngine(ChromeDriver driver, Duration timeout) { this.driver = driver; this.wait = new WebDriverWait(driver, timeout); }
    @Override public void navigate(URI url) { driver.get(url.toString()); }
    @Override public void click(String css) { wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector(css))).click(); }
    @Override public void fill(String css, String value) { var input = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css))); input.clear(); input.sendKeys(value); }
    @Override public String text(String css) { return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(css))).getText().strip(); }
    @Override public URI currentUrl() { return URI.create(driver.getCurrentUrl()); }
    @Override public byte[] screenshot() { return driver.getScreenshotAs(OutputType.BYTES); }
    @Override public String description() { return driver.getCapabilities().getBrowserName() + ' ' + driver.getCapabilities().getBrowserVersion(); }
    @Override public void close() { if (!closed) { closed = true; driver.quit(); } }
}
