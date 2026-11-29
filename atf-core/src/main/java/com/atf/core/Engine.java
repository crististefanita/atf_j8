package com.atf.core;

import java.util.Locale;

public enum Engine {
    PLAYWRIGHT, SELENIUM;

    public static Engine parse(String value) {
        try { return valueOf(value.strip().toUpperCase(Locale.ROOT)); }
        catch (RuntimeException failure) {
            throw new IllegalArgumentException("ui.engine must be playwright or selenium: " + value, failure);
        }
    }

    public String id() { return name().toLowerCase(Locale.ROOT); }
}
