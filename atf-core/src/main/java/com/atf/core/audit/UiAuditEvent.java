package com.atf.core.audit;

import com.atf.core.Comparison;
import com.atf.core.NetworkValidation;
import java.util.List;
import java.util.Objects;

/** Completed mechanics and business comparisons retain separate meanings. */
public record UiAuditEvent(Kind kind, String title, String target, List<Comparison> comparisons,
                           byte[] screenshot, long elapsedNanos, Throwable failure, List<NetworkValidation> exchanges) {
    public enum Kind { ACTION, VALIDATION, FAILURE }

    public UiAuditEvent {
        Objects.requireNonNull(kind); Objects.requireNonNull(title); Objects.requireNonNull(target);
        comparisons = List.copyOf(comparisons);
        exchanges = List.copyOf(exchanges);
        screenshot = screenshot == null ? new byte[0] : screenshot.clone();
        if (elapsedNanos < 0) throw new IllegalArgumentException("Elapsed time cannot be negative");
        if (kind == Kind.ACTION && (!comparisons.isEmpty() || !exchanges.isEmpty())) throw new IllegalArgumentException("Actions cannot claim business comparisons");
        if (kind == Kind.VALIDATION && comparisons.isEmpty()) throw new IllegalArgumentException("Validation requires a comparison");
        if (kind == Kind.FAILURE && failure == null) throw new IllegalArgumentException("Failure evidence requires its original cause");
    }

    public UiAuditEvent(Kind kind, String title, String target, List<Comparison> comparisons,
                        byte[] screenshot, long elapsedNanos, Throwable failure) {
        this(kind, title, target, comparisons, screenshot, elapsedNanos, failure, List.of());
    }

    @Override public byte[] screenshot() { return screenshot.clone(); }
}
