package com.atf.api;

import com.atf.core.NetworkExchange;
import java.net.URI;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

/** Bounded passive traffic journal; it never sends or retries a request. */
public final class TrafficJournal {
    private final URI origin;
    private final int limit;
    private final Object captureOwner = new Object();
    private final TreeMap<Long,NetworkExchange> completed = new TreeMap<>();
    private final TreeMap<Long,Failure> failures = new TreeMap<>();
    private long sequence;
    private long discarded;
    private long discardedDiagnostics;

    public TrafficJournal(URI origin, int limit) {
        this.origin = Objects.requireNonNull(origin);
        if (origin.getHost() == null || origin.getUserInfo() != null || origin.getRawQuery() != null
                || origin.getFragment() != null || origin.getScheme() == null
                || !List.of("http", "https").contains(origin.getScheme().toLowerCase(java.util.Locale.ROOT)) || limit < 1 || limit > 1024)
            throw new IllegalArgumentException("Capture requires a bounded HTTP(S) origin");
        this.limit = limit;
    }

    public synchronized Pending request(String method, String url, String body) {
        URI target;
        try { target = URI.create(url); } catch (IllegalArgumentException | NullPointerException invalid) { return null; }
        if (method == null || !method.matches("[A-Za-z]{1,32}") || !sameOrigin(target) || target.getFragment() != null || method.equalsIgnoreCase("OPTIONS")) return null;
        String query = target.getRawQuery() == null ? "" : java.util.Arrays.stream(target.getRawQuery().split("&"))
                .map(part -> {
                    String[] pair = part.split("=", 2);
                    String name = java.net.URLDecoder.decode(pair[0], java.nio.charset.StandardCharsets.UTF_8);
                    return JsonEvidence.privateName(name) ? pair[0] + "=%5Bredacted%5D" : part;
                }).collect(java.util.stream.Collectors.joining("&"));
        URI publicRoute = URI.create(target.getScheme() + "://" + target.getRawAuthority() + target.getRawPath() + (query.isEmpty() ? "" : "?" + query));
        return new Pending(captureOwner, ++sequence, method.toUpperCase(java.util.Locale.ROOT), publicRoute,
                JsonEvidence.sanitized(body), System.nanoTime());
    }

    public synchronized void complete(Pending pending, int status, String body) {
        complete(pending, status, body, "", Math.max(0, System.nanoTime() - (pending == null ? System.nanoTime() : pending.started())));
    }

    public synchronized void complete(Pending pending, int status, String body, String contentType, long elapsedNanos) {
        if (pending == null) return;
        requireOpen(pending);
        completed.put(pending.sequence(), new NetworkExchange(pending.sequence(), pending.method(), pending.url(), status,
                pending.requestJson(), JsonEvidence.sanitized(body), contentType, elapsedNanos));
        pending.settled = true;
        trim();
    }

    public synchronized void failed(Pending pending, String reason) {
        if (pending == null) return;
        if (reason == null || !reason.matches("[a-z][a-z0-9-]{0,80}"))
            throw new IllegalArgumentException("Use a stable capture diagnostic code");
        requireOpen(pending);
        failures.put(pending.sequence(), new Failure(pending, reason));
        pending.settled = true;
        while (failures.size() > limit) discardedDiagnostics = Math.max(discardedDiagnostics, failures.pollFirstEntry().getKey());
    }

    public synchronized long marker() { return sequence; }

    public synchronized List<NetworkExchange> since(long marker) {
        if (marker < 0 || marker > sequence || marker < discarded) throw new IllegalStateException("Traffic window was invalidated by capture overflow or an invalid marker");
        return List.copyOf(completed.tailMap(marker, false).values());
    }

    public synchronized List<Diagnostic> diagnosticsSince(long marker) {
        if (marker < 0 || marker > sequence) throw new IllegalStateException("Invalid traffic diagnostic marker");
        var result = new java.util.ArrayList<Diagnostic>();
        if (marker < discardedDiagnostics) result.add(new Diagnostic(discardedDiagnostics, "CAPTURE", "diagnostic-history-truncated"));
        failures.tailMap(marker, false).values().forEach(row -> result.add(new Diagnostic(row.pending().sequence(), row.pending().method(), row.reason())));
        return List.copyOf(result);
    }

    private void trim() {
        while (completed.size() > limit) discarded = Math.max(discarded, completed.pollFirstEntry().getKey());
    }

    private void requireOpen(Pending pending) {
        if (pending.owner != captureOwner) throw new IllegalArgumentException("Traffic observation belongs to another journal");
        if (pending.settled) throw new IllegalStateException("A terminal traffic observation cannot be replaced");
    }

    private boolean sameOrigin(URI target) {
        return target.getUserInfo() == null && origin.getScheme().equalsIgnoreCase(target.getScheme())
                && origin.getHost().equalsIgnoreCase(target.getHost()) && port(origin) == port(target);
    }

    private static int port(URI uri) { return uri.getPort() < 0 ? ("https".equalsIgnoreCase(uri.getScheme()) ? 443 : 80) : uri.getPort(); }

    /** A request observation issued and settled by a single journal. */
    public static final class Pending {
        private final Object owner;
        private final long sequence;
        private final String method;
        private final URI url;
        private final String requestJson;
        private final long started;
        private boolean settled;

        private Pending(Object owner, long sequence, String method, URI url, String requestJson, long started) {
            this.owner = owner;
            this.sequence = sequence;
            this.method = method;
            this.url = url;
            this.requestJson = requestJson;
            this.started = started;
        }

        public long sequence() { return sequence; }

        public String method() { return method; }

        public URI url() { return url; }

        public String requestJson() { return requestJson; }

        public long started() { return started; }
    }


    public record Diagnostic(long sequence, String method, String reason) {
        public Diagnostic {
            if (sequence < 1 || method == null || !method.matches("[A-Z]{1,32}") || reason == null || !reason.matches("[a-z][a-z0-9-]{0,80}"))
                throw new IllegalArgumentException("Capture diagnostics require bounded non-sensitive codes");
        }
    }

    private record Failure(Pending pending, String reason) { }
}
