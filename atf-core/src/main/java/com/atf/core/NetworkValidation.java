package com.atf.core;

import java.util.List;
import java.util.Objects;

/** A consumer's comparisons belong to the exact observed exchange, never a sibling request. */
public record NetworkValidation(NetworkExchange exchange, List<Comparison> comparisons) {
    public NetworkValidation {
        Objects.requireNonNull(exchange); comparisons = List.copyOf(comparisons);
        if (comparisons.isEmpty()) throw new IllegalArgumentException("An API validation requires explicit comparisons");
    }

    public boolean passed() { return comparisons.stream().allMatch(Comparison::passed); }
}
