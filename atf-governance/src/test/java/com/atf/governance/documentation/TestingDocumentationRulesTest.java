package com.atf.governance.documentation;

import atf.governance.jvm.JavaSourceFacts;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.ConsumerGovernancePolicy;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.stream.IntStream;
import javax.lang.model.element.Modifier;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class TestingDocumentationRulesTest {
    @Test public void actualTestingGuidesKeepOneOwnerAndExplainResultsRatherThanRunCounts() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot(); var documents = new HashMap<String,String>();
        for (String path : new String[]{"README.md", "docs/README.md", "docs/testing/README.md", "docs/testing/Results.md", "docs/testing/ATF_TestingGuide.md", "docs/Testing.md"})
            if (java.nio.file.Files.isRegularFile(root.resolve(path))) documents.put(path, java.nio.file.Files.readString(root.resolve(path)));
        Assertions.assertTrue(TestingDocumentationRules.inspect(documents).isEmpty(), TestingDocumentationRules.inspect(documents).toString());
        var guide = MarkdownSource.parse(documents.get("docs/testing/ATF_TestingGuide.md"));
        var matrix = guide.tables().stream().filter(table -> table.rows().getFirst().size() == 6).findFirst().orElseThrow();
        var modules = matrix.rows().stream().skip(1).map(row -> row.getFirst())
                .filter(cell -> !cell.matches(":?-+:?"))
                .map(cell -> cell.replaceFirst("^\\[([^]]+)]\\(.*$", "$1")).sorted().toList();
        Assertions.assertEquals(ConsumerGovernancePolicy.MODULES.stream().sorted().toList(), modules,
                "DOC-TEST-MATRIX: list each Maven module exactly once with its declared verification levels.");
        Assertions.assertFalse(Files.exists(root.resolve("docs/testing/ATF_TestingGuide.html")),
                "DOC-TESTING-OWNER: Repair hint: keep the guide in Markdown and use HTML for Extent evidence.");
    }

    @Test public void missingProofRoutesAndAnUnstableCountAreRejectedThenRepaired() {
        var valid = new HashMap<>(Map.of("README.md", "[Strategy](docs/testing/README.md)", "docs/README.md", "[Strategy](testing/README.md)",
                "docs/testing/README.md", "Playwright Selenium UI_ONLY UI_API [Guide](ATF_TestingGuide.md) [Outcomes](Results.md)",
                "docs/testing/ATF_TestingGuide.md", "# Testing guide",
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
        String strategy = Files.readString(root.resolve("docs/testing/README.md"));
        String shopSource = "../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java";
        String componentSource = "atf-ui/src/test/java/com/atf/ui/UiContractTest.java";
        Assertions.assertTrue(Files.isRegularFile(root.resolve(componentSource)));
        var borrowedGuide = new ArrayList<>(strategy.lines().toList());
        int row = IntStream.range(0, borrowedGuide.size())
                .filter(index -> borrowedGuide.get(index).startsWith("| \u0060") && borrowedGuide.get(index).contains(shopSource))
                .findFirst().orElseThrow();
        borrowedGuide.set(row, borrowedGuide.get(row).replace(shopSource, "../../" + componentSource));
        var borrowed = TestingDocumentationRules.uiOperationProof(root, String.join("\n", borrowedGuide), operations);
        Assertions.assertEquals(1, borrowed.size(), borrowed.toString());
        Assertions.assertTrue(borrowed.getFirst().startsWith("DOC-UI-PROOF at docs/testing/README.md:" + (row + 1) + " | ")
                && borrowed.getFirst().contains("Link an existing Shop E2E test source")
                && borrowed.getFirst().contains("Owner: docs/testing/README.md") && borrowed.getFirst().contains("Recheck:"),
                borrowed::toString);
        var repaired = TestingDocumentationRules.uiOperationProof(root, strategy, operations);
        Assertions.assertTrue(repaired.isEmpty(), repaired.toString());
    }
}
