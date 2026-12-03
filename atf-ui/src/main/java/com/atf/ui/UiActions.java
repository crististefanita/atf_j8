package com.atf.ui;

import com.atf.core.Comparison;
import com.atf.core.UiAuditEvent;
import com.atf.core.UiAuditSink;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Observes once per comparison; reporting failure cannot turn a failed assertion into PASS. */
public final class UiActions {
    private final UiEngine engine;
    private final UiAuditSink sink;
    private final Duration timeout;

    public UiActions(UiEngine engine, UiAuditSink sink, Duration timeout) {
        this.engine = Objects.requireNonNull(engine); this.sink = Objects.requireNonNull(sink);
        this.timeout = Objects.requireNonNull(timeout);
        if (timeout.isNegative() || timeout.isZero()) throw new IllegalArgumentException("UI timeout must be positive");
    }

    public void open(URI url) { action("Open page", url.toString(), () -> { engine.navigate(url); return null; }); }

    public void click(String title, String css) { action(title, css, () -> { engine.click(css); return null; }); }

    public void fill(String title, String css, String value) { action(title, css, () -> { engine.fill(css, value); return null; }); }

    public String readText(String title, String css) { return action(title, css, () -> engine.text(css)); }

    public void select(String title, String css, String label) { action(title, css, () -> { engine.select(css, label); return null; }); }

    public ElementState observe(String css) { return engine.observe(css); }

    public void captureTraffic(URI origin) { engine.captureTraffic(origin); }

    public long trafficMarker() { return engine.trafficMarker(); }

    public List<NetworkExchange> trafficSince(long marker) { return engine.trafficSince(marker); }

    public List<com.atf.api.TrafficJournal.Diagnostic> trafficDiagnosticsSince(long marker) { return engine.trafficDiagnosticsSince(marker); }

    public <T> T await(String title, String target, Supplier<T> observation, Predicate<T> ready) {
        return await(title, target, "readiness condition is satisfied", observation, ready);
    }

    public <T> T await(String title, String target, String expected, Supplier<T> observation, Predicate<T> ready) {
        Objects.requireNonNull(expected, "Readiness expectation");
        long started = System.nanoTime();
        long budget = timeout.toNanos();
        T latest = null;
        boolean observed = false;
        try {
            long remaining;
            do {
                latest = observation.get();
                observed = true;
                if (ready.test(latest)) return latest;
                remaining = budget - (System.nanoTime() - started);
                if (remaining <= 0) break;
                TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(50)));
            } while (System.nanoTime() - started < budget);
            throw new AssertionError(title + ": required observation did not settle within the configured budget");
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            var failure = new IllegalStateException("Observation interrupted", interrupted);
            observationFailed(title, target, expected, observed ? observationSummary(latest) : "no observation returned", started, failure);
            throw failure;
        } catch (RuntimeException | Error failure) {
            observationFailed(title, target, expected, observed ? observationSummary(latest) : "no observation returned", started, failure);
            throw failure;
        }
    }

    private static String observationSummary(Object observed) {
        if (observed instanceof ElementState state) return "matches=" + state.count() + ", visible=" + state.visible()
                + ", enabled=" + state.enabled() + ", text present=" + (state.text() != null && !state.text().isBlank());
        if (observed instanceof Boolean state) return "condition=" + state;
        if (observed instanceof List<?> rows) return "observed entries=" + rows.size();
        return observed == null ? "observation returned no value" : "observation returned a value";
    }

    private void observationFailed(String title, String target, String expected, String actual, long started, Throwable primary) {
        long elapsed = System.nanoTime() - started;
        var diagnosis = List.of(new Comparison("Readiness condition", expected,
                actual + " · " + elapsed / 1_000_000 + " ms elapsed / " + timeout.toMillis() + " ms budget", false));
        emit(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, title, target, diagnosis, screenshot(primary), elapsed, primary), primary);
    }

    public void checkpoint(String title, String target, List<Comparison> comparisons, List<NetworkValidation> exchanges) {
        if (comparisons.isEmpty()) throw new IllegalArgumentException("A checkpoint requires explicit comparisons");
        long started = System.nanoTime();
        var all = java.util.stream.Stream.concat(comparisons.stream(), exchanges.stream().flatMap(row -> row.comparisons().stream()));
        var rejected = all.filter(row -> !row.passed()).findFirst()
                .map(row -> new AssertionError(row.name() + ": expected [" + row.expected() + "] but observed [" + row.actual() + "]")).orElse(null);
        emit(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, title, target, comparisons, screenshot(rejected),
                System.nanoTime() - started, rejected, exchanges), rejected);
        if (rejected != null) throw rejected;
    }

    public void expectNonBlank(String title, String actual) { validate(Comparison.nonBlank(title, actual), "observed text", System.nanoTime()); }

    public void expectText(String title, String css, String expected) {
        long started = System.nanoTime();
        String actual;
        try { actual = engine.text(css); }
        catch (RuntimeException | Error failure) { failure(title, css, started, failure); throw failure; }
        validate(Comparison.text(title, expected, actual), css, started);
    }

    public void expectPathPrefix(String title, String prefix) {
        long started = System.nanoTime();
        String expected = "path starts with " + prefix;
        String actual = await(title, "page URL", expected, () -> engine.currentUrl().getPath(), path -> path.startsWith(prefix));
        validate(new Comparison(title, expected, actual, actual.startsWith(prefix)), "page URL", started);
    }

    private <T> T action(String title, String target, Supplier<T> operation) {
        long started = System.nanoTime(); T value;
        try { value = operation.get(); }
        catch (RuntimeException | Error failure) { failure(title, target, started, failure); throw failure; }
        sink.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, title, target, List.of(), null, System.nanoTime()-started, null));
        return value;
    }

    private void validate(Comparison comparison, String target, long started) {
        AssertionError rejected = comparison.passed() ? null : new AssertionError(comparison.name()
                + ": expected [" + comparison.expected() + "] but observed [" + comparison.actual() + "]");
        byte[] screenshot = screenshot(rejected);
        emit(new UiAuditEvent(UiAuditEvent.Kind.VALIDATION, comparison.name(), target, List.of(comparison),
                screenshot, System.nanoTime()-started, rejected), rejected);
        if (rejected != null) throw rejected;
    }

    private void failure(String title, String target, long started, Throwable primary) {
        emit(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, title, target, List.of(), screenshot(primary),
                System.nanoTime()-started, primary), primary);
    }

    private byte[] screenshot(Throwable primary) {
        try { return sink.capture(engine::screenshot); }
        catch (RuntimeException | Error failure) {
            if (primary == null) throw failure;
            if (failure != primary) primary.addSuppressed(failure);
            return new byte[0];
        }
    }

    private void emit(UiAuditEvent event, Throwable primary) {
        try { sink.accept(event); }
        catch (RuntimeException | Error failure) {
            if (primary == null) throw failure;
            if (failure != primary) primary.addSuppressed(failure);
        }
    }
}
