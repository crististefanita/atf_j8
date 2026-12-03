package com.atf.governance.documentation;

import atf.governance.jvm.JavaSourceFacts;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.lang.model.element.Modifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class TestingDocumentationRulesTest {
    @TempDir Path project;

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
        for (String hidden : java.util.List.of("<!-- [Strategy](docs/testing/README.md) -->",
                "```markdown\n[Strategy](docs/testing/README.md)\n```",
                "`[Strategy](docs/testing/README.md)`",
                "<details>\n<summary>Example</summary>\n\n[Strategy](docs/testing/README.md)\n\n</details>")) {
            valid.put("README.md", hidden);
            Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream()
                    .anyMatch(row -> row.contains("Route README.md to docs/testing/README.md")), hidden);
            valid.put("README.md", "[Strategy](docs/testing/README.md)");
            Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());
        }
        valid.put("docs/Testing.md", "Competing owner");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("competing")));
        valid.remove("docs/Testing.md"); valid.put("docs/testing/Results.md", valid.get("docs/testing/Results.md") + " 161 tests");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("run counts")));
        valid.put("docs/testing/Results.md", "PASS FAIL SKIP Extent GIVEN WHEN THEN RESULT");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());
        valid.remove("docs/testing/README.md");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().allMatch(row -> row.contains("Repair hint:") && row.contains("Owner:") && row.contains("Recheck:")));
    }

    @Test public void everyCurrentUiPortMethodHasOneOwnedProofRow() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        var source = Files.readString(root.resolve("atf-ui/src/main/java/com/atf/ui/UiEngine.java"));
        var port = (ClassTree) JavaSourceFacts.parse(source).tree().getTypeDecls().getFirst();
        var operations = new HashSet<>(Set.of("await"));
        for (var member : port.getMembers()) if (member instanceof MethodTree method
                && !method.getModifiers().getFlags().contains(Modifier.STATIC)
                && !method.getModifiers().getFlags().contains(Modifier.PRIVATE)) operations.add(method.getName().toString());
        var findings = TestingDocumentationRules.uiOperationProof(root, Files.readString(root.resolve("docs/testing/README.md")), operations);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void anExampleTableOrUnownedRowCannotBorrowCoverage() {
        String header = "| Operation | Component | E2E | Owner |\n| --- | --- | --- | --- |\n";
        String component = "[Control](../../atf-ui/src/test/java/BrowserTest.java)";
        String endToEnd = "[Scenario](../../atf-shop/src/test/java/ShopUiIT.java)";
        String proof = "| `fill` | " + component + " | " + endToEnd + " | UI |\n";
        var required = Set.of("fill");
        Assertions.assertTrue(TestingDocumentationRules.uiOperationProof(project, header + proof, required).isEmpty());
        Assertions.assertTrue(TestingDocumentationRules.uiOperationProof(project, "```markdown\n" + header + proof + "```\n", required)
                .stream().anyMatch(row -> row.contains("Document fill")));
        Assertions.assertTrue(TestingDocumentationRules.uiOperationProof(project, header + proof.replace(" | UI |", " | |"), required)
                .stream().anyMatch(row -> row.contains("name the owner")));
        Assertions.assertTrue(TestingDocumentationRules.uiOperationProof(project, header + proof + proof, required)
                .stream().anyMatch(row -> row.contains("duplicate proof row")));
        for (String decoy : List.of("../../atf-ui/src/test/java/BrowserTest.java", "`" + component + "`",
                "!" + component, component.replace("../..", "https://mirror.invalid"),
                component.replace("atf-ui", "unowned"))) {
            var findings = TestingDocumentationRules.uiOperationProof(project, header + proof.replace(component, decoy), required);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.contains("Link the component")), decoy);
        }
        var borrowed = TestingDocumentationRules.uiOperationProof(project, header + proof.replace(endToEnd, component), required);
        Assertions.assertTrue(borrowed.stream().anyMatch(row -> row.contains("existing E2E source")));
        var illustrative = TestingDocumentationRules.uiOperationProof(project, header + proof.replace("`fill`", "\\`fill`"), required);
        Assertions.assertTrue(illustrative.stream().anyMatch(row -> row.contains("Document fill")));
    }
}
