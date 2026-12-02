package com.atf.governance.documentation;

import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class TestingDocumentationRulesTest {
    @Test public void actualTestingGuidesKeepOneOwnerAndExplainResultsRatherThanRunCounts() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot(); var documents = new HashMap<String,String>();
        for (String path : new String[]{"README.md", "docs/README.md", "docs/testing/README.md", "docs/testing/Results.md", "docs/Testing.md"})
            if (java.nio.file.Files.isRegularFile(root.resolve(path))) documents.put(path, java.nio.file.Files.readString(root.resolve(path)));
        Assertions.assertTrue(TestingDocumentationRules.inspect(documents).isEmpty(), TestingDocumentationRules.inspect(documents).toString());
    }

    @Test public void missingProofRoutesAndAnUnstableCountAreRejectedThenRepaired() {
        var valid = new HashMap<>(Map.of("README.md", "[Strategy](docs/testing/README.md)", "docs/README.md", "[Strategy](testing/README.md)",
                "docs/testing/README.md", "Playwright Selenium UI_ONLY UI_API [Outcomes](Results.md)",
                "docs/testing/Results.md", "PASS FAIL SKIP Extent GIVEN WHEN THEN RESULT"));
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());
        valid.put("docs/Testing.md", "Competing owner");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("competing")));
        valid.remove("docs/Testing.md"); valid.put("docs/testing/Results.md", valid.get("docs/testing/Results.md") + " 161 tests");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("run counts")));
        valid.put("docs/testing/Results.md", "PASS FAIL SKIP Extent GIVEN WHEN THEN RESULT");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());
        valid.remove("docs/testing/README.md");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().allMatch(row -> row.contains("Repair hint:") && row.contains("Owner:") && row.contains("Recheck:")));
    }
}
