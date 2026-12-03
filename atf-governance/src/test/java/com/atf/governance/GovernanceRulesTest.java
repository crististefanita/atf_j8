package com.atf.governance;

import atf.governance.documentation.profiled.TextIdentityRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class GovernanceRulesTest {
    @Test public void runnerMemoryRefusalsRejectMissingOversizedAndOverriddenLimits() throws Exception {
        String template = "<project><properties><atf.test.heap.max>512m</atf.test.heap.max></properties><build><pluginManagement><plugins>"
                + "<plugin><artifactId>maven-surefire-plugin</artifactId><configuration><argLine>%s</argLine>"
                + "<forkCount>%s</forkCount></configuration></plugin></plugins></pluginManagement></build></project>";
        Assertions.assertTrue(MavenRules.runnerMemory(template.formatted("-Xmx${atf.test.heap.max}", "1")).isEmpty());
        for (String[] row : new String[][]{{"", "1"}, {"-Xmx2048m", "1"}, {"-Xmx512m -Xmx4096m", "1"},
                {"-Xmx512m", "2"}, {"-Xmx0m", "1"}}) {
            var findings = MavenRules.runnerMemory(template.formatted(row[0], row[1]));
            Assertions.assertTrue(findings.stream().anyMatch(f -> f.rule().equals("JUNIT-MEMORY")
                    && f.path().equals("pom.xml") && !f.hint().isBlank()));
        }
    }

    @Test public void runnerAndImportBoundariesRejectRealDeclarationsAndAcceptTheirRepair() throws Exception {
        var oldRunner = BoundaryRules.inspect("atf-ui", "atf-ui/src/test/java/com/atf/ui/Probe.java",
                "package com.atf.ui; import org.testng.annotations.Test; class Probe {}");
        Assertions.assertTrue(oldRunner.stream().anyMatch(row -> row.rule().equals("RUNNER-JUPITER")
                && row.path().endsWith("Probe.java") && row.hint().contains("assertion order")));
        var delayed = BoundaryRules.inspect("atf-ui", "Probe.java",
                "package com.atf.ui;\n\nimport org.testng.annotations.Test;\nclass Probe {}");
        Assertions.assertTrue(delayed.stream().anyMatch(row -> row.rule().equals("RUNNER-JUPITER") && row.observed().contains("line 3")));
        var misplaced = BoundaryRules.inspect("atf-ui", "atf-ui/src/main/java/com/atf/ui/Probe.java",
                "package com.atf.ui; import org.junit.jupiter.api.Test; class Probe {}");
        Assertions.assertTrue(misplaced.stream().anyMatch(row -> row.rule().equals("RUNNER-OWNER")));
        var wildcard = BoundaryRules.inspect("atf-junit", "Probe.java",
                "package com.atf.junit; import static org.junit.jupiter.api.Assertions.*; class Probe {}");
        Assertions.assertTrue(wildcard.stream().anyMatch(row -> row.rule().equals("IMPORT-EXPLICIT")));
        String repeated = "package com.atf.ui; import java.util.List; import java.util.List; class Probe {}";
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Probe.java", repeated).stream()
                .anyMatch(row -> row.rule().equals("IMPORT-DUPLICATE") && row.path().equals("Probe.java") && !row.hint().isBlank()));
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Probe.java",
                repeated.replace("import java.util.List; import java.util.List;", "import java.util.List;")).isEmpty());
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Probe.java",
                "package com.atf.ui; /* import org.testng.annotations.Test; */ class Probe { String sample = \"org.testng.TestNG\"; }").isEmpty());
        Assertions.assertTrue(BoundaryRules.inspect("atf-junit", "Probe.java",
                "package com.atf.junit; import org.junit.jupiter.api.extension.ExtendWith; class Probe {}").isEmpty());
    }

    @Test public void runnerDependencyScopesRejectLegacyAndEngineLeaks() throws Exception {
        String template = "<project><dependencies><dependency><groupId>%s</groupId><artifactId>%s</artifactId><scope>%s</scope></dependency></dependencies></project>";
        for (String[] row : new String[][]{{"org.testng", "testng", "test"}, {"org.junit.vintage", "junit-vintage-engine", "test"},
                {"org.junit.platform", "junit-platform-launcher", "compile"}, {"org.junit.jupiter", "junit-jupiter-engine", "runtime"}}) {
            var findings = MavenRules.inspect("atf-junit", template.formatted(row[0], row[1], row[2]));
            Assertions.assertTrue(findings.stream().anyMatch(f -> f.rule().equals("MAVEN-OWNER")
                    && f.path().equals("atf-junit/pom.xml") && !f.hint().isBlank()));
        }
        Assertions.assertTrue(MavenRules.inspect("atf-junit", template.formatted("org.junit.jupiter", "junit-jupiter-api", "compile")).isEmpty());
        Assertions.assertTrue(MavenRules.inspect("atf-core", template.formatted("org.junit.jupiter", "junit-jupiter", "test")).isEmpty());
    }

    @Test public void aNumberedIdentityIsRejectedWhilePublishedVersionsRemainValid() {
        String numbered = "atf." + 'j' + 7;
        String sourcePath = "src/main/java/com/atf/ui/Ui.java";
        var forbidden = GovernanceProfiles.NUMBERED_IDENTITY;
        Assertions.assertEquals(List.of(numbered), TextIdentityRules.inspect(
                sourcePath, "package " + numbered + ".ui;", forbidden, false));
        Assertions.assertTrue(TextIdentityRules.inspect("pom.xml", "com.atf:atf-reporting:1.0.0-j26", forbidden, false).isEmpty());
        Assertions.assertTrue(TextIdentityRules.inspect(sourcePath, "package com.atf.ui;", forbidden, false).isEmpty());
        Assertions.assertTrue(TextIdentityRules.inspect("README.md",
                "[Reference](https://github.com/example/atf_" + 'j' + 1 + "/docs/Contract.md)", forbidden, true).isEmpty(),
                "An external reference is not this consumer's package or document identity.");
        Assertions.assertEquals(List.of(numbered), TextIdentityRules.inspect("README.md", "# " + numbered, forbidden, true));
    }

    @Test public void MavenScopeLeaksAreRejectedAtTheirDeclaration() throws Exception {
        String unsafe = "<project><dependencies><dependency><groupId>org.junit.jupiter</groupId><artifactId>junit-jupiter-api</artifactId></dependency></dependencies></project>";
        Assertions.assertFalse(MavenRules.inspect("atf-shop", unsafe).isEmpty());
        Assertions.assertTrue(MavenRules.inspect("atf-shop", unsafe.replace("</artifactId>", "</artifactId><scope>test</scope>")).isEmpty());
        String misplaced = unsafe.replace("org.junit.jupiter", "com.microsoft.playwright").replace("junit-jupiter-api", "playwright");
        Assertions.assertTrue(MavenRules.inspect("atf-ui", misplaced).stream().anyMatch(row -> row.rule().equals("MAVEN-OWNER")));
        Assertions.assertTrue(MavenRules.inspect("atf-playwright", misplaced).isEmpty());
    }

    @Test public void documentationRefusalsExplainTheCorrespondingRepair() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "docs-rules-").toAbsolutePath();
        String unsafe = "# Testing\n\nmvn verify\n\n```mermaid\nflowchart TD\nA --> B\n```\n\n[Source](missing.md)\n\n" + "Long explanation ".repeat(40);
        var findings = DocumentationRules.inspect(root, "README.md", unsafe);
        for (String rule : new String[]{"DOC-COMMAND", "DOC-DIRECTION", "DOC-LEGEND", "DOC-LINK", "DOC-READING"})
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule)), rule);
        Assertions.assertTrue(findings.stream().allMatch(row -> !row.hint().isBlank()));
        Files.writeString(root.resolve("source.md"), "# Source");
        String repaired = "# Testing\n\n```mermaid\nflowchart LR\nA --> B --> C\n```\n\n" + legend()
                + "\n<details>\n<summary>References</summary>\n\n[Source](source.md)\n\n</details>\n\n<details>\n<summary>Commands</summary>\n\nmvn verify\n\n</details>";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repaired).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repaired.replace("<details>", "<details open>"))
                .stream().anyMatch(row -> row.rule().equals("DOC-DISCLOSURE")));
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "Technical recipes stay collapsed.\n\nmvn verify\n")
                .stream().anyMatch(row -> row.rule().equals("DOC-COMMAND")), "A reassuring sentence cannot replace an actual closed recipe.");
    }

    @Test public void englishTextAndChangedCommandsCannotBeAcceptedAsRomanianParity() {
        String en = "# Testing\n\nThe test strategy keeps evidence at its owner.\n\n```powershell\nmvn verify\n```\n\n[Source](source.md)\n";
        String ro = en.replace("# Testing", "# Testare").replace("The test strategy keeps evidence at its owner.", "Strategia păstrează dovezile la responsabilul lor.");
        Assertions.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", ro)).isEmpty());
        Assertions.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", en))
                .stream().anyMatch(row -> row.rule().equals("DOC-TRANSLATION")));
        Assertions.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en), Map.of("Testing.md", ro.replace("mvn verify", "mvn test")))
                .stream().anyMatch(row -> row.rule().equals("DOC-PAIR")));
        Assertions.assertFalse(TranslationRules.inspect(Map.of("Testing.md", en), Map.of()).isEmpty());
        String leftover = "This English explanation must also be translated even when another paragraph already contains Romanian characters and the document structure is otherwise correct.";
        Assertions.assertTrue(TranslationRules.inspect(Map.of("Testing.md", en + '\n' + leftover), Map.of("Testing.md", ro + '\n' + leftover))
                .stream().anyMatch(row -> row.observed().equals("An English prose block remains unchanged")));
    }

    @Test public void eachFlowNeedsItsOwnLegendAndAtLeastThreeNamedNodes() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "diagram-rules-").toAbsolutePath();
        Files.writeString(root.resolve("source.md"), "# Source");
        String references = "\n\n<details>\n<summary>References</summary>\n\n[Source](source.md)\n\n</details>";
        for (String graph : new String[]{"A[Only actor]", "A --> B"}) {
            String text = "```mermaid\nflowchart LR\n" + graph + "\n```\n\n" + legend() + references;
            Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", text).stream()
                    .anyMatch(row -> row.rule().equals("DOC-DIAGRAM-SIZE")));
        }
        String graph = "```mermaid\nflowchart LR\nA --> B --> C\n```\n\n";
        String first = graph + legend() + references + "\n\n## Another flow\n\n";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", first + graph).stream()
                .anyMatch(row -> row.rule().equals("DOC-LEGEND")));
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", first + graph + legend() + references).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", graph + legend()).stream()
                .anyMatch(row -> row.rule().equals("DOC-REFERENCES") && !row.hint().isBlank()));
        String repeated = graph.replace("A --> B --> C", "A --> B\nA --> B\nC[Decorative node]");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repeated + legend() + references).stream()
                .anyMatch(row -> row.rule().equals("DOC-DIAGRAM-RELATIONS")));
    }

    @Test public void literalDisclosureMarkupCannotHideAnUncollapsedRecipe() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "fence-rules-").toAbsolutePath();
        String example = "```html\n<details open>Example only</details>\n```\n\n";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", example).isEmpty());
        String unsafe = "~~~html\n<details>\n~~~\n\n```powershell\nmvn verify\n```";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", unsafe).stream()
                .anyMatch(row -> row.rule().equals("DOC-COMMAND")));
        String repaired = example + "<details>\n<summary>Commands</summary>\n\n```powershell\nmvn verify\n```\n\n</details>";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repaired).isEmpty());
    }

    private static String legend() {
        return "<details>\n<summary>Legend</summary>\n\n- Arrows connect observations and proof.\n- Independent expectations own the verdict.\n\n</details>\n";
    }
}
