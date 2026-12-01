package com.atf.playwright;

import com.atf.api.JsonEvidence;
import com.atf.api.TrafficJournal;
import com.microsoft.playwright.CDPSession;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

/** Durable passive response buffers survive navigation without replaying authentication. */
final class PlaywrightTraffic {
    private final CDPSession session;
    private final CDPSession.SendOptions budget;
    private final TrafficJournal journal;
    private final Map<String,TrafficJournal.Pending> pending = new HashMap<>();
    private final Map<String,Integer> statuses = new HashMap<>();
    private final Map<String,String> types = new HashMap<>();
    private final Map<String,Double> starts = new HashMap<>();

    PlaywrightTraffic(CDPSession session, TrafficJournal journal, CDPSession.SendOptions budget) {
        if (budget == null || budget.timeout == null || budget.timeout <= 0) throw new IllegalArgumentException("Passive capture requires a finite positive protocol timeout");
        this.budget = budget;
        this.session = session; this.journal = journal;
        for (String event : java.util.List.of("Network.requestWillBeSent", "Network.responseReceived", "Network.loadingFinished", "Network.loadingFailed"))
            session.on(event, params -> accept(event, params));
        var options = new JsonObject(); options.addProperty("maxTotalBufferSize", 8_388_608);
        options.addProperty("maxResourceBufferSize", 262_144); options.addProperty("enableDurableMessages", true);
        options.addProperty("maxPostDataSize", 262_144);
        session.send("Network.enable", options, budget);
    }

    private void accept(String event, JsonObject parameters) {
        var params = JsonEvidence.read(parameters.toString()); String id = params.path("requestId").asText();
        if (event.equals("Network.requestWillBeSent")) {
            var request = params.path("request");
            var captured = journal.request(request.path("method").asText(), request.path("url").asText(), request.path("postData").asText());
            if (captured != null) { pending.put(id, captured); starts.put(id, params.path("timestamp").asDouble()); }
            if (pending.size() > 256) throw new IllegalStateException("Pending traffic capture exceeds its budget");
        } else if (event.equals("Network.responseReceived") && pending.containsKey(id)) {
            statuses.put(id, params.path("response").path("status").asInt());
            types.put(id, params.path("response").path("mimeType").asText());
        } else if (event.equals("Network.loadingFinished")) finish(id, params.path("timestamp").asDouble());
        else if (event.equals("Network.loadingFailed")) { pending.remove(id); statuses.remove(id); types.remove(id); starts.remove(id); }
    }

    private void finish(String id, double ended) {
        var request = pending.remove(id); Integer status = statuses.remove(id);
        String contentType = types.remove(id); Double started = starts.remove(id);
        if (request == null || status == null) return;
        String body;
        try {
            var arguments = new JsonObject(); arguments.addProperty("requestId", id);
            var response = session.send("Network.getResponseBody", arguments, budget);
            body = response.get("body").getAsString();
            if (response.has("base64Encoded") && response.get("base64Encoded").getAsBoolean())
                body = new String(java.util.Base64.getDecoder().decode(body), java.nio.charset.StandardCharsets.UTF_8);
        } catch (RuntimeException unavailable) { body = "{\"capture\":\"unavailable\",\"reason\":\"original-response-not-readable\"}"; }
        journal.complete(request, status, body, contentType == null ? "" : contentType,
                started == null ? 0 : (long)(Math.max(0, ended - started) * 1_000_000_000));
    }

    void detach() { session.detach(); }
}
