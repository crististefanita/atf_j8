package com.atf.selenium;

import com.atf.api.JsonEvidence;
import com.atf.api.TrafficJournal;
import com.atf.core.NetworkExchange;
import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.logging.LogType;

/** Observes Chrome's real network events; it does not replay browser requests. */
final class SeleniumTraffic {
    private final ChromeDriver driver;
    private final TrafficJournal journal;
    private final Map<String,TrafficJournal.Pending> pending = new HashMap<>();
    private final Map<String,Integer> statuses = new HashMap<>();
    private final Map<String,String> types = new HashMap<>();
    private final Map<String,Double> starts = new HashMap<>();

    SeleniumTraffic(ChromeDriver driver, URI origin) {
        this.driver = driver; this.journal = new TrafficJournal(origin, 128);
        driver.executeCdpCommand("Network.enable", Map.of("maxTotalBufferSize", 8_388_608,
                "maxResourceBufferSize", 262_144, "maxPostDataSize", 262_144, "enableDurableMessages", true));
        driver.manage().logs().get(LogType.PERFORMANCE);
    }

    long marker() { drain(); return journal.marker(); }

    List<NetworkExchange> since(long marker) { drain(); return journal.since(marker); }

    private void drain() {
        for (var entry : driver.manage().logs().get(LogType.PERFORMANCE)) {
            var message = JsonEvidence.read(entry.getMessage()).path("message");
            String method = message.path("method").asText(); var params = message.path("params");
            String id = params.path("requestId").asText();
            if (method.equals("Network.requestWillBeSent")) {
                var request = params.path("request");
                var captured = journal.request(request.path("method").asText(), request.path("url").asText(), request.path("postData").asText());
                if (captured != null) { pending.put(id, captured); starts.put(id, params.path("timestamp").asDouble()); }
                if (pending.size() > 256) throw new IllegalStateException("Pending traffic capture exceeds its budget");
            } else if (method.equals("Network.responseReceived") && pending.containsKey(id)) {
                statuses.put(id, params.path("response").path("status").asInt());
                types.put(id, params.path("response").path("mimeType").asText());
            } else if (method.equals("Network.loadingFinished")) finish(id, params.path("timestamp").asDouble());
            else if (method.equals("Network.loadingFailed")) { pending.remove(id); statuses.remove(id); starts.remove(id); types.remove(id); }
        }
    }

    private void finish(String id, double ended) {
        var request = pending.remove(id); Integer status = statuses.remove(id);
        Double started = starts.remove(id); String contentType = types.remove(id);
        if (request == null || status == null) return;
        String body;
        try {
            var response = driver.executeCdpCommand("Network.getResponseBody", Map.of("requestId", id));
            body = String.valueOf(response.get("body"));
            if (Boolean.TRUE.equals(response.get("base64Encoded")))
                body = new String(java.util.Base64.getDecoder().decode(body), java.nio.charset.StandardCharsets.UTF_8);
        } catch (RuntimeException unavailable) { body = "{\"capture\":\"unavailable\"}"; }
        journal.complete(request, status, body, contentType == null ? "" : contentType,
                started == null ? 0 : (long)(Math.max(0, ended - started) * 1_000_000_000));
    }
}
