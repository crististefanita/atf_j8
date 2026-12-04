package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class EvidenceInputRulesTest {
    @Test public void closureIncludesCoreSpiModelsAndOnlyTheSelectedProvider(@TempDir Path root) throws Exception {
        write(root, "atf-core/src/main/java/com/atf/core/Comparison.java", "comparison");
        write(root, "atf-api/src/main/java/com/atf/api/JsonEvidence.java", "json owner");
        write(root, "atf-playwright/src/main/resources/META-INF/services/com.atf.ui.UiEngineProvider", "provider");
        write(root, "atf-selenium/src/main/java/com/atf/selenium/SeleniumEngine.java", "other provider");
        write(root, "atf-shop/src/test/java/com/atf/shop/ui/CatalogSupport.java", "owned test support");
        Assertions.assertThrows(IllegalArgumentException.class, () -> EvidenceInputRules.required(root, "playwright", "1.0"));
        for (String scope : java.util.List.of("playwright", "reporting-component"))
            for (var owner : SourceOwnerProfile.selectedEvidence(scope)) write(root, owner.path()
                    + (owner.suffixes().contains(".java") ? "/OwnedFixture.java" : "/fixture.provider"), "owned fixture");
        var selected = EvidenceInputRules.required(root, "playwright", "1.0");
        Assertions.assertTrue(selected.contains("atf-core/src/main/java/com/atf/core/Comparison.java"));
        Assertions.assertTrue(selected.contains("atf-api/src/main/java/com/atf/api/JsonEvidence.java"));
        Assertions.assertTrue(selected.contains("atf-playwright/src/main/resources/META-INF/services/com.atf.ui.UiEngineProvider"));
        Assertions.assertTrue(selected.contains("atf-junit/pom.xml"));
        Assertions.assertTrue(selected.contains("atf-shop-contracts/pom.xml"));
        Assertions.assertTrue(selected.contains("atf-shop-contracts/src/main/java/OwnedFixture.java"));
        Assertions.assertTrue(selected.contains("atf-shop/src/test/java/com/atf/shop/ui/CatalogSupport.java"));
        Assertions.assertTrue(selected.contains("lib/atf-reporting-1.0.jar"));
        Assertions.assertTrue(selected.contains("config/atf.yaml"));
        Assertions.assertTrue(selected.contains("lib/library-provenance.json"));
        Assertions.assertFalse(selected.contains("atf.yaml") || selected.contains("library-provenance.json"));
        Assertions.assertFalse(selected.stream().anyMatch(path -> path.startsWith("atf-selenium/")));
        var component = EvidenceInputRules.required(root, "reporting-component", "1.0");
        Assertions.assertFalse(component.stream().anyMatch(path -> path.startsWith("atf-junit/")));
        Assertions.assertFalse(component.stream().anyMatch(path -> path.startsWith("atf-ui/") || path.startsWith("atf-shop/") || path.startsWith("atf-shop-contracts/") || path.startsWith("atf-api/")));
        Assertions.assertFalse(selected.stream().anyMatch(path -> path.startsWith("atf-tests/")));
        Path only = root.resolve("atf-ui/src/main/java/OwnedFixture.java");
        Files.delete(only);
        Assertions.assertThrows(IllegalArgumentException.class, () -> EvidenceInputRules.required(root, "playwright", "1.0"));
        Files.writeString(only, "owned fixture");
        Assertions.assertEquals(selected, EvidenceInputRules.required(root, "playwright", "1.0"));
    }

    @Test public void omittedInputsCannotPassEvenWhenAllRemainingDigestsAreCorrect(@TempDir Path root) throws Exception {
        Assertions.assertTrue(EvidenceInputRules.inspect(root, Set.of(), Map.of()).stream()
                .anyMatch(row -> row.rule().equals("REPORT-SOURCE-SCOPE") && !row.hint().isBlank()));
        write(root, "core.java", "core"); write(root, "provider.service", "provider");
        var required = Set.of("core.java", "provider.service");
        var receipt = new TreeMap<>(Map.of("core.java", CanonicalFiles.digest(root.resolve("core.java"))));
        var findings = EvidenceInputRules.inspect(root, required, receipt);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("REPORT-SOURCE-MISSING")
                && row.path().equals("provider.service") && !row.hint().isBlank()), findings.toString());
        receipt.put("provider.service", CanonicalFiles.digest(root.resolve("provider.service")));
        Assertions.assertTrue(EvidenceInputRules.inspect(root, required, receipt).isEmpty());
    }

    @Test public void alteredCoreInputFailsWithoutChangingTheScenarioSource(@TempDir Path root) throws Exception {
        write(root, "comparison.java", "expected equals observed");
        var receipt = Map.of("comparison.java", CanonicalFiles.digest(root.resolve("comparison.java")));
        write(root, "comparison.java", "always passes");
        Assertions.assertTrue(EvidenceInputRules.inspect(root, receipt.keySet(), receipt).stream()
                .anyMatch(row -> row.rule().equals("REPORT-STALE") && row.path().equals("comparison.java")));
        write(root, "comparison.java", "expected equals observed");
        Assertions.assertTrue(EvidenceInputRules.inspect(root, receipt.keySet(), receipt).isEmpty());
    }

    @Test public void unrelatedAndEscapingPathsFailInsteadOfExpandingTheProofBoundary(@TempDir Path root) throws Exception {
        write(root, "owned.java", "source"); write(root, "other.java", "other");
        var receipt = Map.of("owned.java", CanonicalFiles.digest(root.resolve("owned.java")),
                "other.java", CanonicalFiles.digest(root.resolve("other.java")), "../outside.java", "0".repeat(64));
        var findings = EvidenceInputRules.inspect(root, Set.of("owned.java"), receipt);
        Assertions.assertEquals(2, findings.stream().filter(row -> row.rule().equals("REPORT-SOURCE-SCOPE")).count());
        Assertions.assertThrows(IllegalArgumentException.class, () -> EvidenceInputRules.required(root, "unknown", "1.0"));
    }

    private static void write(Path root, String path, String value) throws Exception {
        Path file = root.resolve(path); Files.createDirectories(file.getParent()); Files.writeString(file, value);
    }
}
