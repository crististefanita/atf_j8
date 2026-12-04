package com.atf.api;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpsConfigurator;
import com.sun.net.httpserver.HttpsServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyStore;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import javax.net.ssl.KeyManagerFactory;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Real HTTPS exchanges on loopback exercise the client transport and body subscriber. */
final class ApiClientTest {
    private static final String ROUTE = "/once";
    private static final int BODY_LIMIT = 262_144;
    private static final Duration DEADLINE = Duration.ofSeconds(15);
    private static final Duration BOUNDARY_DEADLINE = Duration.ofSeconds(35);
    private static final Duration BACKSTOP = Duration.ofSeconds(50);
    private static final Duration OPEN_BODY_LIMIT = Duration.ofSeconds(60);
    private static SSLContext serverTls;
    private static SSLContext clientTls;

    @BeforeAll
    static void trustOnlyTheLoopbackCertificate(@TempDir Path temp) throws Exception {
        var store = temp.resolve("loopback.p12");
        var log = temp.resolve("keytool.log");
        var password = "loopback-fixture";
        var keytool = Path.of(System.getProperty("java.home"), "bin", "keytool");
        if (!Files.isRegularFile(keytool)) keytool = keytool.resolveSibling("keytool.exe");
        var process = new ProcessBuilder(keytool.toString(), "-genkeypair", "-noprompt", "-alias", "loopback",
                "-keyalg", "RSA", "-keysize", "2048", "-dname", "CN=localhost", "-ext", "SAN=IP:127.0.0.1",
                "-validity", "2", "-storetype", "PKCS12", "-keystore", store.toString(), "-storepass", password)
                .redirectErrorStream(true).redirectOutput(log.toFile()).start();
        try {
            assertTrue(process.waitFor(30, TimeUnit.SECONDS), "Local certificate generation timed out");
            assertEquals(0, process.exitValue(), () -> "Unable to generate the loopback certificate: " + log);
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }

        var credentials = KeyStore.getInstance("PKCS12");
        try (var input = Files.newInputStream(store)) { credentials.load(input, password.toCharArray()); }
        var keys = KeyManagerFactory.getInstance(KeyManagerFactory.getDefaultAlgorithm());
        keys.init(credentials, password.toCharArray());
        serverTls = SSLContext.getInstance("TLS");
        serverTls.init(keys.getKeyManagers(), null, null);

        var trusted = KeyStore.getInstance("PKCS12");
        trusted.load(null, null);
        trusted.setCertificateEntry("loopback", credentials.getCertificate("loopback"));
        var trust = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        trust.init(trusted);
        clientTls = SSLContext.getInstance("TLS");
        clientTls.init(null, trust.getTrustManagers(), null);
    }

    @Test
    void stalledChunkedBodyExpiresAfterHeadersWithoutRepeatingPost() throws IOException {
        try (var endpoint = new LoopbackEndpoint((exchange, control) -> {
            control.startBody(exchange, new byte[]{'{'});
            control.waitForClose(OPEN_BODY_LIMIT);
        })) {
            var failure = assertThrows(IllegalStateException.class, () -> post(endpoint, DEADLINE));
            assertTimeoutAfterHeaders(endpoint, failure);
        }
    }

    @Test
    void responseHeadersAndBodyConsumeTheSameDeadline() throws IOException {
        try (var endpoint = new LoopbackEndpoint((exchange, control) -> {
            if (control.waitForClose(Duration.ofSeconds(6))) return;
            control.startBody(exchange, new byte[]{'{'});
            if (!control.waitForClose(Duration.ofSeconds(12))) exchange.getResponseBody().write('}');
        })) {
            var failure = assertThrows(IllegalStateException.class, () -> post(endpoint, DEADLINE));
            assertTimeoutAfterHeaders(endpoint, failure);
        }
    }

    @Test
    void exactUtf8ByteLimitSucceedsWithOnePost() throws IOException {
        var value = "\u00e9".repeat((BODY_LIMIT - 2) / 2);
        var body = quoted(value);
        assertEquals(BODY_LIMIT, body.length);
        try (var endpoint = new LoopbackEndpoint((exchange, control) -> control.startBody(exchange, body))) {
            var result = post(endpoint, BOUNDARY_DEADLINE);
            assertEquals(200, result.status());
            assertEquals(value, result.body().textValue());
            endpoint.assertSinglePost();
        }
    }

