package com.atf.api;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.ByteBuffer;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;

/** Shared passive CDP settlement; the only protocol read retrieves an original body. */
public final class PassiveTraffic {
    private static final int MAX_PENDING = 256;
    private static final int MAX_OBSERVATIONS = 2;
    private static final String LOADING_FAILED = "network-loading-failed";
    private final TrafficJournal journal;
    private final BodyReader reader;
    private final LinkedHashMap<String,Capture> pending = new LinkedHashMap<>();

    public PassiveTraffic(TrafficJournal journal, BodyReader reader) {
        this.journal = Objects.requireNonNull(journal);
        this.reader = Objects.requireNonNull(reader);
    }

    public void accept(String protocolEvent, JsonNode params) {
        var event = ChromiumNetwork.Event.fromProtocolName(protocolEvent);
        if (event != null) acceptEvent(event, params);
    }

    public synchronized void acceptEvent(ChromiumNetwork.Event event, JsonNode params) {
        String id = params.path(ChromiumNetwork.REQUEST_ID).asText();
        if (id.isBlank()) return;
        switch (event) {
            case REQUEST_STARTED -> trackRequest(id, params);
            case RESPONSE_RECEIVED -> recordResponse(id, params.path("response"));
            case LOAD_FINISHED -> finishRequest(id, params.path("timestamp").asDouble());
            case LOAD_FAILED -> failRequest(id, params.path("timestamp"));
        }
    }

    private void trackRequest(String id, JsonNode params) {
        var previous = pending.remove(id);
        if (previous != null) journal.failed(previous.request, "request-id-reused-before-completion");
        var request = params.path("request");
        String body = request.path("hasPostData").asBoolean() && !request.hasNonNull("postData")
                ? "{\"capture\":\"unavailable\",\"reason\":\"original-request-not-readable\"}"
                : request.path("postData").asText();
        var observed = journal.request(request.path("method").asText(), request.path("url").asText(), body);
        if (observed == null) return;
        if (pending.size() >= MAX_PENDING) {
            journal.failed(observed, "pending-capture-overflow");
            throw new IllegalStateException("Pending traffic capture exceeds its budget");
        }
        pending.put(id, new Capture(observed, params.path("timestamp").asDouble()));
    }

    private void recordResponse(String id, JsonNode response) {
        var capture = pending.get(id);
        if (capture == null) return;
        capture.status = response.path("status").asInt();
        capture.contentType = response.path("mimeType").asText();
    }

    private void finishRequest(String id, double timestamp) {
        var capture = pending.get(id);
        if (capture != null) capture.ended = timestamp;
    }

    private void failRequest(String id, JsonNode timestamp) {
        var capture = pending.remove(id);
        if (capture == null) return;
        if (timestamp.isNumber()) capture.ended = timestamp.asDouble();
        if (capture.validStatus()) unavailable(capture, LOADING_FAILED);
        else journal.failed(capture.request, LOADING_FAILED);
    }

    /** One read per observation, with one later retry of that read. */
    public synchronized void flush() {
        for (var entry : List.copyOf(pending.entrySet())) {
            settle(entry.getKey(), entry.getValue());
        }
    }

    private void settle(String id, Capture capture) {
        if (pending.get(id) != capture || capture.ended == null) return;
        if (!capture.validStatus()) {
            if (++capture.metadataObservations >= MAX_OBSERVATIONS) {
                pending.remove(id);
                journal.failed(capture.request, "response-metadata-unavailable");
            }
            return;
        }
        capture.bodyReads++;
        String body;
        try {
            body = reader.read(id).decoded();
        } catch (RuntimeException unavailable) {
            if (pending.get(id) == capture && capture.bodyReads >= MAX_OBSERVATIONS) {
                pending.remove(id);
                unavailable(capture, "original-response-not-readable");
            }
            return;
        }
        // A protocol read can dispatch another event and change ownership of the request ID.
        if (pending.get(id) != capture) return;
        pending.remove(id);
        journal.complete(capture.request, capture.status, body, capture.contentType, capture.elapsed());
    }

    private void unavailable(Capture capture, String reason) {
        journal.complete(capture.request, capture.status, "{\"capture\":\"unavailable\",\"reason\":\"" + reason + "\"}",
                capture.contentType, capture.elapsed());
    }

    @FunctionalInterface
    public interface BodyReader {
        Body read(String requestId);
    }

    public record Body(String text, boolean base64Encoded) {
        public Body { Objects.requireNonNull(text); }

        String decoded() {
            if (!base64Encoded) return text;
            try {
                return StandardCharsets.UTF_8.newDecoder().onMalformedInput(CodingErrorAction.REPORT)
                        .onUnmappableCharacter(CodingErrorAction.REPORT).decode(ByteBuffer.wrap(Base64.getDecoder().decode(text))).toString();
            } catch (java.nio.charset.CharacterCodingException invalid) {
                throw new IllegalArgumentException("Original response is not UTF-8", invalid);
            }
        }
    }

    private static final class Capture {
        private final TrafficJournal.Pending request;
        private final double started;
        private Integer status;
        private String contentType = "";
        private Double ended;
        private int metadataObservations;
        private int bodyReads;

        private Capture(TrafficJournal.Pending request, double started) { this.request = request; this.started = started; }

        private boolean validStatus() { return status != null && status >= 100 && status <= 599; }

        private long elapsed() {
            return ended == null || !Double.isFinite(ended) || !Double.isFinite(started) ? 0
                    : (long)(Math.max(0, ended - started) * 1_000_000_000);
        }
    }
}
