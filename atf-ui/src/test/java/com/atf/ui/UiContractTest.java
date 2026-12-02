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
