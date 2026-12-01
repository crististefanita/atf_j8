package com.atf.core;

/** One browser-neutral DOM observation; application code decides its meaning. */
public record ElementState(String text, String value, String href, String selectedText, String display,
                           String visibility, boolean visible, boolean enabled, int count, double width, double height) {
    public static ElementState absent() { return new ElementState("", "", "", "", "", "", false, false, 0, 0, 0); }
}
