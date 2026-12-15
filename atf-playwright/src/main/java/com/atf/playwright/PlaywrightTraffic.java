package com.atf.playwright;

import com.atf.api.ChromiumNetwork;
import com.atf.api.JsonEvidence;
import com.atf.api.PassiveTraffic;
import com.atf.api.TrafficJournal;
import com.atf.core.Closeables;
import com.atf.core.NetworkExchange;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.microsoft.playwright.CDPSession;
import java.util.List;

/** Owns the page CDP session and preserves original response bodies across navigation. */
final class PlaywrightTraffic implements AutoCloseable {
    private final CDPSession session;
    private final CDPSession.SendOptions budget;
    private final TrafficJournal journal;
    private final PassiveTraffic capture;

    PlaywrightTraffic(CDPSession session, TrafficJournal journal, CDPSession.SendOptions budget) {
        if (budget == null || budget.timeout == null || !Double.isFinite(budget.timeout) || budget.timeout <= 0) {
            throw new IllegalArgumentException("Passive capture requires a finite positive protocol timeout");
        }
        this.session = session;
        this.budget = budget;
        this.journal = journal;
        capture = new PassiveTraffic(journal, this::readBody);
        try {
            subscribe();
            var options = JsonParser.parseString(JsonEvidence.write(ChromiumNetwork.durableOptions())).getAsJsonObject();
            session.send(ChromiumNetwork.ENABLE, options, budget);
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, session::detach);
            throw failure;
        }
    }

    private void subscribe() {
        for (var event : ChromiumNetwork.Event.values()) {
            session.on(event.protocolName(), params -> capture.acceptEvent(event, JsonEvidence.read(params.toString())));
        }
    }

    private PassiveTraffic.Body readBody(String id) {
        var arguments = new JsonObject();
        arguments.addProperty(ChromiumNetwork.REQUEST_ID, id);
        var response = session.send(ChromiumNetwork.READ_BODY, arguments, budget);
        var body = response == null ? null : response.get(ChromiumNetwork.BODY);
        if (body == null || !body.isJsonPrimitive() || !body.getAsJsonPrimitive().isString()) {
            throw new IllegalStateException("Original response body is absent");
        }
        var encoded = response.get(ChromiumNetwork.BASE64_ENCODED);
        return new PassiveTraffic.Body(body.getAsString(), encoded != null && encoded.getAsBoolean());
    }

    void flush() { capture.flush(); }

    long marker() { return journal.marker(); }

    List<NetworkExchange> since(long marker) { return journal.since(marker); }

    List<TrafficJournal.Diagnostic> diagnosticsSince(long marker) { return journal.diagnosticsSince(marker); }

    @Override public void close() { session.detach(); }
}
