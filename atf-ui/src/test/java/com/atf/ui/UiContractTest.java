package com.atf.ui;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.core.UiAuditEvent;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class UiContractTest {
    @Test public void validationCapturesOneObservationAndItsIndependentComparison() {
        var engine = new RecordingEngine(); var events = new ArrayList<UiAuditEvent>();
        new UiActions(engine, events::add, Duration.ofSeconds(1)).expectText("Status", "#state", "observed");
        Assertions.assertEquals(1, engine.reads); Assertions.assertEquals(1, events.size());
        Assertions.assertEquals("observed", events.getFirst().comparisons().getFirst().expected());
        Assertions.assertEquals("observed", events.getFirst().comparisons().getFirst().actual());
        Assertions.assertTrue(events.getFirst().comparisons().getFirst().passed());
    }

    @Test public void rejectedComparisonRetainsCaptureAndPublicationFailuresAsSuppressed() {
        var engine = new RecordingEngine(); engine.captureFailure = new IllegalStateException("capture failure");
        var publication = new IllegalArgumentException("publication failure"); var events = new ArrayList<UiAuditEvent>();
        var ui = new UiActions(engine, event -> { events.add(event); throw publication; }, Duration.ofSeconds(1));
        var failure = Assertions.assertThrows(AssertionError.class, () -> ui.expectText("Status", "#state", "required"));
        Assertions.assertEquals(1, engine.reads); Assertions.assertEquals(2, failure.getSuppressed().length);
        Assertions.assertSame(engine.captureFailure, failure.getSuppressed()[0]);
        Assertions.assertSame(publication, failure.getSuppressed()[1]);
        Assertions.assertSame(failure, events.getFirst().failure());
        Assertions.assertEquals("observed", events.getFirst().comparisons().getFirst().actual());
        Assertions.assertFalse(events.getFirst().comparisons().getFirst().passed());
    }

    @Test public void failedMechanicsDoNotEmitActionCompletionOrReplaceTheirCause() {
        var engine = new RecordingEngine(); engine.clickFailure = new IllegalStateException("click failure");
        var events = new ArrayList<UiAuditEvent>();
        var failure = Assertions.assertThrows(IllegalStateException.class, () -> new UiActions(engine, events::add, Duration.ofSeconds(1)).click("Click", "#button"));
        Assertions.assertSame(engine.clickFailure, failure);
        Assertions.assertEquals(UiAuditEvent.Kind.FAILURE, events.getFirst().kind());
        Assertions.assertTrue(events.stream().noneMatch(event -> event.kind() == UiAuditEvent.Kind.ACTION));
    }

    @Test public void expiredObservationKeepsItsSafeLastStateAndNeverClaimsSuccess() {
        var events = new ArrayList<UiAuditEvent>();
        var ui = new UiActions(new RecordingEngine(), events::add, Duration.ofMillis(20));
        var state = new com.atf.core.ElementState("private text", "private value", "private href", "", "", "",
                true, false, 1, 200, 30);
        var failure = Assertions.assertThrows(AssertionError.class, () -> ui.await("Order confirmation", "#order",
                "Visible confirmation with an invoice number", () -> state, observed -> false));
        Assertions.assertEquals(1, events.size());
        var event = events.getFirst();
        Assertions.assertEquals(UiAuditEvent.Kind.FAILURE, event.kind());
        Assertions.assertSame(failure, event.failure());
        Assertions.assertEquals("Order confirmation", event.title());
        var row = event.comparisons().getFirst();
        Assertions.assertEquals("Visible confirmation with an invoice number", row.expected());
        Assertions.assertTrue(row.actual().contains("matches=1, visible=true, enabled=false, text present=true"));
        Assertions.assertTrue(row.actual().contains(" ms elapsed / 20 ms budget"));
        Assertions.assertFalse(row.actual().contains("private"));
        Assertions.assertFalse(row.passed());
    }

    @Test public void observationAndConditionFailuresRetainTheirOwnCauseAndObservationBoundary() {
        var events = new ArrayList<UiAuditEvent>();
        var ui = new UiActions(new RecordingEngine(), events::add, Duration.ofSeconds(1));
        var cause = new IllegalStateException("interrupted by driver");
        Assertions.assertSame(cause, Assertions.assertThrows(IllegalStateException.class,
                () -> ui.await("Observe", "#target", () -> { throw cause; }, state -> false)));
        Assertions.assertSame(cause, Assertions.assertThrows(IllegalStateException.class,
                () -> ui.await("Evaluate", "#target", () -> List.of("private item"), state -> { throw cause; })));
        Assertions.assertEquals(2, events.size());
        Assertions.assertTrue(events.getFirst().comparisons().getFirst().actual().startsWith("no observation returned"));
        Assertions.assertTrue(events.getLast().comparisons().getFirst().actual().startsWith("observed entries=1"));
        Assertions.assertTrue(events.stream().allMatch(event -> event.kind() == UiAuditEvent.Kind.FAILURE && event.failure() == cause));
        var singleRead = new UiActions(new RecordingEngine(), events::add, Duration.ofNanos(1));
        Assertions.assertEquals("ready", singleRead.await("Observe", "#target", () -> "ready", "ready"::equals));
        Assertions.assertEquals(2, events.size());
    }

    @Test public void interruptedObservationPreservesTheInterruptAndNamesItsFailedStep() {
        var events = new ArrayList<UiAuditEvent>();
        var ui = new UiActions(new RecordingEngine(), events::add, Duration.ofSeconds(1));
        Thread.currentThread().interrupt();
        try {
            var failure = Assertions.assertThrows(IllegalStateException.class,
                    () -> ui.await("Observe", "#target", () -> false, Boolean.TRUE::equals));
            Assertions.assertInstanceOf(InterruptedException.class, failure.getCause());
            Assertions.assertSame(failure, events.getFirst().failure());
            Assertions.assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    @Test public void providerSelectionRejectsMissingAndDuplicateEnginesBeforeOpeningThem() {
        UiEngineProvider playwright = provider(Engine.PLAYWRIGHT), selenium = provider(Engine.SELENIUM);
        Assertions.assertSame(selenium, UiEngines.select(Engine.SELENIUM, List.of(playwright, selenium)));
        Assertions.assertThrows(IllegalStateException.class, () -> UiEngines.select(Engine.SELENIUM, List.of(playwright)));
        Assertions.assertThrows(IllegalStateException.class, () -> UiEngines.select(Engine.PLAYWRIGHT, List.of(playwright, playwright)));
    }

    private static UiEngineProvider provider(Engine engine) {
        return new UiEngineProvider() {
            @Override public Engine engine() { return engine; }

            @Override public UiEngine open(RunConfiguration configuration) { throw new AssertionError("Selection cannot acquire a browser"); }
        };
    }

    private static final class RecordingEngine implements UiEngine {
        int reads;
        RuntimeException captureFailure, clickFailure;
        @Override public void navigate(URI url) { }

        @Override public void click(String css) { if (clickFailure != null) throw clickFailure; }

        @Override public void fill(String css, String value) { }

        @Override public String text(String css) { reads++; return "observed"; }

        @Override public URI currentUrl() { return URI.create("https://example.invalid/product/1"); }

        @Override public byte[] screenshot() { if (captureFailure != null) throw captureFailure; return new byte[0]; }

        @Override public String description() { return "Recording component port"; }

        @Override public void close() { }
    }
}
