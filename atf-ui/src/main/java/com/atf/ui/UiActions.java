package com.atf.ui;

import com.atf.core.Comparison;
import com.atf.core.UiAuditEvent;
import com.atf.core.UiAuditSink;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;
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

    public void expectNonBlank(String title, String actual) { validate(Comparison.nonBlank(title, actual), "observed text", System.nanoTime()); }
    public void expectText(String title, String css, String expected) {
        long started = System.nanoTime();
        String actual;
        try { actual = engine.text(css); }
        catch (RuntimeException | Error failure) { failure(title, css, started, failure); throw failure; }
        validate(Comparison.text(title, expected, actual), css, started);
    }

    public void expectPathPrefix(String title, String prefix) {
        long started = System.nanoTime(), budget = timeout.toNanos();
        String actual;
        do {
            actual = engine.currentUrl().getPath();
            if (actual.startsWith(prefix)) break;
            long remaining = budget - (System.nanoTime() - started);
            if (remaining <= 0) break;
            try { TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(50))); }
            catch (InterruptedException failure) { Thread.currentThread().interrupt(); throw new IllegalStateException("Interrupted while observing page navigation", failure); }
        } while (true);
        validate(new Comparison(title, "path starts with " + prefix, actual, actual.startsWith(prefix)), "page URL", started);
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
