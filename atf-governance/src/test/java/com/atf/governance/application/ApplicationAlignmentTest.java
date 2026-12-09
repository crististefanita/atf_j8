package com.atf.governance.application;

import com.atf.governance.BoundaryRules;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.layers.JavaLayerRules;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import com.atf.core.RunConfiguration;
import com.atf.governance.review.contract.ReviewContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ApplicationAlignmentTest {
    @Test public void allSixEntryPointsKeepTheSameNeutralSourceForBothEngines() throws Exception {
        Path root = RunConfiguration.findRoot();
        var contract = ReviewContract.load(root);
        var qualified = contract.scenarios().keySet();
        Assertions.assertEquals(6, qualified.size(), "SCENARIO-CONTRACT: preserve the qualified cohort.");
        Assertions.assertEquals(ReviewContract.Mode.UI_ONLY, contract.scenarios().get("com.atf.shop.ui.CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage"));
        var selected = SourceInventory.files(root.resolve(ShopScenarioSources.TEST_ROOT)).stream()
                .filter(file -> file.getFileName().toString().endsWith("UiIT.java")).toList();
        Assertions.assertFalse(selected.isEmpty(),
                "SCENARIO-INVENTORY: Repair hint: restore the Shop UI integration test sources under " + ShopScenarioSources.TEST_ROOT);
        var sourceRoot = SourceRoot.admit(root, root.resolve(ShopScenarioSources.OWNER), "src/main/java", false);
        var shopSources = new ArrayList<>(SourceInventory.requireFiles(root, List.of(sourceRoot)));
        shopSources.addAll(selected);
        try (var context = JavaSourceContext.analyze(root, shopSources)) {
            var findings = ShopScenarioSources.inspect(JavaLayerRules.from(context), qualified);
            Assertions.assertTrue(findings.isEmpty(), findings::toString);
            Assertions.assertEquals(1, context.taskCount(), "Admit the whole selected cohort in one shared syntax task.");
        }
        verifyPassiveBrowserPolicy();
    }

    private static void verifyPassiveBrowserPolicy() throws Exception {
        String scenarioPath = ShopScenarioSources.TEST_ROOT + "/com/atf/shop/ui/ProbeUiIT.java";
        String mainPath = ShopScenarioSources.MAIN_ROOT + "/com/atf/shop/service/";
        var expected = Set.of("com.atf.shop.ui.ProbeUiIT#scenario");
        String scenario = """
                package com.atf.shop.ui;
                import org.junit.jupiter.api.DisplayName;
                import org.junit.jupiter.api.Test;

                class ProbeUiIT {
                    @Test
                    @DisplayName("Capture browser evidence")
                    void scenario() {
                        String example = "com.atf.api.ApiClient and io.restassured.RestAssured";
                    }
                }
                """;
        String fixture = "package com.atf.shop.service;\nclass ShopFixtureBootstrap { com.atf.api.ApiClient client; }";
        Assertions.assertTrue(ShopScenarioSources.inspect(JavaLayerRules.from(
                Map.of(scenarioPath, scenario, mainPath + "ShopFixtureBootstrap.java", fixture), Map.of()), expected).isEmpty());

        String moved = mainPath + "other/ShopFixtureBootstrap.java";
        var misplaced = ShopScenarioSources.inspect(JavaLayerRules.from(
                Map.of(scenarioPath, scenario, moved, fixture.replace(".service;", ".service.other;")), Map.of()), expected);
        assertProvenanceFinding(misplaced, moved, "com.atf.api.ApiClient");

        for (String transport : List.of("com.atf.api.ApiClient", "java.net.http.HttpClient", "io.restassured.RestAssured")) {
            var active = scenario.replace("String example", transport + " active;\n        String example");
            var findings = ShopScenarioSources.inspect(JavaLayerRules.from(Map.of(scenarioPath, active), Map.of()), expected);
            assertProvenanceFinding(findings, scenarioPath, transport);
        }
    }

    private static void assertProvenanceFinding(List<BoundaryRules.Finding> findings, String path, String transport) {
        Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.rule().equals("BROWSER-PROVENANCE")
                && finding.path().equals(path) && finding.observed().contains(transport + " at line ")
                && finding.hint().contains("Owner:") && finding.hint().contains("Recheck:")), findings::toString);
    }

    @Test public void transferredScenariosHavePinnedReferenceIdentityAndDistinctEvidencePolicies() throws Exception {
        Path root = RunConfiguration.findRoot();
        var contract = ReviewContract.load(root);
        var alignment = new ObjectMapper().readTree(root.resolve("atf-governance/contracts/shop/reference-alignment.json").toFile());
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
        Assertions.assertEquals(expectedNames, contract.parity().expectedValues().stream().map(com.atf.governance.review.contract.ParityPolicy.ValueRule::comparison).collect(java.util.stream.Collectors.toSet()));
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
                        "RAG-APPLICATION-OWNER: Repair hint: move scenario names, routes and generated-value policies into the application contract. Owner: atf-governance/contracts/shop/evidence-contract.json. Recheck: mvn -pl atf-governance -am verify.");
        }
    }
}
