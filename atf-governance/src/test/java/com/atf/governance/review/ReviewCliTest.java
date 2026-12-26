package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class ReviewCliTest {
    @TempDir Path allocation;

    @Test public void actualJvmKeepsExactUnicodeCitationsUnderLegacyAndUtf8OutputCharsets() throws Exception {
        Path root = Files.createDirectories(allocation.resolve("project space"));
        Path source = root.resolve("docs/Understanding-\u0218.md");
        Files.createDirectories(source.getParent());
        Files.writeString(source, "# Project evidence\n\nCaf\u00e9 \u0218tefan: decisions \u2192 observations \u2014 \u03a9.\n");
        Files.write(root.resolve("docs/Invalid.md"), new byte[]{(byte) 0xC3, 0x28});
        String excerpt = String.join("\n", Files.readAllLines(source));
        for (String encoding : List.of("windows-1252", "US-ASCII", "UTF-8")) {
            var probe = invoke(encoding, CharsetProbe.class.getName());
            Assertions.assertEquals(0, probe.exit());
            String expectedProbe = Charset.forName(encoding).name() + '|' + encoding + "|\u00e9\u2192" + System.lineSeparator();
            Assertions.assertArrayEquals(expectedProbe.getBytes(Charset.forName(encoding)), probe.output(),
                    "RAG-CLI-PRECONDITION: qualify the actual native stream encoding before testing its repair.");
            var result = invoke(encoding, GovernanceReview.class.getName(), "retrieve", root.toString(), "project evidence");
            Assertions.assertEquals(0, result.exit(), new String(result.errors(), StandardCharsets.UTF_8));
            String json = Assertions.assertDoesNotThrow(() -> StandardCharsets.UTF_8.newDecoder()
                            .onMalformedInput(CodingErrorAction.REPORT).onUnmappableCharacter(CodingErrorAction.REPORT)
                            .decode(ByteBuffer.wrap(result.output())).toString(),
                    "RAG-CLI-UTF8: Repair hint: write machine JSON as UTF-8 bytes, independently of the host PrintStream charset.");
            var context = JsonEvidence.read(json);
            Assertions.assertEquals("ADVISORY_CONTEXT", context.path("mode").asText());
            Assertions.assertEquals(1, context.path("citations").size());
            var citation = context.path("citations").get(0);
            Assertions.assertEquals("docs/Understanding-\u0218.md", citation.path("path").asText());
            Assertions.assertEquals(excerpt, citation.path("excerpt").asText(), "RAG-CLI-UTF8: preserve exact source characters.");
            Assertions.assertEquals(CanonicalFiles.digest(source), citation.path("sha256").asText());
            Assertions.assertEquals(1, citation.path("firstLine").asInt());
            Assertions.assertEquals(3, citation.path("lastLine").asInt());
            var diagnostics = context.path("diagnostics");
            Assertions.assertEquals(1, diagnostics.size(), "Keep the skipped source visible in the CLI context");
            Assertions.assertEquals("RAG-SOURCE-UTF8", diagnostics.get(0).path("code").asText(), "Expose a stable diagnostic code");
            Assertions.assertEquals("docs/Invalid.md", diagnostics.get(0).path("path").asText(), "Identify the skipped document");
        }
        Assertions.assertEquals(excerpt + '\n', Files.readString(source));
        try (var files = Files.walk(root)) {
            Assertions.assertEquals(2, files.filter(Files::isRegularFile).count(), "The review leaves the supplied files in place");
        }
    }

    @Test void utf8QuestionOnStdinKeepsRomanianDiacriticsInALegacyJvm() throws Exception {
        Path root = Files.createDirectory(allocation.resolve("shop"));
        Path owner = root.resolve("atf-shop/README.md");
        Path purchase = root.resolve("atf-shop/src/test/java/PurchaseTest.java");
        Files.createDirectories(purchase.getParent());
        Files.writeString(owner.resolveSibling("pom.xml"), "<project/>\n");
        Files.writeString(owner, "# Shop\n\nShop purchase confirmation connects the checkout invoice with the placed order.\n"
                + "Read the [purchase test](src/test/java/PurchaseTest.java).\n");
        Files.writeString(purchase, "class PurchaseTest {}\n");
        String question = "În Shop, cum verific că factura vine din comanda confirmată?";
        Path input = Files.writeString(allocation.resolve("question.txt"), question + '\n');

        var result = invoke("windows-1252", input, GovernanceReview.class.getName(), "retrieve", root.toString(), "--stdin");
        Assertions.assertEquals(0, result.exit(), new String(result.errors(), StandardCharsets.UTF_8));
        var context = JsonEvidence.read(new String(result.output(), StandardCharsets.UTF_8));
        Assertions.assertEquals(question, context.path("query").asText());
        Assertions.assertEquals("atf-shop/README.md", context.path("citations").path(0).path("path").asText());
        Assertions.assertEquals("atf-shop/src/test/java/PurchaseTest.java",
                context.path("citations").path(1).path("path").asText());
    }

    @Test void verifyCapturedAdmitsOnlyTheRequestedExecution() throws Exception {
        Path root = com.atf.core.RunConfiguration.findRoot();
        Path first = root.resolve("artifacts/before");
        Path second = root.resolve("artifacts/after");
        String execution = JsonEvidence.read(Files.readString(first.resolve("execution.json"))).path("executionId").asText();
        String otherExecution = JsonEvidence.read(Files.readString(second.resolve("execution.json"))).path("executionId").asText();
        Assertions.assertNotEquals(execution, otherExecution, "The original captures must identify distinct executions");

        var admitted = invoke("UTF-8", GovernanceReview.class.getName(), "verify-captured",
                root.toString(), first.toString(), "--execution", execution);
        Assertions.assertEquals(0, admitted.exit(), new String(admitted.errors(), StandardCharsets.UTF_8));
        var receipt = JsonEvidence.read(new String(admitted.output(), StandardCharsets.UTF_8));
        Assertions.assertEquals("CAPTURED_EVIDENCE_ONLY", receipt.path("scope").asText());
        Assertions.assertEquals("PASS", receipt.path("result").path("status").asText());
        Assertions.assertEquals("PASS", receipt.path("execution").path("nativeOutcome").asText());

        var originals = captureFiles(first);
        Assertions.assertTrue(originals.containsKey("execution.json"));
        var refused = invoke("UTF-8", GovernanceReview.class.getName(), "verify-captured",
                root.toString(), first.toString(), "--execution", otherExecution);
        Assertions.assertEquals(1, refused.exit());
        var refusal = JsonEvidence.read(new String(refused.output(), StandardCharsets.UTF_8));
        Assertions.assertEquals("CAPTURED_EVIDENCE_ONLY", refusal.path("scope").asText());
        Assertions.assertEquals("BLOCKED", refusal.path("result").path("status").asText());
        Assertions.assertTrue(refusal.path("result").path("findings").path(0).asText().startsWith("RAG-RUN-EXECUTION: "),
                refusal::toString);
        Assertions.assertEquals(originals, captureFiles(first), "Refusal preserves the receipt and every captured original");
    }

    private static Map<String, String> captureFiles(Path capture) throws java.io.IOException {
        var files = new TreeMap<String, String>();
        try (var paths = Files.walk(capture)) {
            for (var file : paths.filter(Files::isRegularFile).toList()) {
                files.put(capture.relativize(file).toString(), CanonicalFiles.digest(file));
            }
        }
        return files;
    }

    @Test public void capturedRunRefusesARelabelledSourceEvenWithFreshOriginalDigests() throws Exception {
        Path bundle = Files.createDirectory(allocation.resolve("component evidence"));
        String selector = "com.atf.reporting.BrowserApiReportTest#failedCheckpointRetainsItsCapturedApiAndFinalNetworkInspector";
        String executed = "a".repeat(40);
        String claimed = "b".repeat(40);
        String execution = "c".repeat(32);
        Files.writeString(bundle.resolve("junit.xml"), """
                <testsuite name="reporting" tests="1" failures="0" errors="0" skipped="0">
                  <properties>
                    <property name="atf.evidence.sourceRevision" value="%s"/>
                    <property name="atf.evidence.executionId" value="%s"/>
                  </properties>
                  <testcase classname="com.atf.reporting.BrowserApiReportTest"
                            name="failedCheckpointRetainsItsCapturedApiAndFinalNetworkInspector"/>
                </testsuite>
                """.formatted(executed, execution));
        Files.writeString(bundle.resolve("extent-report.html"), "<html></html>");
        Files.writeString(bundle.resolve("audit.json"), "{}");
        var originals = new java.util.TreeMap<String, String>();
        for (String file : List.of("junit.xml", "extent-report.html", "audit.json")) {
            originals.put(file, CanonicalFiles.digest(bundle.resolve(file)));
        }
        Files.writeString(bundle.resolve("execution.json"), JsonEvidence.write(java.util.Map.of(
                "schemaVersion", 1, "kind", "component", "engine", "playwright",
                "selector", selector, "sourceRevision", claimed, "executionId", execution, "originals", originals)));
        var result = invoke("UTF-8", GovernanceReview.class.getName(), "verify-captured", allocation.toString(), bundle.toString());
        var verdict = JsonEvidence.read(new String(result.output(), StandardCharsets.UTF_8));
        Assertions.assertNotEquals(0, result.exit());
        Assertions.assertEquals("BLOCKED", verdict.path("result").path("status").asText());
        Assertions.assertTrue(verdict.path("result").path("findings").path(0).asText().contains("atf.evidence.sourceRevision"), verdict::toString);
    }

    @Test public void rejectedOperationPreservesNonzeroExitAndDoesNotInventJsonOrChangeSource() throws Exception {
        Path root = Files.createDirectories(allocation.resolve("source"));
        Path source = root.resolve("README.md"); Files.writeString(source, "Owned source\n");
        var result = invoke("windows-1252", GovernanceReview.class.getName(), "unknown", root.toString(), "unused");
        Assertions.assertNotEquals(0, result.exit());
        Assertions.assertEquals(0, result.output().length);
        Assertions.assertTrue(new String(result.errors(), StandardCharsets.US_ASCII).contains("Unknown read-only governance operation"));
        Assertions.assertEquals("Owned source\n", Files.readString(source));
    }

    @Test public void capturedEvidenceModeCannotInventMissingProofOrClaimCurrentSourceAcceptance() throws Exception {
        Path root = Files.createDirectories(allocation.resolve("captured project"));
        var result = invoke("UTF-8", GovernanceReview.class.getName(), "verify-captured", root.toString(), root.resolve("missing").toString());
        Assertions.assertNotEquals(0, result.exit());
        var receipt = JsonEvidence.read(new String(result.output(), StandardCharsets.UTF_8));
        Assertions.assertEquals("CAPTURED_EVIDENCE_ONLY", receipt.path("scope").asText());
        Assertions.assertEquals("BLOCKED", receipt.path("result").path("status").asText());
        Assertions.assertFalse(receipt.path("result").path("findings").isEmpty());
        try (var files = Files.list(root)) { Assertions.assertEquals(0, files.count()); }
    }

    private ProcessResult invoke(String encoding, String entryPoint, String... arguments) throws Exception {
        return invoke(encoding, null, entryPoint, arguments);
    }

    private ProcessResult invoke(String encoding, Path input, String entryPoint, String... arguments) throws Exception {
        var output = Files.createTempFile(allocation, "stdout-", ".bin");
        var errors = Files.createTempFile(allocation, "stderr-", ".bin");
        String executable = System.getProperty("os.name").startsWith("Windows") ? "java.exe" : "java";
        var command = new ArrayList<>(List.of(Path.of(System.getProperty("java.home"), "bin", executable).toString(),
                "-Xmx128m", "-Dfile.encoding=" + encoding, "-Dstdout.encoding=" + encoding, "-Dstderr.encoding=" + encoding,
                "-cp", System.getProperty("java.class.path"), entryPoint));
        command.addAll(List.of(arguments));
        var builder = new ProcessBuilder(command).redirectOutput(output.toFile()).redirectError(errors.toFile());
        if (input != null) {
            builder.redirectInput(input.toFile());
        }
        var process = builder.start();
        try {
            Assertions.assertTrue(process.waitFor(30, TimeUnit.SECONDS), "RAG-CLI-PROCESS: bounded real JVM qualification timed out.");
            return new ProcessResult(process.exitValue(), Files.readAllBytes(output), Files.readAllBytes(errors));
        } finally {
            if (process.isAlive()) { process.destroyForcibly(); process.waitFor(10, TimeUnit.SECONDS); }
        }
    }

    private record ProcessResult(int exit, byte[] output, byte[] errors) { }

    public static final class CharsetProbe {
        private CharsetProbe() { }

        public static void main(String[] args) {
            System.out.println(Charset.defaultCharset().name() + '|' + System.getProperty("stdout.encoding") + "|\u00e9\u2192");
        }
    }
}
