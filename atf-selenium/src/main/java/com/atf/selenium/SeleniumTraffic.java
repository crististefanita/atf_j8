package com.atf.selenium;

import com.atf.api.ChromiumNetwork;
import com.atf.api.JsonEvidence;
import com.atf.api.PassiveTraffic;
import com.atf.api.TrafficJournal;
import com.atf.core.Closeables;
import com.atf.core.NetworkExchange;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.logging.LogEntry;
import org.openqa.selenium.logging.LogType;

/** Settles real Chrome network events read from the driver's performance log. */
final class SeleniumTraffic {
    @FunctionalInterface
    interface Protocol {
        Map<String, Object> send(String command, Map<String, Object> arguments);
    }

    private final TrafficJournal journal;
    private final PassiveTraffic capture;
    private final Supplier<List<String>> messages;

    SeleniumTraffic(ChromeDriver driver, URI origin) {
        this(origin, driver::executeCdpCommand, () -> driver.manage().logs().get(LogType.PERFORMANCE).getAll()
                .stream().map(LogEntry::getMessage).toList());
    }

    SeleniumTraffic(URI origin, Protocol protocol, Supplier<List<String>> messages) {
        journal = new TrafficJournal(origin, ChromiumNetwork.CAPTURE_HISTORY_LIMIT);
        this.messages = Objects.requireNonNull(messages);
        capture = new PassiveTraffic(journal, id -> readBody(protocol, id));
        protocol.send(ChromiumNetwork.ENABLE, ChromiumNetwork.durableOptions());
        try {
            messages.get(); // Discard entries recorded before capture was acquired.
        } catch (RuntimeException | Error failure) {
            Closeables.suppress(failure, () -> protocol.send(ChromiumNetwork.DISABLE, Map.of()));
            throw failure;
        }
    }

    private static PassiveTraffic.Body readBody(Protocol protocol, String id) {
        var response = protocol.send(ChromiumNetwork.READ_BODY, Map.of(ChromiumNetwork.REQUEST_ID, id));
        if (response == null || !(response.get(ChromiumNetwork.BODY) instanceof String body)) {
            throw new IllegalStateException("Original response body is absent");
        }
        return new PassiveTraffic.Body(body, Boolean.TRUE.equals(response.get(ChromiumNetwork.BASE64_ENCODED)));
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
