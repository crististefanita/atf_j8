package com.atf.ui;

import com.atf.core.Comparison;
import com.atf.core.audit.UiAuditEvent;
import com.atf.core.audit.UiAuditSink;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import com.atf.core.NetworkValidation;
import java.net.URI;
import java.time.Duration;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Observes once per comparison; reporting failure cannot turn a failed assertion into PASS. */
public final class UiActions {
    private final UiEngine engine;
    private final UiAuditSink sink;
    private final Duration timeout;
    private final ReentrantLock browserCall = new ReentrantLock();
    private final Object browserState = new Object();
    private final ThreadLocal<ObservationRead<?>> observationScope = new ThreadLocal<>();
    private volatile boolean retired;
    private int browserAccesses;
    private boolean releaseRequested;
    private boolean releaseDeferred;
    private Throwable retirementCause;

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

    public ElementState observe(String css) { return browser(() -> engine.observe(css)); }

    public URI currentUrl() { return browser(engine::currentUrl); }

    public void captureTraffic(URI origin) {
        requireOutsideObservation();
        browser(() -> { engine.captureTraffic(origin); return null; });
    }

    public long trafficMarker() { return browser(engine::trafficMarker); }

    public List<NetworkExchange> trafficSince(long marker) { return browser(() -> engine.trafficSince(marker)); }

    public List<com.atf.api.TrafficJournal.Diagnostic> trafficDiagnosticsSince(long marker) {
        return browser(() -> engine.trafficDiagnosticsSince(marker));
    }

    public <T> T await(String title, String target, Supplier<T> observation, Predicate<T> ready) {
        return await(title, target, "readiness condition is satisfied", observation, ready);
    }

    /** Poll an observation that uses the read methods of this invocation. */
    public <T> T await(String title, String target, String expected, Supplier<T> observation, Predicate<T> ready) {
        Objects.requireNonNull(expected, "Readiness expectation");
        Objects.requireNonNull(observation, "Observation");
        Objects.requireNonNull(ready, "Readiness condition");
        requireOutsideObservation();
        requireBrowser();
        long started = System.nanoTime();
        long budget = timeout.toNanos();
        String actual = "no observation returned";
        ObservationRead<T> read = null;
        try {
            if (Thread.interrupted()) throw new InterruptedException();
            while (remaining(started, budget) > 0) {
                read = new ObservationRead<>(observation, ready, started, budget);
                boolean accepted = read.completeWithin(remaining(started, budget));
                if (remaining(started, budget) <= 0) break;
                actual = observationSummary(read.value);
                if (accepted) return read.value;
                read = null;
                long remaining = remaining(started, budget);
                if (remaining > 0) TimeUnit.NANOSECONDS.sleep(Math.min(remaining, TimeUnit.MILLISECONDS.toNanos(50)));
            }
        } catch (TimeoutException | ObservationDeadline expired) {
            throw reportDeadline(title, target, expected, actual, started, read);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            var failure = new IllegalStateException("Observation interrupted", interrupted);
            boolean activeRead = stopObservation(read, failure);
            observationFailed(title, target, expected, actual, started, failure, !retired, activeRead);
            throw failure;
        } catch (RuntimeException | Error failure) {
            if (read != null && read.observed && remaining(started, budget) > 0) actual = observationSummary(read.value);
            observationFailed(title, target, expected, actual, started, failure, true, false);
            throw failure;
        }
        throw reportDeadline(title, target, expected, actual, started, read);
    }

    private static long remaining(long started, long budget) { return budget - (System.nanoTime() - started); }

    private AssertionError reportDeadline(String title, String target, String expected, String actual, long started,
                                          ObservationRead<?> read) {
        var failure = new AssertionError(title + ": required observation exceeded the configured budget");
        boolean activeRead = stopObservation(read, failure);
        observationFailed(title, target, expected, actual, started, failure, false, activeRead);
        return failure;
    }

    private boolean stopObservation(ObservationRead<?> read, Throwable failure) {
        if (read == null) return false;
        boolean active;
        synchronized (browserState) {
            read.cancelled = true;
            active = browserAccesses > 0;
            if (active) {
                retirementCause = failure;
                retired = true;
            }
        }
        if (!active && !read.result.isDone()) read.worker.interrupt();
        return active;
    }

    private static String observationSummary(Object observed) {
        if (observed instanceof ElementState state) return "matches=" + state.count() + ", visible=" + state.visible()
                + ", enabled=" + state.enabled() + ", text present=" + (state.text() != null && !state.text().isBlank());
        if (observed instanceof Boolean state) return "condition=" + state;
        if (observed instanceof List<?> rows) return "observed entries=" + rows.size();
        return observed == null ? "observation returned no value" : "observation returned a value";
    }

