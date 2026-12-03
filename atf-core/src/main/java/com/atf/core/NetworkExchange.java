package com.atf.core;

import java.net.URI;
import java.util.Objects;

/** Immutable, sanitized observation of one actual browser request and response. */
public record NetworkExchange(long sequence, String method, URI url, int status,
                              String requestJson, String responseJson, String contentType, long elapsedNanos) {
    public NetworkExchange {
        Objects.requireNonNull(method); Objects.requireNonNull(url);
        Objects.requireNonNull(requestJson); Objects.requireNonNull(responseJson);
        Objects.requireNonNull(contentType);
        if (sequence < 1 || status < 100 || status > 599 || elapsedNanos < 0)
            throw new IllegalArgumentException("Invalid captured network observation");
        if (url.getHost() == null || url.getUserInfo() != null || url.getFragment() != null)
            throw new IllegalArgumentException("Evidence URL must have a host without credentials or fragment");
    }

    public boolean responseCaptured() { return !responseJson.contains("\"capture\":\"unavailable\""); }

    public boolean requestCaptured() { return !requestJson.contains("\"capture\":\"unavailable\""); }
}
