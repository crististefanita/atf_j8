package com.atf.ui;

import java.net.URI;
import com.atf.core.ElementState;
import com.atf.core.NetworkExchange;
import java.util.List;

/** Browser-neutral mechanics. Implementations do not decide business acceptance. */
public interface UiEngine extends AutoCloseable {
    void navigate(URI url);

    void click(String css);

    void fill(String css, String value);

    String text(String css);

    URI currentUrl();

    byte[] screenshot();

    String description();

    default void select(String css, String label) { throw new UnsupportedOperationException("Select is unavailable"); }

    default ElementState observe(String css) { throw new UnsupportedOperationException("DOM observation is unavailable"); }

    default void captureTraffic(URI origin) { throw new UnsupportedOperationException("Passive traffic capture is unavailable"); }

    default long trafficMarker() { throw new UnsupportedOperationException("Passive traffic capture is unavailable"); }

    default List<NetworkExchange> trafficSince(long marker) { throw new UnsupportedOperationException("Passive traffic capture is unavailable"); }

    @Override void close();
}
