package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class GovernanceRulesTest {
    @Test public void aNumberedIdentityIsRejectedWhilePublishedVersionsRemainValid() {
        String numbered = "atf." + 'j' + 7;
        var findings = GenericNamingRules.inspect("src/main/java/com/atf/ui/Ui.java", "package " + numbered + ".ui;");
        Assert.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("GENERIC-IDENTITY")));
        Assert.assertTrue(findings.stream().allMatch(row -> !row.hint().isBlank()));
        Assert.assertTrue(GenericNamingRules.inspect("pom.xml", "com.atf:atf-reporting:1.0.0-j26").isEmpty());
        Assert.assertTrue(GenericNamingRules.inspect("src/main/java/com/atf/ui/Ui.java", "package com.atf.ui;").isEmpty());
    }

    @Test public void MavenScopeLeaksAreRejectedAtTheirDeclaration() throws Exception {
        String unsafe = "<project><dependencies><dependency><groupId>org.testng</groupId><artifactId>testng</artifactId></dependency></dependencies></project>";
        Assert.assertFalse(MavenRules.inspect("atf-tests", unsafe).isEmpty());
        Assert.assertTrue(MavenRules.inspect("atf-tests", unsafe.replace("</artifactId>", "</artifactId><scope>test</scope>")).isEmpty());
        String misplaced = unsafe.replace("org.testng", "com.microsoft.playwright").replace("testng", "playwright");
        Assert.assertTrue(MavenRules.inspect("atf-ui", misplaced).stream().anyMatch(row -> row.rule().equals("MAVEN-OWNER")));
        Assert.assertTrue(MavenRules.inspect("atf-playwright", misplaced).isEmpty());
    }

    @Test public void documentationRefusalsExplainTheCorrespondingRepair() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "docs-rules-").toAbsolutePath();
        String unsafe = "# Testing\n\nmvn verify\n\n```mermaid\nflowchart TD\nA --> B\n```\n\n[Source](missing.md)\n\n" + "Long explanation ".repeat(40);
        var findings = DocumentationRules.inspect(root, "README.md", unsafe);
        for (String rule : new String[]{"DOC-COMMAND", "DOC-DIRECTION", "DOC-LEGEND", "DOC-LINK", "DOC-READING"})
            Assert.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule)), rule);
        Assert.assertTrue(findings.stream().allMatch(row -> !row.hint().isBlank()));
        Files.writeString(root.resolve("source.md"), "# Source");
        String repaired = "# Testing\n\n```mermaid\nflowchart LR\nA --> B --> C\n```\n\nLegend: arrows show observations.\n\n[Source](source.md)\n\n<details>\n<summary>Commands</summary>\n\nmvn verify\n\n</details>";
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", repaired).isEmpty());
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", repaired.replace("<details>", "<details open>"))
                .stream().anyMatch(row -> row.rule().equals("DOC-DISCLOSURE")));
    }

    @Test public void englishTextAndChangedCommandsCannotBeAcceptedAsRomanianParity() {
        String en = "# Testing\n\nThe test strategy keeps evidence at its owner.\n\n```powershell\nmvn verify\n```\n\n[Source](source.md)\n";
        String ro = en.replace("# Testing", "# Testare").replace("The test strategy keeps evidence at its owner.", "Strategia păstrează dovezile la responsabilul lor.");
        Assert.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", ro)).isEmpty());
        Assert.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", en))
                .stream().anyMatch(row -> row.rule().equals("DOC-TRANSLATION")));
        Assert.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", ro.replace("mvn verify", "mvn test")))
                .stream().anyMatch(row -> row.rule().equals("DOC-PAIR")));
        Assert.assertFalse(TranslationRules.inspect(Map.of("Testing.md", en), Map.of()).isEmpty());
        String leftover = "This English explanation must also be translated even when another paragraph already contains Romanian characters and the document structure is otherwise correct.";
        Assert.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en + '\n' + leftover), Map.of("Testing.md", ro + '\n' + leftover))
                .stream().anyMatch(row -> row.observed().equals("An English prose block remains unchanged")));
    }

    @Test public void eachFlowNeedsItsOwnLegendAndAtLeastThreeNamedNodes() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "diagram-rules-").toAbsolutePath();
        for (String graph : new String[]{"A[Only actor]", "A --> B"}) {
            String text = "```mermaid\nflowchart LR\n" + graph + "\n```\n\nLegend: arrows show evidence.";
            Assert.assertTrue(DocumentationRules.inspect(root, "README.md", text).stream()
                    .anyMatch(row -> row.rule().equals("DOC-DIAGRAM-SIZE")));
        }
        String graph = "```mermaid\nflowchart LR\nA --> B --> C\n```\n\n";
        String first = graph + "Legend: arrows show execution.\n\n## Another flow\n\n";
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", first + graph).stream()
                .anyMatch(row -> row.rule().equals("DOC-LEGEND")));
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", first + graph + "Legend: arrows show publication.").isEmpty());
    }

    @Test public void literalDisclosureMarkupCannotHideAnUncollapsedRecipe() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "fence-rules-").toAbsolutePath();
        String example = "```html\n<details open>Example only</details>\n```\n\n";
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", example).isEmpty());
        String unsafe = "~~~html\n<details>\n~~~\n\n```powershell\nmvn verify\n```";
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", unsafe).stream()
                .anyMatch(row -> row.rule().equals("DOC-COMMAND")));
        String repaired = example + "<details>\n<summary>Commands</summary>\n\n```powershell\nmvn verify\n```\n\n</details>";
        Assert.assertTrue(DocumentationRules.inspect(root, "README.md", repaired).isEmpty());
    }
}
