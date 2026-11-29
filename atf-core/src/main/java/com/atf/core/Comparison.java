package com.atf.core;

import java.util.Objects;

/** One caller-owned business comparison, with full expected and observed values. */
public record Comparison(String name, String expected, String actual, boolean passed) {
    public Comparison { Objects.requireNonNull(name); Objects.requireNonNull(expected); Objects.requireNonNull(actual); }

    public static Comparison text(String name, String expected, String actual) {
        return new Comparison(name, String.valueOf(expected), String.valueOf(actual), Objects.equals(expected, actual));
    }

    public static Comparison nonBlank(String name, String actual) {
        return new Comparison(name, "nonblank text", String.valueOf(actual), actual != null && !actual.isBlank());
    }
}