    private void observationFailed(String title, String target, String expected, String actual, long started, Throwable primary,
                                   boolean capture, boolean activeRead) {
        long elapsed = System.nanoTime() - started;
        var diagnosis = List.of(new Comparison("Readiness condition", expected,
                actual + " · " + elapsed / 1_000_000 + " ms elapsed / " + timeout.toMillis() + " ms budget"
                        + (activeRead ? " · browser release waits for the active read" : ""), false));
        emit(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, title, target, diagnosis,
                capture ? screenshot(primary) : null, elapsed, primary), primary);
    }

    public void checkpoint(String title, String target, List<Comparison> comparisons, List<NetworkValidation> exchanges) {
        requireOutsideObservation();
        requireBrowser();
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
        requireOutsideObservation();
        requireBrowser();
        long started = System.nanoTime();
        String actual;
        try { actual = browser(() -> engine.text(css)); }
        catch (RuntimeException | Error failure) { failure(title, css, started, failure); throw failure; }
        validate(Comparison.text(title, expected, actual), css, started);
    }

    public void expectPathPrefix(String title, String prefix) {
        long started = System.nanoTime();
        String expected = "path starts with " + prefix;
        String actual = await(title, "page URL", expected, () -> browser(engine::currentUrl).getPath(), path -> path.startsWith(prefix));
        validate(new Comparison(title, expected, actual, actual.startsWith(prefix)), "page URL", started);
    }

    private <T> T action(String title, String target, Supplier<T> operation) {
        requireOutsideObservation();
        requireBrowser();
        long started = System.nanoTime(); T value;
        try { value = browser(operation); }
        catch (RuntimeException | Error failure) { failure(title, target, started, failure); throw failure; }
        sink.accept(new UiAuditEvent(UiAuditEvent.Kind.ACTION, title, target, List.of(), null, System.nanoTime()-started, null));
        return value;
    }

    private void validate(Comparison comparison, String target, long started) {
        requireOutsideObservation();
        requireBrowser();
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
        try { return sink.capture(() -> browser(engine::screenshot)); }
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

    public boolean browserAvailable() { return !retired; }

    /** Return false when the active SDK read owns a deferred close. */
    public boolean releaseBrowser() {
        requireOutsideObservation();
        synchronized (browserState) {
            if (releaseRequested) throw new IllegalStateException("The UI browser release was already requested");
            releaseRequested = true;
            retired = true;
            if (browserAccesses > 0) {
                releaseDeferred = true;
                return false;
            }
        }
        browserCall.lock();
        try {
            engine.close();
            return true;
        } finally { browserCall.unlock(); }
    }

    private void requireBrowser() {
        var read = observationScope.get();
        if (read != null && !read.available()) throw new ObservationDeadline();
        if (retired) throw new IllegalStateException("This UI invocation no longer owns an available browser");
    }

    private void requireOutsideObservation() {
        if (observationScope.get() != null)
            throw new IllegalStateException("A readiness observation may only read browser state");
    }

    private <T> T browser(Supplier<T> operation) {
        requireBrowser();
        browserCall.lock();
        try {
            synchronized (browserState) {
                requireBrowser();
                browserAccesses++;
            }
            try { return operation.get(); }
            finally {
                boolean close;
                synchronized (browserState) { close = --browserAccesses == 0 && releaseDeferred; }
                if (close) closeDeferred();
            }
        } finally { browserCall.unlock(); }
    }

    private void closeDeferred() {
        try { engine.close(); }
        catch (RuntimeException | Error failure) {
            if (retirementCause != null && failure != retirementCause) retirementCause.addSuppressed(failure);
        }
    }

    private static final class ObservationDeadline extends IllegalStateException {
        private ObservationDeadline() { super("The readiness observation no longer has time left"); }
    }

    private final class ObservationRead<T> {
        private final CompletableFuture<Boolean> result = new CompletableFuture<>();
        private final Thread worker;
        private final long started;
        private final long budget;
        private volatile boolean cancelled;
        private T value;
        private boolean observed;

        private ObservationRead(Supplier<T> observation, Predicate<T> ready, long started, long budget) {
            this.started = started;
            this.budget = budget;
            worker = Thread.ofVirtual().start(() -> {
                observationScope.set(this);
                try {
                    if (!available()) { result.complete(false); return; }
                    value = observation.get();
                    observed = true;
                    result.complete(available() && ready.test(value));
                } catch (RuntimeException | Error failure) {
                    result.completeExceptionally(available() ? failure : new ObservationDeadline());
                }
                finally { observationScope.remove(); }
            });
        }

        private boolean available() { return !cancelled && remaining(started, budget) > 0; }

        private boolean completeWithin(long nanos) throws InterruptedException, TimeoutException {
            try { return result.get(Math.max(0, nanos), TimeUnit.NANOSECONDS); }
            catch (ExecutionException failed) {
                if (failed.getCause() instanceof RuntimeException failure) throw failure;
                throw (Error) failed.getCause();
            }
        }
    }
}
