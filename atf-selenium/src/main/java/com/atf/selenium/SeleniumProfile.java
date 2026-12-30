package com.atf.selenium;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.FileSystemException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/** A private workspace owned by one ChromeDriver invocation. */
final class SeleniumProfile implements AutoCloseable {
    private static final Duration SHARING_LOCK_GRACE = Duration.ofSeconds(15);
    private static final Duration SHARING_LOCK_INTERVAL = Duration.ofMillis(100);
    private final Path directory;
    private final Duration sharingLockGrace;
    private final OwnedChrome chrome = new OwnedChrome();

    private SeleniumProfile(Path directory, Duration sharingLockGrace) {
        this.directory = directory;
        this.sharingLockGrace = sharingLockGrace;
    }

    static SeleniumProfile create(boolean windows) {
        try {
            var directory = Files.createTempDirectory("atf-selenium-").toAbsolutePath().normalize();
            return new SeleniumProfile(directory, windows ? SHARING_LOCK_GRACE : Duration.ZERO);
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot allocate the Selenium profile", failure);
        }
    }

    Path directory() { return directory; }

    Map<String, String> driverEnvironment() {
        String temp = directory.toString();
        return Map.of("TEMP", temp, "TMP", temp);
    }

    void requireOwned(Object chromeCapability, Object processId) {
        if (!(chromeCapability instanceof Map<?, ?> browser) || !(browser.get("userDataDir") instanceof String userData)) {
            throw new IllegalStateException("ChromeDriver did not report its profile directory");
        }
        var parent = Path.of(userData).toAbsolutePath().normalize().getParent();
        if (!directory.equals(parent)) {
            try {
                if (parent == null || !Files.isSameFile(directory, parent)) {
                    throw new IllegalStateException("ChromeDriver profile " + userData + " is outside its workspace " + directory);
                }
            } catch (IOException failure) {
                throw new UncheckedIOException("Cannot verify ChromeDriver profile " + userData + " in " + directory, failure);
            }
        }
        chrome.attach(processId);
    }

    void rememberChromeTree() { chrome.rememberTree(); }

    @Override public void close() {
        long recoveryStarted = 0;
        while (true) {
            try {
                removeOwnedFiles();
                return;
            } catch (FileSystemException sharing) {
                if (sharingLockGrace.isZero()) {
                    throw new UncheckedIOException("Cannot remove the Selenium profile", sharing);
                }
                if (recoveryStarted == 0) {
                    try {
                        chrome.terminateSurvivors(directory);
                    } catch (IOException | InterruptedException recovery) {
                        if (recovery instanceof InterruptedException) Thread.currentThread().interrupt();
                        sharing.addSuppressed(recovery);
                        throw new UncheckedIOException("Cannot recover the owned Selenium profile", sharing);
                    }
                    recoveryStarted = System.nanoTime();
                }
                if (System.nanoTime() - recoveryStarted >= sharingLockGrace.toNanos()) {
                    throw new UncheckedIOException("Cannot remove the Selenium profile", sharing);
                }
                try {
                    Thread.sleep(SHARING_LOCK_INTERVAL);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    sharing.addSuppressed(interrupted);
                    throw new UncheckedIOException("Interrupted while removing the Selenium profile", sharing);
                }
            } catch (IOException failure) {
                throw new UncheckedIOException("Cannot remove the Selenium profile", failure);
            }
        }
    }

    private void removeOwnedFiles() throws IOException {
        List<Path> owned;
        try (var tree = Files.walk(directory)) {
            owned = tree.sorted(Comparator.reverseOrder()).toList();
        } catch (NoSuchFileException missing) {
            if (directory.toString().equals(missing.getFile())) return;
            throw missing;
        } catch (UncheckedIOException traversal) {
            throw traversal.getCause();
        }
        for (Path entry : owned) Files.deleteIfExists(entry);
    }
}
