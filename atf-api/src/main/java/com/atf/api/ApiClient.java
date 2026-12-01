package com.atf.api;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Explicit single-attempt service calls; browser observations remain a separate evidence source. */
public final class ApiClient {
    private final URI origin;
    private final Duration timeout;
    private final HttpClient client;

    public ApiClient(URI origin, Duration timeout) {
        if (origin.getHost() == null || origin.getUserInfo() != null || !"https".equals(origin.getScheme())
                || timeout.isZero() || timeout.isNegative()) throw new IllegalArgumentException("API client requires an HTTPS origin and a positive timeout");
        this.origin = origin; this.timeout = timeout;
        this.client = HttpClient.newBuilder().connectTimeout(timeout).followRedirects(HttpClient.Redirect.NEVER).build();
    }

    public Result post(String path, JsonNode body) {
        if (!path.startsWith("/") || path.startsWith("//") || path.contains("#") || path.contains("\\"))
            throw new IllegalArgumentException("API operation must use a relative absolute path");
        var request = HttpRequest.newBuilder(origin.resolve(path)).timeout(timeout).header("Content-Type", "application/json")
                .header("Accept", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        try {
            var response = client.send(request, HttpResponse.BodyHandlers.ofInputStream());
            try (var input = response.body()) {
                byte[] bytes = input.readNBytes(262_145);
                if (bytes.length > 262_144) throw new IllegalStateException("API response exceeded the declared budget");
                return new Result(response.statusCode(), JsonEvidence.read(new String(bytes, java.nio.charset.StandardCharsets.UTF_8)));
            }
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt(); throw new IllegalStateException("API operation interrupted; it will not be replayed", interrupted);
        } catch (java.io.IOException failed) { throw new IllegalStateException("API operation failed; outcome is uncertain and it will not be replayed", failed); }
    }

    public record Result(int status, JsonNode body) {
        @Override public String toString() { return "API result HTTP " + status + " [body withheld]"; }
    }
}
