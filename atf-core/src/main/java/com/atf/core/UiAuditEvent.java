package com.atf.core;

import java.util.List;
import java.util.Objects;

/** Completed mechanics and business comparisons retain separate meanings. */
public record UiAuditEvent(Kind kind, String title, String target, List<Comparison> comparisons,
                           byte[] screenshot, long elapsedNanos, Throwable failure) {
    public enum Kind { ACTION, VALIDATION, FAILURE }

    public UiAuditEvent {
        Objects.requireNonNull(kind); Objects.requireNonNull(title); Objects.requireNonNull(target);
        comparisons = List.copyOf(comparisons);
        screenshot = screenshot == null ? new byte[0] : screenshot.clone();
        if (elapsedNanos < 0) throw new IllegalArgumentException("Elapsed time cannot be negative");
        if (kind == Kind.ACTION && !comparisons.isEmpty()) throw new IllegalArgumentException("Actions cannot claim business comparisons");
        if (kind == Kind.VALIDATION && comparisons.isEmpty()) throw new IllegalArgumentException("Validation requires a comparison");
    }

    @Override public byte[] screenshot() { return screenshot.clone(); }
}
