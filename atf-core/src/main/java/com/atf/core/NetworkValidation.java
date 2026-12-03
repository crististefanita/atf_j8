package com.atf.core;

import java.util.List;
import java.util.Objects;

/** A consumer's comparisons belong to the exact observed exchange, never a sibling request. */
public record NetworkValidation(NetworkExchange exchange, List<Comparison> comparisons) {
    public NetworkValidation {
        Objects.requireNonNull(exchange); comparisons = List.copyOf(comparisons);
        if (comparisons.isEmpty()) throw new IllegalArgumentException("An API validation requires explicit comparisons");
        if (!exchange.responseCaptured()) comparisons = java.util.stream.Stream.concat(comparisons.stream(), java.util.stream.Stream.of(
                new Comparison("API response capture", "complete original response body", "unavailable; original request was not replayed", false))).toList();
        if (!exchange.requestCaptured()) comparisons = java.util.stream.Stream.concat(comparisons.stream(), java.util.stream.Stream.of(
                new Comparison("API request capture", "complete original request body", "unavailable; original request was not replayed", false))).toList();
    }

    public boolean passed() { return exchange.responseCaptured() && exchange.requestCaptured() && comparisons.stream().allMatch(Comparison::passed); }
}
