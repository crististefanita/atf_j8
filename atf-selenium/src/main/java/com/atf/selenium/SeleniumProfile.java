package com.atf.selenium;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;

/** A temporary profile owned by one ChromeDriver invocation. */
final class SeleniumProfile implements AutoCloseable {
    private final Path directory;

    private SeleniumProfile(Path directory) { this.directory = directory; }

    static SeleniumProfile create() {
        try { return new SeleniumProfile(Files.createTempDirectory("atf-selenium-").toAbsolutePath()); }
        catch (IOException failure) { throw new UncheckedIOException("Cannot allocate the Selenium profile", failure); }
    }

    Path directory() { return directory; }

    @Override public void close() {
        try {
            List<Path> owned;
            try (var tree = Files.walk(directory)) {
                owned = tree.sorted(Comparator.reverseOrder()).toList();
            }
            for (Path entry : owned) Files.deleteIfExists(entry);
        } catch (NoSuchFileException missing) {
            if (!directory.toString().equals(missing.getFile()))
                throw new UncheckedIOException("Cannot remove the Selenium profile", missing);
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot remove the Selenium profile", failure);
        }
    }
}
