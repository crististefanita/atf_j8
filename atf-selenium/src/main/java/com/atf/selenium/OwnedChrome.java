package com.atf.selenium;

import java.util.ArrayList;
import java.util.List;

/** Retains the Windows process handles reported by this ChromeDriver session. */
final class OwnedChrome {
    private ProcessHandle browser;
    private List<ProcessHandle> processes = List.of();

    void attach(Object capability) {
        if (capability instanceof Number pid && pid.longValue() > 0) {
            browser = ProcessHandle.of(pid.longValue()).orElse(null);
            if (browser != null) processes = List.of(browser);
        }
    }

    void rememberTree() {
        if (browser == null || !browser.isAlive()) return;
        var owned = new ArrayList<ProcessHandle>();
        owned.add(browser);
        try (var descendants = browser.descendants()) {
            descendants.forEach(owned::add);
        }
        processes = List.copyOf(owned);
    }

    void terminateSurvivors() {
        for (var process : processes) {
            if (process.isAlive()) process.destroyForcibly();
        }
    }
}
