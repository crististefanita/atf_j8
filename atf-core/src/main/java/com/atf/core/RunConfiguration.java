package com.atf.core;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Properties;
import java.util.Set;
import java.util.Objects;

/** Immutable configuration captured before acquiring a browser or report. */
public record RunConfiguration(Path projectRoot, Engine engine, boolean headless, Duration timeout,
                               int width, int height, URI baseUrl, Path browserBinary,
                               Path driverBinary, Path reportDirectory) {
    public static final Set<String> KEYS = Set.of("ui.engine", "ui.headless", "ui.timeout.seconds",
            "ui.viewport.width", "ui.viewport.height", "ui.browser.binary", "ui.driver.binary",
            "app.base.url", "reports.directory");

    public RunConfiguration {
        projectRoot = Objects.requireNonNull(projectRoot, "projectRoot").toAbsolutePath().normalize();
        Objects.requireNonNull(engine); Objects.requireNonNull(baseUrl, "app.base.url"); Objects.requireNonNull(timeout);
        if (!("https".equalsIgnoreCase(baseUrl.getScheme()) || "http".equalsIgnoreCase(baseUrl.getScheme()))
                || baseUrl.getHost() == null || baseUrl.getUserInfo() != null)
            throw new IllegalArgumentException("app.base.url requires an HTTP(S) host without embedded credentials");
        reportDirectory = Objects.requireNonNull(reportDirectory, "reports.directory");
        if (!reportDirectory.isAbsolute()) {
            reportDirectory = projectRoot.resolve(reportDirectory).normalize();
            if (!reportDirectory.startsWith(projectRoot)) throw new IllegalArgumentException("reports.directory escapes the project root");
        }
        reportDirectory = reportDirectory.toAbsolutePath().normalize();
        browserBinary = resolvedBinary(projectRoot, "ui.browser.binary", browserBinary);
        driverBinary = resolvedBinary(projectRoot, "ui.driver.binary", driverBinary);
        if (timeout.isZero() || timeout.isNegative() || timeout.compareTo(Duration.ofSeconds(300)) > 0)
            throw new IllegalArgumentException("UI timeout must be positive and at most 300 seconds");
        if (width < 320 || width > 3840 || height < 200 || height > 2160)
            throw new IllegalArgumentException("Viewport must be within 320..3840 by 200..2160");
    }

    public static RunConfiguration load() {
        Path root = findRoot();
        var values = new Properties();
        try (var reader = Files.newBufferedReader(root.resolve("config/atf.properties"), StandardCharsets.UTF_8)) {
            values.load(reader);
        } catch (IOException failure) { throw new IllegalStateException("Cannot read config/atf.properties", failure); }
        Properties overrides = System.getProperties();
        for (String key : overrides.stringPropertyNames()) {
            if (key.startsWith("ui.") && !KEYS.contains(key))
                throw new IllegalArgumentException("Unknown UI setting: " + key + "; inspect config/atf.properties");
            if (KEYS.contains(key)) values.setProperty(key, overrides.getProperty(key));
        }
        return from(root, values);
    }

    public static RunConfiguration from(Path projectRoot, Properties values) {
        Path root = projectRoot.toAbsolutePath().normalize();
        for (String key : values.stringPropertyNames()) if (!KEYS.contains(key))
            throw new IllegalArgumentException("Unknown configuration key: " + key);
        Engine engine = Engine.parse(required(values, "ui.engine"));
        String flag = required(values, "ui.headless");
        if (!flag.equalsIgnoreCase("true") && !flag.equalsIgnoreCase("false"))
            throw new IllegalArgumentException("ui.headless must be true or false: " + flag);
        URI url;
        try { url = URI.create(required(values, "app.base.url")); }
        catch (IllegalArgumentException failure) {
            throw new IllegalArgumentException("app.base.url must be a valid HTTP(S) URI", failure);
        }
        Path output = Path.of(required(values, "reports.directory"));
        return new RunConfiguration(root, engine, Boolean.parseBoolean(flag),
                Duration.ofSeconds(number(values, "ui.timeout.seconds", 1, 300)),
                number(values, "ui.viewport.width", 320, 3840), number(values, "ui.viewport.height", 200, 2160),
                url, binary(values, "ui.browser.binary"), binary(values, "ui.driver.binary"),
                output);
    }

    private static Path binary(Properties values, String key) {
        String value = values.getProperty(key, "").strip();
        if (value.isEmpty()) return null;
        return Path.of(value);
    }

    private static Path resolvedBinary(Path root, String key, Path value) {
        if (value == null) return null;
        Path file = root.resolve(value).toAbsolutePath().normalize();
        if (!Files.isRegularFile(file)) throw new IllegalArgumentException(key + " is not a file: " + file);
        return file;
    }

    private static int number(Properties values, String key, int minimum, int maximum) {
        String value = required(values, key);
        try {
            int number = Integer.parseInt(value);
            if (number >= minimum && number <= maximum) return number;
        } catch (NumberFormatException ignored) { }
        throw new IllegalArgumentException(key + " must be an integer in " + minimum + ".." + maximum + ": " + value);
    }

    private static String required(Properties values, String key) {
        String value = values.getProperty(key, "").strip();
        if (value.isEmpty()) throw new IllegalArgumentException("Missing configuration: " + key);
        return value;
    }

    public static Path findRoot() {
        String explicit = System.getProperty("atf.project.root", "").strip();
        Path candidate = Path.of(explicit.isEmpty() ? System.getProperty("user.dir") : explicit).toAbsolutePath().normalize();
        while (candidate != null) {
            if (Files.isRegularFile(candidate.resolve("config/atf.properties")) && Files.isRegularFile(candidate.resolve("pom.xml"))) return candidate;
            if (!explicit.isEmpty()) break;
            candidate = candidate.getParent();
        }
        throw new IllegalStateException("Cannot locate the project; set atf.project.root to its root directory");
    }
}
