package com.atf.shop.service;

import com.atf.core.NetworkExchange;
import com.atf.ui.UiActions;
import java.util.List;
import java.util.function.Predicate;

/** Route matching is exact at mutation boundaries and fenced by request-start sequence. */
public final class ShopBrowserApi {
    private final UiActions ui;

    public ShopBrowserApi(UiActions ui) { this.ui = ui; }

    public NetworkExchange await(long after, Predicate<NetworkExchange> matching, String description) {
        List<NetworkExchange> values = ui.await("Browser API · " + description, "captured API traffic", () -> ui.trafficSince(after),
                rows -> rows.stream().anyMatch(matching));
        return values.stream().filter(matching).reduce((first, last) -> last).orElseThrow();
    }

    public NetworkExchange singleMutation(long after, Predicate<NetworkExchange> matching, String description) {
        NetworkExchange value = await(after, matching, description);
        long count = ui.trafficSince(after).stream().filter(matching).count();
        if (count != 1) throw new AssertionError(description + ": expected one observed mutation, found " + count + "; the action is not replayed");
        return value;
    }

    public static boolean route(NetworkExchange exchange, String method, String path) {
        return exchange.method().equals(method) && exchange.url().getPath().equals(path);
    }
}
