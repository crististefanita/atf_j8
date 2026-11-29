package com.atf.ui;

import java.net.URI;

/** Browser-neutral mechanics. Implementations do not decide business acceptance. */
public interface UiEngine extends AutoCloseable {
    void navigate(URI url);
    void click(String css);
    void fill(String css, String value);
    String text(String css);
    URI currentUrl();
    byte[] screenshot();
    String description();
    @Override void close();
}
