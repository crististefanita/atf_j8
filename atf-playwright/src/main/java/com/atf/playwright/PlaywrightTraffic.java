package com.atf.playwright;

import com.atf.api.JsonEvidence;
import com.atf.api.PassiveTraffic;
import com.atf.api.TrafficJournal;
import com.microsoft.playwright.CDPSession;
import com.google.gson.JsonObject;

/** Durable passive response buffers survive navigation without replaying authentication. */
final class PlaywrightTraffic {
    private final CDPSession session;
    private final CDPSession.SendOptions budget;
    private final PassiveTraffic capture;

    PlaywrightTraffic(CDPSession session, TrafficJournal journal, CDPSession.SendOptions budget) {
        if (budget == null || budget.timeout == null || !Double.isFinite(budget.timeout) || budget.timeout <= 0)
            throw new IllegalArgumentException("Passive capture requires a finite positive protocol timeout");
        this.budget = budget;
        this.session = session;
        capture = new PassiveTraffic(journal, id -> {
            var arguments = new JsonObject(); arguments.addProperty("requestId", id);
            var response = session.send("Network.getResponseBody", arguments, budget);
            if (response == null || !response.has("body") || !response.get("body").isJsonPrimitive()
                    || !response.get("body").getAsJsonPrimitive().isString())
                throw new IllegalStateException("Original response body is absent");
            return new PassiveTraffic.Body(response.get("body").getAsString(),
                    response.has("base64Encoded") && response.get("base64Encoded").getAsBoolean());
        });
        for (String event : java.util.List.of("Network.requestWillBeSent", "Network.responseReceived", "Network.loadingFinished", "Network.loadingFailed"))
            session.on(event, params -> capture.accept(event, JsonEvidence.read(params.toString())));
        var options = new JsonObject(); options.addProperty("maxTotalBufferSize", 8_388_608);
        options.addProperty("maxResourceBufferSize", 262_144); options.addProperty("enableDurableMessages", true);
        options.addProperty("maxPostDataSize", 262_144);
        session.send("Network.enable", options, budget);
    }

    void flush() { capture.flush(); }

    void detach() { session.detach(); }
}
