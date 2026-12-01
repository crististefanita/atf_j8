package com.atf.governance;

import com.atf.core.RunConfiguration;
import com.atf.rag.BundleReview;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ApplicationAlignmentTest {
    @Test public void allSixEntryPointsKeepTheSameNeutralSourceForBothEngines() throws Exception {
        Path root = RunConfiguration.findRoot();
        for (String identity : BundleReview.METHODS) {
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
        var alignment = new ObjectMapper().readTree(root.resolve("atf-rag/src/main/resources/test-alignment.json").toFile());
        Assertions.assertEquals("472f077ff69ee2ae1fe8d457a24f8d1fce9b2441", alignment.path("originCommit").asText());
        Assertions.assertEquals(5, alignment.path("scenarios").size()); var methods = new HashSet<String>();
        var policies = new java.util.ArrayList<String>();
        for (var entry : alignment.path("scenarios")) {
            Assertions.assertTrue(entry.path("originSha256").asText().matches("[a-f0-9]{64}"), "TRANSFER-PIN: Repair hint: retain the original reference-file digest.");
            Assertions.assertTrue(entry.path("originPath").asText().startsWith("atf-test-practice-shop/src/test/atf/shop/tests/e2e/"));
            Assertions.assertTrue(methods.add(entry.path("localClass").asText() + '#' + entry.path("localMethod").asText()));
            policies.add(entry.path("policy").asText());
        }
        Assertions.assertTrue(BundleReview.METHODS.containsAll(methods));
        Assertions.assertEquals(3, java.util.Collections.frequency(policies, "UI_API"));
        Assertions.assertEquals(1, java.util.Collections.frequency(policies, "UI_ONLY"));
        Assertions.assertEquals(1, java.util.Collections.frequency(policies, "SINGLE_UI"));
    }
}
