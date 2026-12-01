package com.atf.rag;

import com.atf.api.JsonEvidence;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class RagContractTest {
    @TempDir Path root;

    @Test public void retrievalCitesExactFreshLinesAndExcludesSecretsAndGeneratedOutputs() throws Exception {
        write("atf-shop/src/main/java/com/atf/shop/Order.java", "package com.atf.shop;\nclass Order { /* independent total */ }\n");
        write("config/account.local.properties", "independent total secret");
        write("artifacts/runs/report.html", "independent total generated");
        var found = SourceRetrieval.retrieve(root, "independent total", 5);
        Assertions.assertEquals(1, found.size()); var citation = found.getFirst();
        Assertions.assertEquals(1, citation.firstLine()); Assertions.assertEquals(2, citation.lastLine());
        Assertions.assertEquals(EvidenceFiles.digest(root.resolve(citation.path())), citation.sha256());
        write(citation.path(), "package com.atf.shop; class Order { /* revised total */ }");
        Assertions.assertNotEquals(citation.sha256(), SourceRetrieval.retrieve(root, "total", 5).getFirst().sha256());
        Assertions.assertThrows(IllegalArgumentException.class, () -> SourceRetrieval.retrieve(root, "", 5));
    }

    @Test public void canonicalPathsAndRetentionRejectUnsafeOrUnqualifiedCandidates() throws Exception {
        write("owned.txt", "bytes");
        for (String path : List.of("../owned.txt", "/owned.txt", "C:/owned.txt", "./owned.txt", "missing.txt", "a\\b", "a//b"))
            Assertions.assertThrows(IllegalArgumentException.class, () -> EvidenceFiles.resolve(root, path));
        var old = new ReleasePolicy.Release("release-old", "2026-01-01T00:00:00Z", true);
        var mid = new ReleasePolicy.Release("release-mid", "2026-02-01T00:00:00Z", true);
        var latest = new ReleasePolicy.Release("release-new", "2026-03-01T00:00:00Z", true);
        Assertions.assertEquals(List.of("release-new", "release-mid"), ReleasePolicy.retain(List.of(mid, latest, old)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ReleasePolicy.retain(List.of(old, old)));
        Assertions.assertThrows(IllegalArgumentException.class, () -> ReleasePolicy.retain(List.of(new ReleasePolicy.Release("release-bad", old.capturedAt(), false))));
    }

    @Test public void inventedOrMissingSelectionCannotBeAdmittedByAGreenManifest() throws Exception {
        var manifest = JsonEvidence.object().put("schemaVersion", 1).put("sourceCommit", "a".repeat(40));
        manifest.putObject("files").put("owned.txt", EvidenceFiles.digest(write("owned.txt", "bytes")));
        manifest.putArray("expectedMethods").add("invented#test");
        manifest.putArray("engines").addObject().put("engine", "playwright").putArray("invocations");
        write("release.json", manifest.toString());
        var result = BundleReview.review(root, root, false);
        Assertions.assertEquals("BLOCKED", result.status());
        Assertions.assertTrue(result.findings().stream().anyMatch(row -> row.rule().equals("RAG-SELECTION")));
        Assertions.assertTrue(result.findings().stream().allMatch(row -> row.hint().startsWith("Repair hint:")));
        write("owned.txt", "altered");
        Assertions.assertTrue(BundleReview.review(root, root, false).findings().stream().anyMatch(row -> row.rule().equals("RAG-HASH")));
        write("release.json", "{\"schemaVersion\":1,\"schemaVersion\":2}");
        var malformed = BundleReview.review(root, root, false);
        Assertions.assertEquals("BLOCKED", malformed.status());
        Assertions.assertTrue(malformed.findings().getFirst().hint().startsWith("Repair hint:"));
    }

    @Test public void scoresCannotReplaceMissingOrStaleCitations() throws Exception {
        var review = JsonEvidence.object().put("mode", "ADVISORY");
        var axis = review.putArray("axes").addObject().put("id", "retrieval").put("family", "RAG")
                .put("status", "PASS").put("score", 100).put("rationale", "Review").put("limits", "Lexical only");
        Path source = write("source.java", "class Source {}\n");
        axis.putArray("citations").addObject().put("path", "source.java").put("sha256", EvidenceFiles.digest(source)).put("firstLine", 1).put("lastLine", 1);
        Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-QUALITY")));
        write("source.java", "class Revised {}\n");
        Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-CITATION")));
        axis.put("score", 101);
        Assertions.assertTrue(QualityReview.inspect(root, review).stream().anyMatch(row -> row.startsWith("RAG-QUALITY")));
    }

    @Test public void namedSelectionIsAdmittedThenRejectsAnUnrelatedNativeMethod() throws Exception {
        var manifest = JsonEvidence.object().put("schemaVersion", 1).put("sourceCommit", "a".repeat(40));
        var hashes = manifest.putObject("files"); var engines = manifest.putArray("engines");
        var selection = manifest.putArray("expectedMethods"); BundleReview.METHODS.stream().sorted().forEach(selection::add);
        for (String engine : List.of("playwright", "selenium")) {
            var invocations = engines.addObject().put("engine", engine).putArray("invocations");
            for (String identity : BundleReview.METHODS.stream().sorted().toList()) {
                String[] parts = identity.split("#"); String name = parts[0].substring(parts[0].lastIndexOf('.') + 1);
                String base = engine + '/' + name + '/';
                var audit = JsonEvidence.object().put("engine", engine);
                var test = audit.putArray("cases").addObject().put("testClass", name).put("method", parts[1]).put("outcome", "PASS");
                var event = test.putArray("events").addObject().put("kind", "VALIDATION").put("title", "Product identity");
                event.putArray("comparisons").addObject().put("name", "Product").put("expected", "Pliers").put("actual", "Pliers").put("passed", true);
                var item = invocations.addObject();
                String html = "<div id='test-view'><div class='card'><div class='card-header'><div class='card-title'><a class='node'><span>THEN Product identity</span></a></div></div>"
                        + "<div class='atf-ui-assertions' data-atf-evidence-owner='ui'><table class='helm-validation-table'><tbody><tr><td>Product</td><td>Pliers</td><td>Pliers</td><td>✅</td></tr></tbody></table></div></div></div>";
                for (String key : List.of("html", "audit", "nativeXml")) {
                    String relative = base + (key.equals("html") ? "extent-report.html" : key.equals("audit") ? "audit.json" : "native-results.xml");
                    String content = key.equals("html") ? html : key.equals("audit") ? audit.toString()
                            : "<testsuite tests='1' failures='0' errors='0' skipped='0'><properties><property name='ui.engine' value='" + engine + "'/></properties><testcase classname='" + parts[0] + "' name='" + parts[1] + "'/></testsuite>";
                    hashes.put(relative, EvidenceFiles.digest(write(relative, content))); item.put(key, relative);
                }
            }
        }
        write("release.json", manifest.toString());
        Assertions.assertEquals("PASS", BundleReview.review(root, root, false).status());
        String path = engines.get(0).path("invocations").path(0).path("nativeXml").asText();
        String original = Files.readString(root.resolve(path));
        hashes.put(path, EvidenceFiles.digest(write(path, original.replace("value='playwright'", "value='selenium'")))); write("release.json", manifest.toString());
        Assertions.assertTrue(BundleReview.review(root, root, false).findings().stream().anyMatch(row -> row.rule().equals("RAG-NATIVE-ENGINE")));
        hashes.put(path, EvidenceFiles.digest(write(path, original)));
        String altered = Files.readString(root.resolve(path)).replace("selectedProductKeepsItsIdentityOnTheDetailPage", "unrelatedMethod");
        hashes.put(path, EvidenceFiles.digest(write(path, altered))); write("release.json", manifest.toString());
        Assertions.assertTrue(BundleReview.review(root, root, false).findings().stream().anyMatch(row -> row.rule().equals("RAG-IDENTITY") || row.rule().equals("RAG-SELECTION")),
                "Repair hint: a correctly hashed native file still needs the actual named method and matching audit.");
    }

    @Test public void engineParityIgnoresGeneratedInvoicesButRejectsChangedOraclesAndPolicies() {
        var first = JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"VALIDATION\",\"title\":\"Order\",\"comparisons\":[{\"name\":\"Invoice\",\"expected\":\"INV-1\"},{\"name\":\"Total\",\"expected\":\"24.02\"}]}]}]}");
        var second = JsonEvidence.read(first.toString().replace("INV-1", "INV-2"));
        Assertions.assertEquals(EngineParity.signature(first), EngineParity.signature(second));
        Assertions.assertNotEquals(EngineParity.signature(first), EngineParity.signature(JsonEvidence.read(second.toString().replace("24.02", "25.00"))));
        Assertions.assertNotEquals(EngineParity.signature(first), EngineParity.signature(JsonEvidence.read(second.toString().replace("Order", "Different checkpoint"))));
        var cart = JsonEvidence.read("{\"cases\":[{\"events\":[{\"exchanges\":[{\"exchange\":{\"method\":\"GET\",\"url\":\"https://api.example.invalid/carts/01m8sky3stbfd642367n679ent\"},\"comparisons\":[{\"name\":\"API order uses active cart\",\"expected\":\"01m8sky3stbfd642367n679ent\"},{\"name\":\"Independent total\",\"expected\":\"10000000000000000000000000\"}]}]}]}]}");
        var otherCart = JsonEvidence.read(cart.toString().replace("01m8sky3stbfd642367n679ent", "01M8SHN6ZA7G6K78E157HNTWYF"));
        Assertions.assertEquals(EngineParity.signature(cart), EngineParity.signature(otherCart));
        Assertions.assertEquals(EngineParity.signature(JsonEvidence.read(cart.toString().replace("API order uses active cart", "API cart request product"))),
                EngineParity.signature(JsonEvidence.read(otherCart.toString().replace("API order uses active cart", "API cart request product"))));
        Assertions.assertNotEquals(EngineParity.signature(cart), EngineParity.signature(JsonEvidence.read(otherCart.toString().replace("10000000000000000000000000", "20000000000000000000000000"))),
                "RAG-PARITY: Repair hint: normalize only named generated identities; a numeric oracle must remain exact at every length.");
    }

    @Test public void uiOnlyPolicyNeverInventsApiOrWaivesMixedOrUnrelatedFailures() {
        String catalog = "CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage";
        var audit = JsonEvidence.read("{\"cases\":[{\"events\":[{\"kind\":\"VALIDATION\",\"comparisons\":[{\"name\":\"Heading\"}]}]}]}");
        var split = List.of("request response evidence split");
        Assertions.assertTrue(EvidencePolicy.inspect(catalog, split, audit, List.of()).isEmpty());
        Assertions.assertEquals(List.of("other violation"), EvidencePolicy.inspect(catalog,
                List.of("request response evidence split", "other violation"), audit, List.of()));
        Assertions.assertEquals(split, EvidencePolicy.inspect(catalog, split, audit, List.of("altered comparison")));
        String mixed = "ShopPurchaseUiIT#configuredGuestCanCompletePurchase";
        Assertions.assertTrue(EvidencePolicy.inspect(mixed, split, audit, List.of()).stream().anyMatch(row -> row.startsWith("RAG-EVIDENCE-POLICY")));
        var withApi = JsonEvidence.read(audit.toString().replace("\"kind\":\"VALIDATION\"", "\"exchanges\":[{}],\"kind\":\"VALIDATION\""));
        Assertions.assertEquals(split, EvidencePolicy.inspect(mixed, split, withApi, List.of()));
        Assertions.assertFalse(EvidencePolicy.inspect(catalog, List.of(), withApi, List.of()).isEmpty());
        Assertions.assertFalse(EvidencePolicy.inspect("Invented#method", split, audit, List.of()).isEmpty());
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

    private Path write(String relative, String text) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, text); return file;
    }
}
