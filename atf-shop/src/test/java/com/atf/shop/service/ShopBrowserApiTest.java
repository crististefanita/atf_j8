package com.atf.shop.service;

import com.atf.api.TrafficJournal;
import com.atf.core.NetworkExchange;
import com.atf.core.UiAuditEvent;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ShopBrowserApiTest {
    private static final Duration WAIT_BUDGET = Duration.ofSeconds(1);

    @Test public void successfulApiWaitDoesNotQueryOrPublishUnrelatedDiagnostics() {
        var fixture = new Fixture();
        fixture.rows = List.of(new NetworkExchange(2, "POST", URI.create("https://api.example.test/invoices"), 201, "{}", "{}", "application/json", 1));
        Assertions.assertSame(fixture.rows.getFirst(), new ShopBrowserApi(fixture.actions(Duration.ofSeconds(2)), true)
                .singleMutation(0, row -> ShopBrowserApi.route(row, "POST", "/invoices"), "order"));
        Assertions.assertEquals(0, fixture.diagnosticQueries);
        Assertions.assertTrue(fixture.events.isEmpty());
    }

    @Test public void uiOnlyFailedWaitNeverQueriesCaptureDiagnostics() {
        var fixture = new Fixture();
        Assertions.assertThrows(AssertionError.class, () -> new ShopBrowserApi(fixture.actions(WAIT_BUDGET))
                .await(0, row -> false, "UI-only settlement"));
        Assertions.assertEquals(0, fixture.diagnosticQueries);
        Assertions.assertEquals(1, fixture.events.size());
        Assertions.assertEquals(UiAuditEvent.Kind.FAILURE, fixture.events.getFirst().kind());
    }

    @Test public void failedApiWaitKeepsItsPrimaryFailureAndAddsOnlySafeSourceCodes() {
        var fixture = new Fixture();
        var failure = Assertions.assertThrows(AssertionError.class, () -> new ShopBrowserApi(fixture.actions(WAIT_BUDGET), true)
                .await(0, row -> false, "invoice"));
        Assertions.assertSame(failure, fixture.events.getFirst().failure());
        Assertions.assertEquals(1, fixture.diagnosticQueries);
        Assertions.assertTrue(failure.getSuppressed()[0].getMessage().contains("POST/network-loading-failed"));
        Assertions.assertFalse(failure.getSuppressed()[0].toString().contains("https://"));
    }

    @Test public void diagnosticLookupFailureCannotMaskTheWaitOrExposeProtocolDetails() {
        var fixture = new Fixture();
        fixture.diagnosticFailure = true;
        var failure = Assertions.assertThrows(AssertionError.class, () -> new ShopBrowserApi(fixture.actions(WAIT_BUDGET), true)
                .await(0, row -> false, "invoice"));
        Assertions.assertSame(failure, fixture.events.getFirst().failure());
        Assertions.assertEquals("Passive capture source diagnostics unavailable", failure.getSuppressed()[0].getMessage());
        Assertions.assertNull(failure.getSuppressed()[0].getCause());
        Assertions.assertFalse(failure.getSuppressed()[0].toString().contains("private"));
    }

    private static final class Fixture {
        private final ArrayList<UiAuditEvent> events = new ArrayList<>();
        private List<NetworkExchange> rows = List.of();
        private int diagnosticQueries;
        private boolean diagnosticFailure;

        private UiActions actions(Duration budget) {
            var engine = (UiEngine)Proxy.newProxyInstance(UiEngine.class.getClassLoader(), new Class<?>[]{UiEngine.class}, (proxy, method, args) -> {
                if (method.getName().equals("trafficSince")) {
                    return rows;
                }
                if (method.getName().equals("trafficDiagnosticsSince")) {
                    diagnosticQueries++;
                    if (diagnosticFailure) {
                        throw new IllegalStateException("private token and https://private.invalid");
                    }
                    return List.of(new TrafficJournal.Diagnostic(1, "POST", "network-loading-failed"));
                }
                if (method.getName().equals("screenshot")) {
                    return new byte[]{1};
                }
                throw new AssertionError("No UI action or request replay is allowed during a traffic observation: " + method.getName());
            });
            return new UiActions(engine, events::add, budget);
        }
    }
}
