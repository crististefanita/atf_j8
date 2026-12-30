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
    private static final String STRATEGY = "docs/testing/ATF_TestingStrategy.md";
    private static final String INVENTORY = "docs/testing/README.md";
    private static final String RETIRED_GUIDE = "docs/testing/ATF_TestingGuide.md";

    @Test
    void activeReferencesRequireVerifiedLocalProvenance(@org.junit.jupiter.api.io.TempDir java.nio.file.Path proof) throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        var git = new ProcessBuilder("git", "config", "--get", "remote.origin.url")
                .directory(root.toFile()).redirectErrorStream(true).start();
        if (!git.waitFor(10, java.util.concurrent.TimeUnit.SECONDS)) {
            git.destroyForcibly();
            throw new AssertionError("Git origin lookup timed out");
        }
        String origin = new String(git.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).strip();
        Assertions.assertEquals(0, git.exitValue(), "Use a Git checkout with its original repository remote");
        var repository = java.util.regex.Pattern.compile(
                "(?:https://github\\.com/|ssh://git@github\\.com/|git@github\\.com:)([\\w.-]+)/([\\w.-]+?)(?:\\.git)?")
                .matcher(origin);
        Assertions.assertTrue(repository.matches(), "Use the project's GitHub origin for documentation provenance");
        checkDocumentationTool(proof, "project-documents", repository.group(2), repository.group(1));
    }

    @Test
    void testLevelMatrixMatchesNativeWitnesses(@org.junit.jupiter.api.io.TempDir java.nio.file.Path proof) throws Exception {
        checkDocumentationTool(proof, "test-matrix");
    }

    private void checkDocumentationTool(java.nio.file.Path proof, String command, String... options) throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        var receipt = proof.resolve(command + ".json");
        var arguments = new ArrayList<>(java.util.List.of("node",
                root.resolve("config/atf-governance-tools/atf-governance-kit-1.0.0-g2-t6-tools-loader.mjs").toString(), command, root.toString()));
        arguments.addAll(java.util.List.of(options));
        var process = new ProcessBuilder(arguments)
                .directory(root.toFile()).redirectErrorStream(true).redirectOutput(receipt.toFile()).start();
        try {
            if (!process.waitFor(60, java.util.concurrent.TimeUnit.SECONDS)) {
                throw new AssertionError("Native documentation rule timed out: " + command);
            }
            if (process.exitValue() != 0) throw new AssertionError(Files.readString(receipt));
        } finally {
            if (process.isAlive()) process.destroyForcibly();
        }
    }

    @Test public void lifecycleAdmissionChecksBothPublishedLanguages() {
        var english = "lifecycle schema `2` or `3` with `releaseStatus: RELEASED`";
        var romanian = "Schema de ciclu de viață `2` sau `3` cere `releaseStatus: RELEASED`";
        var qualification = " [Limits](Performance.md#qualification-limits)";

        Assertions.assertTrue(TestingDocumentationRules.lifecycleAdmission(
                MarkdownSource.parse(english + qualification)).isEmpty());
        Assertions.assertTrue(TestingDocumentationRules.lifecycleAdmission(
                MarkdownSource.parse(romanian + qualification)).isEmpty());
        Assertions.assertEquals("DOC-LIFECYCLE-ADMISSION", TestingDocumentationRules.lifecycleAdmission(
                MarkdownSource.parse(romanian.replace("`3`", "`4`") + qualification)).getFirst().code());
        Assertions.assertEquals("DOC-LIFECYCLE-ADMISSION", TestingDocumentationRules.lifecycleAdmission(
                MarkdownSource.parse(romanian.replace("RELEASED", "FAILED") + qualification)).getFirst().code());
        Assertions.assertEquals("DOC-LIFECYCLE-ADMISSION", TestingDocumentationRules.lifecycleAdmission(
                MarkdownSource.parse(romanian)).getFirst().code());
    }

    @Test public void actualTestingGuidesKeepOneOwnerAndExplainResultsRatherThanRunCounts() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot(); var documents = new HashMap<String,String>();
        for (String path : new String[]{"README.md", "docs/README.md", INVENTORY, STRATEGY, "docs/testing/Results.md", RETIRED_GUIDE, "docs/Testing.md"})
            if (java.nio.file.Files.isRegularFile(root.resolve(path))) documents.put(path, java.nio.file.Files.readString(root.resolve(path)));
        var findings = TestingDocumentationRules.inspect(documents);
        Assertions.assertTrue(findings.isEmpty(), findings::toString);
        var strategy = MarkdownSource.parse(documents.get(STRATEGY));
        var matrix = strategy.tables().stream().filter(table -> table.rows().getFirst().size() == 6).findFirst().orElseThrow();
        var modules = matrix.rows().stream().skip(1).map(row -> row.getFirst())
                .filter(cell -> !cell.matches(":?-+:?"))
                .map(cell -> cell.replaceFirst("^\\[([^]]+)]\\(.*$", "$1")).sorted().toList();
        Assertions.assertEquals(ConsumerGovernancePolicy.MODULES.stream().sorted().toList(), modules,
                "DOC-TEST-MATRIX: list each Maven module exactly once with its declared verification levels.");
        Assertions.assertFalse(Files.exists(root.resolve("docs/testing/ATF_TestingGuide.html"))
                || Files.exists(root.resolve("docs/testing/ATF_TestingStrategy.html")),
                "DOC-TESTING-OWNER: Repair hint: keep the strategy in Markdown and use HTML for Extent evidence.");
    }

    @Test public void missingProofRoutesAndAnUnstableCountAreRejectedThenRepaired() {
        var valid = new HashMap<>(Map.of("README.md", "[Strategy](docs/testing/README.md)", "docs/README.md", "[Strategy](testing/README.md)",
                INVENTORY, """
                        Playwright Selenium UI_ONLY UI_API [Outcomes](Results.md) [Strategy](ATF_TestingStrategy.md)
                        [Choose](ATF_TestingStrategy.md#choose-test-level) [UI proof](ATF_TestingStrategy.md#ui-operation-proof)
                        ```mermaid
                        flowchart LR
                        Shop --> Mode
                        Mode -->|UI_ONLY| UiFacts
                        Mode -->|UI_API| ApiFacts
                        UiFacts --> Verdict
                        ApiFacts --> Verdict
                        Verdict --> Report
                        ```
                        """,
                STRATEGY, "# Testing strategy\n\n<a id=\"choose-test-level\"></a>\n\n[Inventory](README.md)",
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
        String original = valid.remove(STRATEGY);
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream()
                .anyMatch(row -> row.contains("Restore " + STRATEGY)));
        valid.put(STRATEGY, original.replace("<a id=\"choose-test-level\"></a>", ""));
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream()
                .anyMatch(row -> row.contains("Keep one visible choose-test-level anchor")));
        valid.put(STRATEGY, original);

        String inventory = valid.get(INVENTORY);
        String criteria = "[Choose](ATF_TestingStrategy.md#choose-test-level)";
        String withoutCriteria = inventory.replace(criteria + " ", "");
        String hiddenCriteria = withoutCriteria + "\n<details>\n<summary>Example</summary>\n\n" + criteria + "\n\n</details>";
        for (String invalid : java.util.List.of(withoutCriteria, hiddenCriteria)) {
            valid.put(INVENTORY, invalid);
            var findings = TestingDocumentationRules.inspect(valid);
            Assertions.assertEquals(1, findings.size(), findings::toString);
            Assertions.assertTrue(findings.getFirst().contains(
                    "Route " + INVENTORY + " to ATF_TestingStrategy.md#choose-test-level"), findings::toString);
        }
        valid.put(INVENTORY, inventory.replace("(ATF_TestingStrategy.md)", "(old-strategy.md)"));
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream()
                .anyMatch(row -> row.contains("Route " + INVENTORY + " to ATF_TestingStrategy.md")));
        valid.put(INVENTORY, inventory);
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());

        valid.put(RETIRED_GUIDE, "# Competing guide");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream()
                .anyMatch(row -> row.contains("Remove the competing guide " + RETIRED_GUIDE)));
        valid.remove(RETIRED_GUIDE);
        valid.put("docs/Testing.md", "Competing owner");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("competing")));
        valid.remove("docs/Testing.md"); valid.put("docs/testing/Results.md", valid.get("docs/testing/Results.md") + " 161 tests");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().anyMatch(row -> row.contains("run counts")));
        valid.put("docs/testing/Results.md", "PASS FAIL SKIP Extent GIVEN WHEN THEN RESULT");
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).isEmpty());
        valid.remove(INVENTORY);
        Assertions.assertTrue(TestingDocumentationRules.inspect(valid).stream().allMatch(row -> row.contains("Repair hint:") && row.contains("Owner:") && row.contains("Recheck:")));
    }


    @Test
    public void evidenceModesCannotBeMergedOrBypassComparison() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        String inventory = Files.readString(root.resolve(INVENTORY));
        Assertions.assertEquals(java.util.List.of(), evidenceFindings(inventory));
        for (String invalid : java.util.List.of(
                inventory.replace("|UI_API| ApiFacts", "|UI_API| UiFacts"),
                inventory.replace("|UI_ONLY| UiFacts", "|UI_ONLY| ApiFacts"),
                inventory.replaceAll("(?m)^    ApiFacts -->.+ Verdict$", "    ApiFacts -->|publishes| Report"))) {
            Assertions.assertNotEquals(inventory, invalid, "The mutation must change the documented route.");
            var findings = evidenceFindings(invalid);
            Assertions.assertEquals(1, findings.size(), findings.toString());
            Assertions.assertTrue(findings.getFirst().contains("DOC-TEST-EVIDENCE-LANES")
                    && findings.getFirst().contains("Repair hint:"), findings.toString());
        }
    }

    private static java.util.List<String> evidenceFindings(String source) {
        return TestingDocumentationRules.evidenceDiagram(MarkdownSource.parse(source));
    }

    @Test public void strategyRoutesEachOptInToItsNativeOwnerAndRejectsDrift() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        String strategy = Files.readString(root.resolve(STRATEGY));
        Assertions.assertEquals(java.util.List.of(), selectionFindings(strategy),
                "DOC-TEST-SELECTION: Repair hint: link matrix lanes to their native Maven selections.");
        Assertions.assertEquals(java.util.List.of("atf-shop"), selectionFindings(strategy.replace(
                "[Shop](#native-selections)", "Shop")));
        Assertions.assertEquals(java.util.List.of("*BrowserComponentIT"), selectionFindings(strategy.replace(
                "(../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java)", "(README.md)")));

        var pom = atf.governance.maven.MavenProject.read(root.resolve("atf-shop/pom.xml"));
        var profiles = pom.document().getElementsByTagNameNS("*", "profile");
        var includes = new java.util.ArrayList<String>();
        for (int index = 0; index < profiles.getLength(); index++) {
            var profile = (org.w3c.dom.Element) profiles.item(index);
            var ids = profile.getElementsByTagNameNS("*", "id");
            if (ids.getLength() != 1 || !ids.item(0).getTextContent().strip().equals("ui")) continue;
            var plugins = profile.getElementsByTagNameNS("*", "plugin");
            for (int pluginIndex = 0; pluginIndex < plugins.getLength(); pluginIndex++) {
                var plugin = (org.w3c.dom.Element) plugins.item(pluginIndex);
                var artifact = plugin.getElementsByTagNameNS("*", "artifactId");
                if (artifact.getLength() != 1 || !artifact.item(0).getTextContent().equals("maven-surefire-plugin")) continue;
                var sources = plugin.getElementsByTagNameNS("*", "include");
                for (int item = 0; item < sources.getLength(); item++) includes.add(sources.item(item).getTextContent().strip());
            }
        }
        Assertions.assertEquals(java.util.List.of("**/*Test.java", "**/*UiIT.java"), includes,
                "DOC-TEST-SELECTION: Repair hint: keep regular Shop tests and add only native UI ITs in the ui profile.");
    }

    private static java.util.List<String> selectionFindings(String strategy) {
        var visible = MarkdownSource.parse(strategy).lines().stream().filter(line -> line.depth() == 0)
                .map(MarkdownSource.Line::text).toList();
        var tables = MarkdownSource.parse(String.join("\n", visible)).tables();
        var findings = new java.util.ArrayList<String>();
        var rows = tables.stream().flatMap(table -> table.rows().stream()).toList();
        var lanes = Map.of("atf-playwright", "[Local](#native-selections)", "atf-selenium", "[Local](#native-selections)",
                "atf-shop", "[Shop](#native-selections)");
        for (var lane : new java.util.TreeMap<>(lanes).entrySet()) {
            int column = lane.getKey().equals("atf-shop") ? 4 : 3;
            var owned = rows.stream().filter(row -> row.size() == 6 && row.getFirst().startsWith("[" + lane.getKey() + "]")).toList();
            if (owned.size() != 1 || !owned.getFirst().get(column).equals(lane.getValue())) findings.add(lane.getKey());
        }
        var selected = rows.stream().filter(row -> row.size() == 3).toList();
        if (selected.stream().filter(row -> row.get(1).endsWith("](../../pom.xml)")).count() != 1) findings.add("default");
        if (selected.stream().filter(row -> row.get(1).contains("\u0060ui\u0060")
                && row.get(1).endsWith("](../../atf-shop/pom.xml)")).count() != 1) findings.add("ui");
        String browser = "\u0060*BrowserComponentIT\u0060";
        var providers = selected.stream().filter(row -> row.get(1).equals(browser)).toList();
        if (providers.size() != 1 || !providers.getFirst().get(2).contains(
                "(../../atf-playwright/src/test/java/com/atf/playwright/PlaywrightBrowserComponentIT.java)")
                || !providers.getFirst().get(2).contains(
                "(../../atf-selenium/src/test/java/com/atf/selenium/SeleniumBrowserComponentIT.java)"))
            findings.add("*BrowserComponentIT");
        return java.util.List.copyOf(findings);
    }

    @Test public void everyCurrentUiPortMethodHasOneOwnedProofRow() throws Exception {
        var root = com.atf.core.RunConfiguration.findRoot();
        var source = Files.readString(root.resolve("atf-ui/src/main/java/com/atf/ui/UiEngine.java"));
        var port = (ClassTree) JavaSourceFacts.parse(source).tree().getTypeDecls().getFirst();
        var operations = new HashSet<>(Set.of("await"));
        for (var member : port.getMembers()) if (member instanceof MethodTree method
                && !method.getModifiers().getFlags().contains(Modifier.STATIC)
                && !method.getModifiers().getFlags().contains(Modifier.PRIVATE)) operations.add(method.getName().toString());
        String strategy = Files.readString(root.resolve(STRATEGY));
        String shopSource = "../../atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java";
        String componentSource = "atf-ui/src/test/java/com/atf/ui/UiContractTest.java";
        Assertions.assertTrue(Files.isRegularFile(root.resolve(componentSource)));
        var borrowedStrategy = new ArrayList<>(strategy.lines().toList());
        int row = IntStream.range(0, borrowedStrategy.size())
                .filter(index -> borrowedStrategy.get(index).startsWith("| \u0060") && borrowedStrategy.get(index).contains(shopSource))
                .findFirst().orElseThrow();
        borrowedStrategy.set(row, borrowedStrategy.get(row).replace(shopSource, "../../" + componentSource));
        var borrowed = TestingDocumentationRules.uiOperationProof(root, String.join("\n", borrowedStrategy), operations);
        Assertions.assertEquals(1, borrowed.size(), borrowed.toString());
        Assertions.assertTrue(borrowed.getFirst().startsWith("DOC-UI-PROOF at " + STRATEGY + ":" + (row + 1) + " | ")
                && borrowed.getFirst().contains("Link an existing Shop E2E test source")
                && borrowed.getFirst().contains("Owner: " + STRATEGY) && borrowed.getFirst().contains("Recheck:"),
                borrowed::toString);
        var missingStrategy = new ArrayList<>(strategy.lines().toList());
        var cells = missingStrategy.get(row).split("\\|", -1);
        cells[2] = " Component proof missing ";
        missingStrategy.set(row, String.join("|", cells));
        var missing = TestingDocumentationRules.uiOperationProof(root, String.join("\n", missingStrategy), operations);
        Assertions.assertEquals(1, missing.size(), missing.toString());
        Assertions.assertTrue(missing.getFirst().startsWith("DOC-UI-PROOF at " + STRATEGY + ":" + (row + 1) + " | ")
                && missing.getFirst().contains("Link a component test source") && missing.getFirst().contains("navigate"), missing::toString);
        var repaired = TestingDocumentationRules.uiOperationProof(root, strategy, operations);
        Assertions.assertTrue(repaired.isEmpty(), repaired.toString());
    }
}
