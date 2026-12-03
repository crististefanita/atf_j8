package com.atf.shop.service;

import com.atf.core.NetworkExchange;
import com.atf.ui.UiActions;
import java.util.List;
import java.util.function.Predicate;

/** Route matching is exact at mutation boundaries and fenced by request-start sequence. */
public final class ShopBrowserApi {
    private final UiActions ui;
    private final boolean includeCaptureDiagnostics;

    public ShopBrowserApi(UiActions ui) { this(ui, false); }

    public ShopBrowserApi(UiActions ui, boolean includeCaptureDiagnostics) {
        this.ui = ui;
        this.includeCaptureDiagnostics = includeCaptureDiagnostics;
    }

    public NetworkExchange await(long after, Predicate<NetworkExchange> matching, String description) {
        try {
            List<NetworkExchange> values = ui.await("Browser API · " + description, "captured API traffic", () -> ui.trafficSince(after),
                    rows -> rows.stream().anyMatch(matching));
            return values.stream().filter(matching).reduce((first, last) -> last).orElseThrow();
        } catch (AssertionError failedWait) {
            if (includeCaptureDiagnostics) {
                captureDiagnostics(after, failedWait);
            }
            throw failedWait;
        }
    }

    private void captureDiagnostics(long after, AssertionError failedWait) {
        try {
            var diagnostics = ui.trafficDiagnosticsSince(after);
            if (!diagnostics.isEmpty()) {
                failedWait.addSuppressed(new IllegalStateException("Passive capture source diagnostics: "
                        + diagnostics.stream().map(row -> row.method() + "/" + row.reason()).distinct().limit(8)
                        .collect(java.util.stream.Collectors.joining(", "))));
            }
        } catch (RuntimeException | AssertionError unavailable) {
            failedWait.addSuppressed(new IllegalStateException("Passive capture source diagnostics unavailable"));
        }
    }

    public NetworkExchange singleMutation(long after, Predicate<NetworkExchange> matching, String description) {
        NetworkExchange value = await(after, matching, description);
        long count = ui.trafficSince(after).stream().filter(matching).count();
        if (count != 1) {
            throw new AssertionError(description + ": expected one observed mutation, found " + count + "; the action is not replayed");
        }
        return value;
    }

    public static boolean route(NetworkExchange exchange, String method, String path) {
        return exchange.method().equals(method) && exchange.url().getPath().equals(path);
    }
}
