package com.atf.api;

import com.atf.core.NetworkExchange;
import java.net.URI;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;

/** Bounded passive traffic journal; it never sends or retries a request. */
public final class TrafficJournal {
    private final URI origin;
    private final int limit;
    private final ArrayDeque<NetworkExchange> completed = new ArrayDeque<>();
    private long sequence;
    private long discarded;

    public TrafficJournal(URI origin, int limit) {
        this.origin = Objects.requireNonNull(origin);
        if (origin.getHost() == null || origin.getUserInfo() != null || origin.getRawQuery() != null
                || !List.of("http", "https").contains(origin.getScheme()) || limit < 1 || limit > 1024)
            throw new IllegalArgumentException("Capture requires a bounded HTTP(S) origin");
        this.limit = limit;
    }

    public synchronized Pending request(String method, String url, String body) {
        URI target;
        try { target = URI.create(url); } catch (IllegalArgumentException invalid) { return null; }
        if (!sameOrigin(target) || method.equalsIgnoreCase("OPTIONS")) return null;
        String query = target.getRawQuery() == null ? "" : java.util.Arrays.stream(target.getRawQuery().split("&"))
                .map(part -> {
                    String[] pair = part.split("=", 2);
                    String name = java.net.URLDecoder.decode(pair[0], java.nio.charset.StandardCharsets.UTF_8);
                    return JsonEvidence.privateName(name) ? pair[0] + "=%5Bredacted%5D" : part;
                }).collect(java.util.stream.Collectors.joining("&"));
        URI publicRoute = URI.create(target.getScheme() + "://" + target.getRawAuthority() + target.getRawPath() + (query.isEmpty() ? "" : "?" + query));
        return new Pending(++sequence, method.toUpperCase(java.util.Locale.ROOT), publicRoute,
                JsonEvidence.sanitized(body), System.nanoTime());
    }

    public synchronized void complete(Pending pending, int status, String body) {
        complete(pending, status, body, "", Math.max(0, System.nanoTime() - (pending == null ? System.nanoTime() : pending.started())));
    }

    public synchronized void complete(Pending pending, int status, String body, String contentType, long elapsedNanos) {
        if (pending == null) return;
        if (completed.size() == limit) discarded = Math.max(discarded, completed.removeFirst().sequence());
        completed.add(new NetworkExchange(pending.sequence(), pending.method(), pending.url(), status,
                pending.requestJson(), JsonEvidence.sanitized(body), contentType, elapsedNanos));
    }

    public synchronized long marker() { return sequence; }

    public synchronized List<NetworkExchange> since(long marker) {
        if (marker < 0 || marker < discarded) throw new IllegalStateException("Traffic window was invalidated by capture overflow");
        return completed.stream().filter(exchange -> exchange.sequence() > marker).toList();
    }

    private boolean sameOrigin(URI target) {
        return target.getUserInfo() == null && origin.getScheme().equalsIgnoreCase(target.getScheme())
                && origin.getHost().equalsIgnoreCase(target.getHost()) && port(origin) == port(target);
    }

    private static int port(URI uri) { return uri.getPort() < 0 ? ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80) : uri.getPort(); }

    public record Pending(long sequence, String method, URI url, String requestJson, long started) { }
}
