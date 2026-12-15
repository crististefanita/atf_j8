package com.atf.api;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/** Shared Chromium wire names and capture limits, independent of either browser SDK. */
public final class ChromiumNetwork {
    public static final String ENABLE = "Network.enable";
    public static final String DISABLE = "Network.disable";
    public static final String READ_BODY = "Network.getResponseBody";
    public static final String REQUEST_ID = "requestId";
    public static final String BODY = "body";
    public static final String BASE64_ENCODED = "base64Encoded";
    public static final int CAPTURE_HISTORY_LIMIT = 128;

    private static final int TOTAL_BUFFER_BYTES = 8 * 1024 * 1024;
    private static final int RESOURCE_BUFFER_BYTES = 256 * 1024;
    private static final Map<String, Object> DURABLE_OPTIONS = Map.of(
            "maxTotalBufferSize", TOTAL_BUFFER_BYTES,
            "maxResourceBufferSize", RESOURCE_BUFFER_BYTES,
            "maxPostDataSize", RESOURCE_BUFFER_BYTES,
            "enableDurableMessages", true);

    private ChromiumNetwork() { }

    public static Map<String, Object> durableOptions() {
        return DURABLE_OPTIONS;
    }

    public enum Event {
        REQUEST_STARTED("Network.requestWillBeSent"),
        RESPONSE_RECEIVED("Network.responseReceived"),
        LOAD_FINISHED("Network.loadingFinished"),
        LOAD_FAILED("Network.loadingFailed");

        private static final Map<String, Event> BY_PROTOCOL_NAME = Arrays.stream(values())
                .collect(Collectors.toUnmodifiableMap(Event::protocolName, Function.identity()));

        private final String protocolName;

        Event(String protocolName) {
            this.protocolName = protocolName;
        }

        public String protocolName() {
            return protocolName;
        }

        static Event fromProtocolName(String name) {
            return BY_PROTOCOL_NAME.get(name);
        }
    }
}
