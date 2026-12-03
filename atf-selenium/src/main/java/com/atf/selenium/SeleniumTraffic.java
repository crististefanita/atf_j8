package com.atf.selenium;

import com.atf.api.JsonEvidence;
import com.atf.api.PassiveTraffic;
import com.atf.api.TrafficJournal;
import com.atf.core.NetworkExchange;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Supplier;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.logging.LogType;

/** Observes Chrome's real network events; it does not replay browser requests. */
final class SeleniumTraffic {
    private final TrafficJournal journal;
    private final PassiveTraffic capture;
    private final Supplier<List<String>> messages;

    SeleniumTraffic(ChromeDriver driver, URI origin) {
        this(origin, driver::executeCdpCommand, () -> driver.manage().logs().get(LogType.PERFORMANCE).getAll()
                .stream().map(org.openqa.selenium.logging.LogEntry::getMessage).toList());
    }

    SeleniumTraffic(URI origin, BiFunction<String,Map<String,Object>,Map<String,Object>> protocol, Supplier<List<String>> messages) {
        journal = new TrafficJournal(origin, 128);
        this.messages = java.util.Objects.requireNonNull(messages);
        capture = new PassiveTraffic(journal, id -> {
            var response = protocol.apply("Network.getResponseBody", Map.of("requestId", id));
            if (response == null || !(response.get("body") instanceof String body))
                throw new IllegalStateException("Original response body is absent");
            return new PassiveTraffic.Body(body, Boolean.TRUE.equals(response.get("base64Encoded")));
        });
        protocol.apply("Network.enable", Map.of("maxTotalBufferSize", 8_388_608,
                "maxResourceBufferSize", 262_144, "maxPostDataSize", 262_144, "enableDurableMessages", true));
        messages.get();
    }

    long marker() { drain(); return journal.marker(); }

    List<NetworkExchange> since(long marker) { drain(); return journal.since(marker); }

    List<TrafficJournal.Diagnostic> diagnosticsSince(long marker) { return journal.diagnosticsSince(marker); }

    private void drain() {
        for (String entry : messages.get()) {
            var message = JsonEvidence.read(entry).path("message");
            capture.accept(message.path("method").asText(), message.path("params"));
        }
        capture.flush();
    }
}
