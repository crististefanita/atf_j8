package com.atf.governance.review;

import com.atf.governance.review.contract.EngineParity;
import com.atf.governance.review.contract.ParityPolicy;
import com.atf.governance.review.contract.ReviewContract;
import atf.governance.evidence.CanonicalFiles;
import com.atf.governance.review.receipts.ReportRunReview;
import com.atf.api.JsonEvidence;
import com.atf.governance.evidence.ReportCatalogRules;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class EvidenceAdmissionTest {
    @TempDir Path root;

    @Test public void canonicalPathsAndRetentionRejectUnsafeOrUnqualifiedCandidates() throws Exception {
        Path owned = write("owned.txt", "bytes");
        var invalid = Assertions.assertThrows(IllegalArgumentException.class, () -> EvidenceFiles.resolve(root, "../owned.txt"));
        Assertions.assertTrue(invalid.getMessage().startsWith("RAG-PATH: Repair hint:"));
        Assertions.assertEquals(owned.toRealPath(), EvidenceFiles.resolve(root, "owned.txt").toRealPath());

        write("artifacts/README.md", "Artifacts");
        var empty = ReportCatalogRules.inspectInventory(root);
        Assertions.assertTrue(empty.stream().anyMatch(row -> row.rule().equals("REPORT-MISSING")), empty::toString);

        for (String stage : ReportCatalogRules.STAGES) {
            for (String file : ReportRunReview.bundleFiles()) {
                if (!stage.equals("after") || !file.equals("junit.xml")) write("artifacts/" + stage + "/" + file, "Original");
            }
        }
        var incomplete = ReportCatalogRules.inspectInventory(root);
        Assertions.assertEquals(1, incomplete.size(), incomplete::toString);
        Assertions.assertEquals("artifacts/after/junit.xml", incomplete.getFirst().path());
        write("artifacts/after/junit.xml", "Original");
        Assertions.assertTrue(ReportCatalogRules.inspectInventory(root).isEmpty());
    }

    @Test public void shopCaptureAdmitsOnlyItsObservedOriginAndItsRequestedExecution() throws Exception {
        Path historical = com.atf.core.RunConfiguration.findRoot().resolve("artifacts");
        String jar = "atf-reporting-1.0.0-j35.jar";
        var first = observedShopCapture(historical.resolve("before"), root.resolve("first"), jar);
        var second = observedShopCapture(historical.resolve("after"), root.resolve("second"), jar);
        String firstId = first.path("executionId").asText();
        String secondId = second.path("executionId").asText();
        Assertions.assertNotEquals(firstId, secondId);
        Assertions.assertFalse(ReportRunReview.inspect(historical.resolve("after")).containsKey("reportingJar"));
        Assertions.assertEquals(jar, ReportRunReview.inspect(root.resolve("first"), firstId).get("reportingJar"));
        Assertions.assertEquals(jar, ReportRunReview.inspect(root.resolve("second"), secondId).get("reportingJar"));

        var replay = Assertions.assertThrows(java.io.IOException.class,
                () -> ReportRunReview.inspect(root.resolve("second"), firstId));
        Assertions.assertTrue(replay.getMessage().contains("requested by the caller"));

        Path receipt = root.resolve("first/execution.json");
        var changed = first.deepCopy();
        changed.set("reportingOrigin", second.path("reportingOrigin"));
        Files.writeString(receipt, JsonEvidence.write(changed));
        var substitution = Assertions.assertThrows(java.io.IOException.class, () -> ReportRunReview.inspect(receipt.getParent()));
        Assertions.assertTrue(substitution.getMessage().contains("original audit"));

        changed.remove("reportingOrigin");
        Files.writeString(receipt, JsonEvidence.write(changed));
        Assertions.assertThrows(java.io.IOException.class, () -> ReportRunReview.inspect(receipt.getParent()));
        changed.put("schemaVersion", 1);
        Files.writeString(receipt, JsonEvidence.write(changed));
        Assertions.assertThrows(java.io.IOException.class, () -> ReportRunReview.inspect(receipt.getParent()));
    }

    private static ObjectNode observedShopCapture(Path source, Path bundle, String jar) throws Exception {
        Files.createDirectory(bundle);
        for (String file : ReportRunReview.bundleFiles()) Files.copy(source.resolve(file), bundle.resolve(file));
        Path receiptFile = bundle.resolve("execution.json");
        Path auditFile = bundle.resolve("audit.json");
        Path nativeFile = bundle.resolve("junit.xml");
        var receipt = (ObjectNode) JsonEvidence.read(Files.readString(receiptFile));
        var audit = (ObjectNode) JsonEvidence.read(Files.readString(auditFile));
        var origin = new com.atf.reporting.ReportRun.ReportingOrigin("atf.reporting.ui.UiExtentReportSession", jar,
                "a".repeat(64), receipt.path("executionId").asText(), audit.path("runId").asText());
        var projection = JsonEvidence.object().put("className", origin.className()).put("jarName", origin.jarName())
                .put("jarSha256", origin.jarSha256()).put("executionId", origin.executionId()).put("runId", origin.runId());
        audit.set("reportingOrigin", projection);
        Files.writeString(auditFile, JsonEvidence.write(audit));
        String runStamp = "ATF_REPORT_RUN " + origin.runId();
        String originalXml = Files.readString(nativeFile);
        Assertions.assertTrue(originalXml.contains(runStamp));
        Files.writeString(nativeFile, originalXml.replace(runStamp, runStamp + "\n" + origin.nativeLine()));
        receipt.put("schemaVersion", 2);
        receipt.set("reportingOrigin", projection);
        ((ObjectNode) receipt.path("originals")).put("audit.json", CanonicalFiles.digest(auditFile))
                .put("junit.xml", CanonicalFiles.digest(nativeFile));
        Files.writeString(receiptFile, JsonEvidence.write(receipt));
        return receipt;
    }

    @Test public void inventedOrMissingSelectionCannotBeAdmittedByAGreenManifest() throws Exception {
        contract();
        var manifest = JsonEvidence.object().put("schemaVersion", 1).put("sourceCommit", "a".repeat(40));
        var hashes = manifest.putObject("files").put("owned.txt", CanonicalFiles.digest(write("owned.txt", "bytes")));
        manifest.putArray("expectedMethods").add("invented#test");
        manifest.putArray("engines").addObject().put("engine", "playwright").putArray("invocations");
        write("release.json", manifest.toString());
        var result = BundleReview.review(root, root, false);
        Assertions.assertEquals("BLOCKED", result.status());
        Assertions.assertTrue(result.findings().stream().anyMatch(row -> row.rule().equals("RAG-SELECTION")));
        Assertions.assertTrue(result.findings().stream().allMatch(row -> row.hint().startsWith("Repair hint:")));
        write("owned.txt", "altered");
        Assertions.assertTrue(BundleReview.review(root, root, false).findings().stream()
                .anyMatch(row -> row.rule().equals("RAG-HASH") && row.path().equals("owned.txt")));
        write("owned.txt", "bytes");
        Assertions.assertTrue(BundleReview.review(root, root, false).findings().stream().noneMatch(row -> row.rule().equals("RAG-HASH")));

        hashes.put("../borrowed.txt", "0".repeat(64));
        write("release.json", manifest.toString());
        var escaped = BundleReview.review(root, root, false);
        Assertions.assertEquals("BLOCKED", escaped.status());
        Assertions.assertEquals(List.of("RAG-EVIDENCE-INVALID"), escaped.findings().stream().map(BundleReview.Finding::rule).toList());

        write("release.json", "{\"schemaVersion\":1,\"schemaVersion\":2}");
        var malformed = BundleReview.review(root, root, false);
        Assertions.assertEquals("BLOCKED", malformed.status());
        Assertions.assertTrue(malformed.findings().getFirst().hint().startsWith("Repair hint:"));
    }

    @Test public void scoresCannotReplaceMissingOrStaleCitations() throws Exception {
        var review = JsonEvidence.object().put("mode", "ADVISORY");
        var axes = review.putArray("axes");
        var axis = axes.addObject().put("id", "retrieval").put("family", "RAG")
                .put("status", "PASS").put("score", 100).put("rationale", "Review").put("limits", "Lexical only");
        Path source = write("source.java", "class Source {}\n");
        var citations = axis.putArray("citations");
        var citation = citations.addObject().put("path", "source.java").put("sha256", CanonicalFiles.digest(source))
                .put("firstLine", 1).put("lastLine", 1);
        Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-QUALITY")));
        for (String id : List.of("admission", "semantic-calibration")) axes.add(axis.deepCopy().put("id", id));
        for (String id : List.of("auditability", "portability", "stability", "readability"))
            axes.add(axis.deepCopy().put("id", id).put("family", "ATF"));
        Assertions.assertTrue(QualityReview.inspect(root, review).isEmpty());

        for (String score : List.of("true", "\"98\"", "99.5", "4294967395", "101")) {
            axis.set("score", JsonEvidence.read(score));
            Assertions.assertTrue(QualityReview.inspect(root, review).stream()
                    .anyMatch(row -> row.startsWith("RAG-QUALITY") && row.contains("integer score")), score);
        }
        axis.put("score", 100);
        for (String line : List.of("true", "\"1\"", "1.5", "4294967297")) {
            citation.set("lastLine", JsonEvidence.read(line));
            Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-CITATION")), line);
        }
        citation.put("lastLine", 1);
        axis.set("citations", JsonEvidence.object().set("reference", citation));
        Assertions.assertTrue(QualityReview.inspect(root, review).stream()
                .anyMatch(row -> row.startsWith("RAG-QUALITY") && row.contains("citation array")));
        axis.set("citations", citations);
        citation.put("path", "../source.java");
        var outside = Assertions.assertThrows(IllegalArgumentException.class, () -> QualityReview.inspect(root, review));
        Assertions.assertTrue(outside.getMessage().startsWith("RAG-PATH: Repair hint:"));
        citation.put("path", "source.java");
        write("source.java", "class Revised {}\n");
        Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-CITATION")));
        write("source.java", "class Source {}\n");
        Assertions.assertTrue(QualityReview.inspect(root, review).isEmpty());
    }

    @Test public void namedSelectionIsAdmittedThenRejectsAnUnrelatedNativeMethod() throws Exception {
        var contract = contract();
        var manifest = JsonEvidence.object().put("schemaVersion", 1).put("sourceCommit", "a".repeat(40));
        var hashes = manifest.putObject("files"); var engines = manifest.putArray("engines");
        var selection = manifest.putArray("expectedMethods"); contract.scenarios().keySet().stream().sorted().forEach(selection::add);
        for (String engine : List.of("playwright", "selenium")) {
            var invocations = engines.addObject().put("engine", engine).putArray("invocations");
            for (String identity : contract.scenarios().keySet().stream().sorted().toList()) {
                String[] parts = identity.split("#"); String name = parts[0].substring(parts[0].lastIndexOf('.') + 1);
                String base = engine + '/' + parts[0].replace('.', '/') + '/';
                var audit = JsonEvidence.object().put("engine", engine);
                var test = audit.putArray("cases").addObject().put("testClass", name).put("method", parts[1]).put("title", "Product identity scenario").put("outcome", "PASS");
                String product = parts[0].contains("alpha") ? "Alpha" : "Beta";
                var event = test.putArray("events").addObject().put("kind", "VALIDATION").put("title", "Product identity");
                event.putArray("comparisons").addObject().put("name", "Product").put("expected", product).put("actual", product).put("passed", true);
                var item = invocations.addObject().put("testClass", parts[0]).put("method", parts[1]);
                String html = "<div id='test-view'><div class='test-list'><div class='test-list-wrapper'><ul class='test-list-item'><li class='test-item'>"
                        + "<div class='test-detail'><p class='name'>" + name + "</p></div><div class='test-contents'><div class='detail-head'><div class='info'><h5>" + name + "</h5></div></div>"
                        + "<div class='mt-4'><div class='accordion'><div class='card'><div class='card-header'><div class='card-title'><a class='node'><span>Product identity scenario</span></a></div></div>"
                        + "<div class='accordion'><div class='card'><div class='card-header'><div class='card-title'><a class='node'><span>THEN Product identity</span></a></div></div>"
                        + "<div class='atf-ui-assertions' data-atf-evidence-owner='ui'><table class='helm-validation-table'><tbody><tr><td>Product</td><td>" + product + "</td><td>" + product + "</td><td>✅</td></tr></tbody></table></div>"
                        + "</div></div></div></div></div></div></li></ul></div></div><div class='test-content'><div class='test-content-detail'><div class='detail-body'></div></div></div></div>";
                String nativeXml = "<testsuite tests='1' failures='0' errors='0' skipped='0'>"
                        + "<properties><property name='ui.engine' value='" + engine + "'/></properties>"
                        + "<testcase classname='" + parts[0] + "' name='" + parts[1] + "'/></testsuite>";
                attachBundleFile(hashes, item, "html", base + "extent-report.html", html);
                attachBundleFile(hashes, item, "audit", base + "audit.json", audit.toString());
                attachBundleFile(hashes, item, "nativeXml", base + "native-results.xml", nativeXml);
            }
        }
        write("bundle/release.json", manifest.toString());
        var admitted = BundleReview.review(root, root.resolve("bundle"), false);
        Assertions.assertEquals("PASS", admitted.status(), admitted.findings().toString());
        String path = engines.get(0).path("invocations").path(0).path("nativeXml").asText();
        var pinned = hashes.remove(path);
        write("bundle/release.json", manifest.toString());
        var unbound = BundleReview.review(root, root.resolve("bundle"), false);
        Assertions.assertEquals("BLOCKED", unbound.status());
        Assertions.assertTrue(unbound.findings().stream().anyMatch(row -> row.rule().equals("RAG-UNBOUND") && row.path().equals(path)));
        hashes.set(path, pinned);
        write("bundle/release.json", manifest.toString());
        Assertions.assertEquals("PASS", BundleReview.review(root, root.resolve("bundle"), false).status());
        String original = Files.readString(root.resolve("bundle/" + path));
        String failed = original.replace("failures='0'", "failures='1'")
                .replace("/></testsuite>", "><failure/></testcase></testsuite>");
        assertNativeRejection(manifest, path, failed, "RAG-NATIVE", "unsuccessful run");
        assertNativeRejection(manifest, path, original.replace("tests='1'", "tests='01'"), "RAG-NATIVE", "tests='1'");
        assertNativeRejection(manifest, path, original.replace("skipped='0'", "skipped='00'"), "RAG-NATIVE", "noncanonical counters");
        assertNativeRejection(manifest, path, original.replace("errors='0'", "errors='unknown'"), "RAG-NATIVE", "REPORT-NATIVE-COUNTS");

        String stamp = "<property name='ui.engine' value='playwright'/>";
        String misplaced = original.replace("<properties>", "<system-out><properties>")
                .replace("</properties>", "</properties></system-out>");
        String duplicated = original.replace("</properties>", stamp + "</properties>");
        String ambiguousOwner = original.replace("</testsuite>", "<system-out>" + stamp + "</system-out></testsuite>");
        String wrongEngine = original.replace("value='playwright'", "value='selenium'");
        for (String invalid : List.of(misplaced, duplicated, ambiguousOwner, wrongEngine)) {
            assertNativeRejection(manifest, path, invalid, "RAG-NATIVE-ENGINE", "suite properties");
        }

        assertNativeRejection(manifest, path, original.replace("keepsIdentity", "unrelatedMethod"), "RAG-NATIVE", "REPORT-NATIVE-TESTS");
        assertNativeRejection(manifest, path, original.replace("testsuite", "test-results"), "RAG-EVIDENCE-INVALID", "REPORT-XML");
        replaceNativeXml(manifest, path, original);
        Assertions.assertEquals("PASS", BundleReview.review(root, root.resolve("bundle"), false).status());
    }

    @Test public void originalHtmlAndCaseOutputMustBelongToTheSameRun() throws Exception {
        String runId = "playwright-20261205-123456789-1234abcd";
        String digest = "a".repeat(64);
        var audit = JsonEvidence.object().put("schemaVersion", 2).put("runId", runId).put("htmlSha256", digest);
        Assertions.assertTrue(BundleReview.ownsOriginalReport("playwright", digest, audit));
        Assertions.assertFalse(BundleReview.ownsOriginalReport("playwright", "b".repeat(64), audit));
        Assertions.assertFalse(BundleReview.ownsOriginalReport("selenium", digest, audit));
        Assertions.assertFalse(BundleReview.ownsOriginalReport("playwright", digest, audit.deepCopy().put("schemaVersion", 1)));

        String stamp = "ATF_REPORT_RUN " + runId;
        String testcase = "<testcase><system-out>" + stamp + "</system-out></testcase>";
        Path nativeXml = write("native-run.xml", "<testsuite>" + testcase + "</testsuite>");
        Assertions.assertTrue(ReportRunReview.hasRunStamp(nativeXml, runId));
        Assertions.assertFalse(ReportRunReview.hasRunStamp(nativeXml, "playwright-20261205-123456789-fedcba98"));
        write("native-run.xml", "<testsuite>" + testcase.replace(stamp, stamp + "\n" + stamp) + "</testsuite>");
        Assertions.assertFalse(ReportRunReview.hasRunStamp(nativeXml, runId));
        write("native-run.xml", "<testsuite><testcase/><system-out>" + stamp + "</system-out></testsuite>");
        Assertions.assertFalse(ReportRunReview.hasRunStamp(nativeXml, runId));
    }

    private void attachBundleFile(ObjectNode hashes, ObjectNode invocation, String key, String relative, String content) throws Exception {
        hashes.put(relative, CanonicalFiles.digest(write("bundle/" + relative, content)));
        invocation.put(key, relative);
    }

    private void assertNativeRejection(ObjectNode manifest, String path, String content, String rule, String diagnostic) throws Exception {
        replaceNativeXml(manifest, path, content);
        var rejected = BundleReview.review(root, root.resolve("bundle"), false);
        Assertions.assertEquals("BLOCKED", rejected.status(), path);
        Assertions.assertTrue(rejected.findings().stream().anyMatch(row -> row.rule().equals(rule)
                        && row.path().equals(path) && row.hint().contains(diagnostic)), rejected.findings()::toString);
    }

    private void replaceNativeXml(ObjectNode manifest, String path, String content) throws Exception {
        manifest.withObject("/files").put(path, CanonicalFiles.digest(write("bundle/" + path, content)));
        write("bundle/release.json", manifest.toString());
    }

    @Test public void engineParityIgnoresDeclaredIdentifiersButRejectsChangedOraclesAndPolicies() {
        var policy = new ParityPolicy(List.of(new ParityPolicy.ValueRule("UI", "Reference", "PREFIXED_TOKEN", "REF-"), new ParityPolicy.ValueRule("API", "Record identity", "ULID", "")), List.of("records"));
        var first = JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"VALIDATION\",\"title\":\"Order\",\"comparisons\":[{\"name\":\"Reference\",\"expected\":\"REF-1\"},{\"name\":\"Total\",\"expected\":\"24.02\"}]}]}]}");
        var second = JsonEvidence.read(first.toString().replace("REF-1", "REF-2"));
        Assertions.assertEquals(EngineParity.signature(first, policy), EngineParity.signature(second, policy));
        Assertions.assertNotEquals(EngineParity.signature(first, policy), EngineParity.signature(JsonEvidence.read(second.toString().replace("24.02", "25.00")), policy));
        Assertions.assertNotEquals(EngineParity.signature(first, policy), EngineParity.signature(JsonEvidence.read(second.toString().replace("Order", "Different checkpoint")), policy));
        var cart = JsonEvidence.read("{\"cases\":[{\"events\":[{\"exchanges\":[{\"exchange\":{\"method\":\"GET\",\"url\":\"https://api.example.invalid/records/01m8sky3stbfd642367n679ent\"},\"comparisons\":[{\"name\":\"Record identity\",\"expected\":\"01m8sky3stbfd642367n679ent\"},{\"name\":\"Independent total\",\"expected\":\"10000000000000000000000000\"}]}]}]}]}");
        var otherCart = JsonEvidence.read(cart.toString().replace("01m8sky3stbfd642367n679ent", "01M8SHN6ZA7G6K78E157HNTWYF"));
        Assertions.assertEquals(EngineParity.signature(cart, policy), EngineParity.signature(otherCart, policy));
        Assertions.assertNotEquals(EngineParity.signature(cart, policy), EngineParity.signature(JsonEvidence.read(otherCart.toString().replace("10000000000000000000000000", "20000000000000000000000000")), policy),
                "RAG-PARITY: Repair hint: normalize only named generated identities; a numeric oracle must remain exact at every length.");
    }

    @Test public void uiOnlyPolicyNeverInventsApiOrWaivesMixedOrUnrelatedFailures() {
        var catalog = ReviewContract.Mode.UI_ONLY;
        var audit = JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"VALIDATION\",\"comparisons\":[{\"name\":\"Heading\"}]}]}]}");
        var split = List.of("request response evidence split");
        Assertions.assertTrue(EvidencePolicy.inspect(catalog, split, audit, List.of()).isEmpty());
        Assertions.assertEquals(List.of("other violation"), EvidencePolicy.inspect(catalog,
                List.of("request response evidence split", "other violation"), audit, List.of()));
        Assertions.assertEquals(split, EvidencePolicy.inspect(catalog, split, audit, List.of("altered comparison")));
        var mixed = ReviewContract.Mode.UI_API;
        Assertions.assertTrue(EvidencePolicy.inspect(mixed, split, audit, List.of()).stream().anyMatch(row -> row.startsWith("RAG-EVIDENCE-POLICY")));
        var withApi = JsonEvidence.read(audit.toString().replace("\"kind\":\"VALIDATION\"", "\"exchanges\":[{}],\"kind\":\"VALIDATION\""));
        Assertions.assertEquals(split, EvidencePolicy.inspect(mixed, split, withApi, List.of()));
        Assertions.assertFalse(EvidencePolicy.inspect(catalog, List.of(), withApi, List.of()).isEmpty());
        Assertions.assertFalse(EvidencePolicy.inspect(null, split, audit, List.of()).isEmpty());
        Assertions.assertFalse(EvidencePolicy.inspect(catalog, List.of(), JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"ACTION\"}]}]}"), List.of()).isEmpty());
        Assertions.assertFalse(EvidencePolicy.inspect(catalog, List.of(), JsonEvidence.read(audit.toString().replace("\"kind\":\"VALIDATION\"", "\"exchanges\":\"invalid\",\"kind\":\"VALIDATION\"")), List.of()).isEmpty());
    }

    @Test public void engineScopesRetainCommonOwnersAndBothFactoriesWithoutBorrowingTheOtherImplementation() {
        var inputs = JsonEvidence.object();
        for (String path : List.of("pom.xml", "config/atf.properties", "atf-ui/src/main/java/com/atf/ui/UiEngines.java",
                "atf-playwright/pom.xml", "atf-playwright/src/main/resources/META-INF/services/com.atf.ui.UiEngineProvider",
                "atf-playwright/src/main/java/com/atf/playwright/PlaywrightProvider.java", "atf-playwright/src/main/java/com/atf/playwright/PlaywrightTraffic.java",
                "atf-playwright/src/test/java/com/atf/playwright/DurableTrafficTest.java", "atf-selenium/src/main/java/com/atf/selenium/SeleniumTraffic.java"))
            inputs.put(path, "a".repeat(64));
        var selenium = ExecutionInputs.forEngine(inputs, "selenium");
        Assertions.assertEquals(7, selenium.size());
        Assertions.assertTrue(selenium.has("atf-playwright/src/main/java/com/atf/playwright/PlaywrightProvider.java"));
        Assertions.assertTrue(selenium.has("atf-selenium/src/main/java/com/atf/selenium/SeleniumTraffic.java"));
        Assertions.assertFalse(selenium.has("atf-playwright/src/main/java/com/atf/playwright/PlaywrightTraffic.java"));
        var playwright = ExecutionInputs.forEngine(inputs, "playwright");
        Assertions.assertTrue(playwright.has("atf-playwright/src/main/java/com/atf/playwright/PlaywrightTraffic.java"));
        inputs.put("atf-ui/src/main/java/com/atf/ui/UiEngines.java", "b".repeat(64));
        Assertions.assertNotEquals(selenium, ExecutionInputs.forEngine(inputs, "selenium"),
                "RAG-OWNER-SCOPE: Repair hint: common selection, configuration and factory changes invalidate both engines; only an inactive implementation is independent.");
        Assertions.assertThrows(IllegalArgumentException.class, () -> ExecutionInputs.forEngine(inputs, "invented"));
    }

    private ReviewContract contract() throws Exception {
        write("atf-governance/pom.xml", "<project/>");
        write(ReviewContract.SELECTOR, "{\"schemaVersion\":1,\"contract\":\"atf-governance/contracts/example/evidence.json\"}");
        write("atf-governance/contracts/example/evidence.json", "{\"schemaVersion\":1,\"scenarios\":[{\"testClass\":\"org.example.alpha.CheckIT\",\"method\":\"keepsIdentity\",\"evidence\":\"UI_ONLY\"},{\"testClass\":\"org.example.beta.CheckIT\",\"method\":\"keepsIdentity\",\"evidence\":\"UI_API\"}],\"parity\":{\"expectedValues\":[],\"routeSegments\":[]},\"executionConfiguration\":[],\"supportingSources\":[]}");
        return ReviewContract.load(root);
    }

    private Path write(String relative, String text) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, text); return file;
    }
}
