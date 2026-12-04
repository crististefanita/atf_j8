package com.atf.api;

import com.fasterxml.jackson.databind.JsonNode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeoutException;
import javax.net.ssl.SSLContext;

import static java.nio.charset.StandardCharsets.UTF_8;
import static java.util.concurrent.TimeUnit.NANOSECONDS;

/** Explicit single-attempt service calls; browser observations remain a separate evidence source. */
public final class ApiClient {
    private final URI origin;
    private final Duration timeout;
    private final HttpClient client;

    public ApiClient(URI origin, Duration timeout) {
        this(origin, timeout, null);
    }

    ApiClient(URI origin, Duration timeout, SSLContext tls) {
        if (origin.getHost() == null || origin.getUserInfo() != null || !"https".equals(origin.getScheme())
                || timeout.isZero() || timeout.isNegative()) throw new IllegalArgumentException("API client requires an HTTPS origin and a positive timeout");
        this.origin = origin; this.timeout = timeout;
        var builder = HttpClient.newBuilder().connectTimeout(timeout).followRedirects(HttpClient.Redirect.NEVER);
        if (tls != null) builder.sslContext(tls);
        this.client = builder.build();
    }

    public Result post(String path, JsonNode body) {
        if (!path.startsWith("/") || path.startsWith("//") || path.contains("#") || path.contains("\\"))
            throw new IllegalArgumentException("API operation must use a relative absolute path");
        var request = HttpRequest.newBuilder(origin.resolve(path)).header("Content-Type", "application/json")
                .header("Accept", "application/json").POST(HttpRequest.BodyPublishers.ofString(body.toString())).build();
        if (Thread.currentThread().isInterrupted()) throw interruptedOperation(new InterruptedException());
        long budget = NANOSECONDS.convert(timeout);
        long started = System.nanoTime();
        var exchange = client.sendAsync(request, headers -> new BoundedBody());
        try {
            var response = exchange.get(budget - (System.nanoTime() - started), NANOSECONDS);
            if (System.nanoTime() - started >= budget) throw new TimeoutException();
            return new Result(response.statusCode(), JsonEvidence.read(new String(response.body(), UTF_8)));
        } catch (TimeoutException expired) {
            exchange.cancel(true);
            var failure = new HttpTimeoutException("API response did not complete within the configured deadline");
            failure.initCause(expired);
            throw uncertainOutcome(failure);
        } catch (InterruptedException interrupted) {
            exchange.cancel(true);
            Thread.currentThread().interrupt();
            throw interruptedOperation(interrupted);
        } catch (ExecutionException failed) {
            if (failed.getCause() instanceof ResponseTooLarge exceeded) throw exceeded;
            throw uncertainOutcome(failed.getCause());
        }
    }

    private static IllegalStateException uncertainOutcome(Throwable cause) {
        return new IllegalStateException("API operation failed; outcome is uncertain and it will not be replayed", cause);
    }

    private static IllegalStateException interruptedOperation(InterruptedException cause) {
        return new IllegalStateException("API operation interrupted; it will not be replayed", cause);
    }

    /** Admits actual body bytes before the JDK's full-body subscriber buffers them. */
    private static final class BoundedBody implements HttpResponse.BodySubscriber<byte[]> {
        private final HttpResponse.BodySubscriber<byte[]> body = HttpResponse.BodySubscribers.ofByteArray();
        private Flow.Subscription subscription;
        private int remaining = JsonEvidence.MAX_BYTES;

        @Override
        public CompletionStage<byte[]> getBody() {
            return body.getBody();
        }

        @Override
        public void onSubscribe(Flow.Subscription value) {
            subscription = value;
            body.onSubscribe(value);
        }

        @Override
        public void onNext(List<ByteBuffer> buffers) {
            if (remaining < 0) return;
            for (var buffer : buffers) {
                remaining -= buffer.remaining();
                if (remaining < 0) {
                    body.onError(new ResponseTooLarge());
                    subscription.cancel();
                    return;
                }
            }
            body.onNext(buffers);
        }

        @Override
        public void onError(Throwable failure) {
            if (remaining >= 0) body.onError(failure);
        }

        @Override
        public void onComplete() {
            if (remaining >= 0) body.onComplete();
        }
    }

    private static final class ResponseTooLarge extends IllegalStateException {
        ResponseTooLarge() { super("API response exceeded the declared budget"); }
    }

    public record Result(int status, JsonNode body) {
        @Override public String toString() { return "API result HTTP " + status + " [body withheld]"; }
    }
}