    @Test
    void oneExtraUtf8ByteIsRejectedBeforeChunkedBodyCloses() throws IOException {
        var body = quoted("\u00e9".repeat((BODY_LIMIT - 2) / 2) + "x");
        assertEquals(BODY_LIMIT + 1, body.length);
        try (var endpoint = new LoopbackEndpoint((exchange, control) -> {
            try { control.startBody(exchange, body); }
            finally { control.waitForClose(OPEN_BODY_LIMIT); }
        })) {
            var failure = assertThrows(IllegalStateException.class, () -> post(endpoint, BOUNDARY_DEADLINE));
            assertEquals("API response exceeded the declared budget", failure.getMessage(),
                    () -> "Unexpected cause at the streamed byte limit: " + failure.getCause());
            endpoint.assertSinglePost();
        }
    }

    private static byte[] quoted(String value) {
        return ('"' + value + '"').getBytes(StandardCharsets.UTF_8);
    }

    private static ApiClient.Result post(LoopbackEndpoint endpoint, Duration timeout) {
        var client = new ApiClient(endpoint.origin(), timeout, clientTls);
        return assertTimeoutPreemptively(BACKSTOP,
                () -> client.post(ROUTE, JsonEvidence.object().put("check", "single")));
    }

    private static void assertTimeoutAfterHeaders(LoopbackEndpoint endpoint, IllegalStateException failure) {
        assertEquals(0, endpoint.bodyStarted.getCount(), "The server must flush body bytes before timeout");
        assertInstanceOf(HttpTimeoutException.class, failure.getCause());
        assertTrue(failure.getMessage().contains("will not be replayed"));
        endpoint.assertSinglePost();
    }

    private static final class LoopbackEndpoint implements AutoCloseable {
        private final CountDownLatch bodyStarted = new CountDownLatch(1);
        private final CountDownLatch close = new CountDownLatch(1);
        private final AtomicInteger postCount = new AtomicInteger();
        private final HttpsServer server;
        private final ExecutorService requests;
        private volatile Request observed;

        private LoopbackEndpoint(Reply reply) throws IOException {
            server = HttpsServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            requests = Executors.newVirtualThreadPerTaskExecutor();
            server.setHttpsConfigurator(new HttpsConfigurator(serverTls));
            server.setExecutor(requests);
            server.createContext("/", exchange -> serve(exchange, reply));
            server.start();
        }

        private void serve(HttpExchange exchange, Reply reply) throws IOException {
            try (exchange) {
                postCount.incrementAndGet();
                var json = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
                observed = new Request(exchange.getRequestMethod(), exchange.getRequestURI().getPath(), json);
                reply.send(exchange, this);
            }
        }

        private URI origin() {
            return URI.create("https://127.0.0.1:" + server.getAddress().getPort());
        }

        private void startBody(HttpExchange exchange, byte[] bytes) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            exchange.sendResponseHeaders(200, 0);
            var output = exchange.getResponseBody();
            output.write(bytes);
            output.flush();
            bodyStarted.countDown();
        }

        private boolean waitForClose(Duration maximum) throws IOException {
            try { return close.await(maximum.toMillis(), TimeUnit.MILLISECONDS); }
            catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new IOException("Loopback exchange interrupted during cleanup", interrupted);
            }
        }

        private void assertSinglePost() {
            assertEquals(1, postCount.get(), "An HTTP operation must send exactly one request");
            assertEquals(new Request("POST", ROUTE, "{\"check\":\"single\"}"), observed);
        }

        @Override public void close() {
            close.countDown();
            server.stop(0);
            requests.shutdownNow();
        }
    }

    @FunctionalInterface
    private interface Reply {
        void send(HttpExchange exchange, LoopbackEndpoint control) throws IOException;
    }

    private record Request(String method, String path, String json) { }
}
