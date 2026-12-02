package com.atf.governance;

import com.atf.core.RunConfiguration;
import com.atf.rag.ReviewContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ApplicationAlignmentTest {
    @Test public void allSixEntryPointsKeepTheSameNeutralSourceForBothEngines() throws Exception {
        Path root = RunConfiguration.findRoot();
        var contract = ReviewContract.load(root);
        var index = new ObjectMapper().readTree(root.resolve("artifacts/releases/index.json").toFile());
        var manifest = new ObjectMapper().readTree(root.resolve("artifacts/releases/" + index.path("current").asText() + "/release.json").toFile());
        var qualified = new HashSet<String>(); manifest.path("expectedMethods").forEach(row -> qualified.add(row.asText()));
        Assertions.assertEquals(6, qualified.size());
        Assertions.assertEquals(qualified, contract.scenarios().keySet(), "SCENARIO-CONTRACT: preserve the qualified cohort without adding or removing application methods.");
        Assertions.assertEquals(ReviewContract.Mode.UI_ONLY, contract.scenarios().get("com.atf.tests.ui.CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage"));
        for (String identity : contract.scenarios().keySet()) {
            String[] parts = identity.split("#");
            Path file = root.resolve("atf-tests/src/test/java/" + parts[0].replace('.', '/') + ".java");
            String source = Files.readString(file);
            Assertions.assertTrue((source.contains("@Test") || source.contains("@org.junit.jupiter.api.Test")) && source.contains(parts[1] + "()")
                    && (source.contains("@DisplayName") || source.contains("@org.junit.jupiter.api.DisplayName")),
                    "SCENARIO-IDENTITY: Repair hint: keep a named Jupiter entry point and English business display name: " + identity);
            Assertions.assertFalse(source.contains("@Tag") || source.contains("org.openqa.selenium") || source.contains("com.microsoft.playwright")
                    || source.matches("(?s).*\\b(?:if|switch)\\s*\\(.*"),
                    "SCENARIO-NEUTRAL: Repair hint: select the engine behind the UI provider; evaluate quality in RAG, without test tags or engine forks.");
        }
        try (var files = Files.walk(root.resolve("atf-shop/src/main/java"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                if (file.getFileName().toString().equals("ShopFixtureBootstrap.java")) continue;
                String source = Files.readString(file);
                Assertions.assertFalse(source.contains("ApiClient") || source.contains("java.net.http") || source.contains("RestAssured"),
                        "BROWSER-PROVENANCE: Repair hint: purchase assertions use passive traffic from the same browser; explicit fixture preparation is separate.");
            }
        }
    }

    @Test public void transferredScenariosHavePinnedReferenceIdentityAndDistinctEvidencePolicies() throws Exception {
        Path root = RunConfiguration.findRoot();
        var contract = ReviewContract.load(root);
        var alignment = new ObjectMapper().readTree(root.resolve("atf-tests/governance/reference-alignment.json").toFile());
        Assertions.assertEquals("472f077ff69ee2ae1fe8d457a24f8d1fce9b2441", alignment.path("originCommit").asText());
        Assertions.assertEquals(5, alignment.path("scenarios").size()); var methods = new HashSet<String>();
        var policies = new java.util.ArrayList<String>();
        for (var entry : alignment.path("scenarios")) {
            Assertions.assertTrue(entry.path("originSha256").asText().matches("[a-f0-9]{64}"), "TRANSFER-PIN: Repair hint: retain the original reference-file digest.");
            Assertions.assertTrue(entry.path("originPath").asText().startsWith("atf-test-practice-shop/src/test/atf/shop/tests/e2e/"));
            Assertions.assertTrue(methods.add(entry.path("localClass").asText() + '#' + entry.path("localMethod").asText()));
            policies.add(entry.path("policy").asText());
            var mode = entry.path("policy").asText().equals("UI_API") ? ReviewContract.Mode.UI_API : ReviewContract.Mode.UI_ONLY;
            Assertions.assertEquals(mode, contract.scenarios().get(entry.path("localClass").asText() + '#' + entry.path("localMethod").asText()));
        }
        Assertions.assertTrue(contract.scenarios().keySet().containsAll(methods));
        Assertions.assertEquals(3, java.util.Collections.frequency(policies, "UI_API"));
        Assertions.assertEquals(1, java.util.Collections.frequency(policies, "UI_ONLY"));
        Assertions.assertEquals(1, java.util.Collections.frequency(policies, "SINGLE_UI"));
        Assertions.assertEquals(java.util.Set.of("config/practice-shop.properties"), contract.configurationFiles());
        var expectedNames = java.util.Set.of("API product id", "API selected product belongs to search", "API cart request product",
                "API cart contains configured line", "API order uses active cart", "UI/API invoice correlation");
        Assertions.assertEquals(expectedNames, contract.parity().expectedValues().stream().map(com.atf.rag.ParityPolicy.ValueRule::comparison).collect(java.util.stream.Collectors.toSet()));
        Assertions.assertEquals(6, contract.parity().expectedValues().size());
        for (var rule : contract.parity().expectedValues()) {
            Assertions.assertEquals("API", rule.owner());
            boolean correlation = rule.comparison().equals("UI/API invoice correlation");
            Assertions.assertEquals(correlation ? "PREFIXED_TOKEN" : "ULID", rule.format());
            Assertions.assertEquals(correlation ? "INV-" : "", rule.prefix());
        }
        Assertions.assertEquals(java.util.Set.of("products", "carts"), java.util.Set.copyOf(contract.parity().routeSegments()));
    }

    @Test public void sharedReviewCodeDoesNotOwnApplicationNamesOrPolicyResources() throws Exception {
        Path root = RunConfiguration.findRoot();
        Assertions.assertFalse(Files.exists(root.resolve("atf-rag/src/main/resources/test-alignment.json")));
        try (var files = Files.walk(root.resolve("atf-rag/src/main/java"))) {
            for (var file : files.filter(path -> path.toString().endsWith(".java")).toList())
                Assertions.assertFalse(Files.readString(file).matches("(?is).*(?:ShopPurchase|CatalogUiIT|practice-shop|API cart|INV-|/products/|/carts/).*"),
                        "RAG-APPLICATION-OWNER: Repair hint: move scenario names, routes and generated-value policies into the application contract. Owner: atf-tests/governance/evidence-contract.json. Recheck: mvn -pl atf-rag,atf-governance -am verify.");
        }
    }
}
