package com.atf.governance;

import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class TechnologyRulesTest {
    @Test public void currentEvidenceNavigationCannotBeBorrowedFromHistoryOrHiddenExamples() {
        String current = "20261202-owner-qualified";
        String valid = "| Application | [Current](../../releases/" + current + "/README.md) | Native selection |";
        Assertions.assertTrue(TechnologyRules.currentEvidenceRoute(valid, current).isEmpty());
        for (String invalid : java.util.List.of(valid.replace(current, "20261201-previous"), "<!-- " + valid + " -->",
                "```markdown\n" + valid + "\n```", "`" + valid + "`",
                "<details>\n<summary>Example</summary>\n" + valid + "\n</details>")) {
            var findings = TechnologyRules.currentEvidenceRoute(invalid, current);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("DOC-CURRENT-EVIDENCE")
                    && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings.toString());
            Assertions.assertTrue(TechnologyRules.currentEvidenceRoute(valid, current).isEmpty());
        }
    }

    @Test public void selectedVersionsComeFromTheActualProjectAndPublicationModels() throws Exception {
        Path original = RunConfiguration.findRoot();
        Path fixture = Files.createTempDirectory(Path.of("target"), "technology-model-").toAbsolutePath();
        var originalVersions = TechnologyRules.selected(original);
        String root = Files.readString(original.resolve("pom.xml"));
        root = root.replace("<version>" + originalVersions.get("Playwright") + "</version>", "<version>2.0.0</version>");
        Files.writeString(fixture.resolve("pom.xml"), root);
        Files.createDirectories(fixture.resolve("lib"));
        String name = "lib/atf-reporting-" + originalVersions.get("Reporting") + ".pom";
        Files.writeString(fixture.resolve(name), Files.readString(original.resolve(name))
                .replace("<version>" + originalVersions.get("ExtentReports") + "</version>", "<version>6.0.0</version>")
                .replace("<jackson.version>" + originalVersions.get("Jackson") + "</jackson.version>", "<jackson.version>3.0.0</jackson.version>")
                .replace("<version>" + originalVersions.get("Jsoup") + "</version>", "<version>2.0.0</version>"));
        var changed = TechnologyRules.selected(fixture);
        Assertions.assertEquals("2.0.0", changed.get("Playwright"));
        Assertions.assertEquals("6.0.0", changed.get("ExtentReports"));
        Assertions.assertEquals("3.0.0", changed.get("Jackson"));
        Assertions.assertEquals("2.0.0", changed.get("Jsoup"));
        Assertions.assertEquals(originalVersions.get("Reporting"), changed.get("Reporting"));
        Assertions.assertEquals(originalVersions.get("JUnit"), changed.get("JUnit"), "The producer's test-only JUnit version is not the consumer runner.");
    }

    @Test public void missingStaleDuplicatedAndUnownedClaimsHaveActionableHints() throws Exception {
        var selected = TechnologyRules.selected(RunConfiguration.findRoot());
        String valid = catalog(selected);
        Assertions.assertTrue(TechnologyRules.inspect(valid, selected).isEmpty());
        for (String changed : new String[]{"# Framework", valid.replace(selected.get("Playwright"), "0.0.0"),
                valid + "\n| Java | 21 | Compilation | [Build](pom.xml) |", valid.replace("[Owner](pom.xml)", "Unlinked owner"),
                valid.replace("[Owner](atf-playwright/pom.xml)", "[Owner](atf-selenium/pom.xml)"),
                valid + "\n| Allure | none | Report | [Build](pom.xml) |", valid + "\nDefault reporting uses Allure."}) {
            var findings = TechnologyRules.inspect(changed, selected);
            Assertions.assertFalse(findings.isEmpty(), changed);
            Assertions.assertTrue(findings.stream().allMatch(row -> row.rule().equals("DOC-TECHNOLOGY") && !row.hint().isBlank()));
        }
    }

    @Test public void commentsExamplesAndOtherSectionsCannotSupplyTheTechnologyContract() throws Exception {
        var selected = TechnologyRules.selected(RunConfiguration.findRoot());
        String valid = catalog(selected);
        String java = valid.lines().filter(line -> line.startsWith("| Java |")).findFirst().orElseThrow();
        for (String changed : new String[]{"<!--\n" + valid + "\n-->", "~~~markdown\n" + valid + "\n~~~",
                "<details>\n<summary>Support</summary>\n" + valid + "\n</details>",
                valid.replace("<details>", "<details open>"), valid.replace("</details>", ""),
                valid.replace(java, "<!-- " + java + " -->"), valid.replace(java, "~~~text\n" + java + "\n~~~"),
                valid.replace(java, "") + "\n## Another owner\n\n" + java,
                valid.replace("runtime, reporting and verification", "Additional details"),
                valid.replace("| Java |", "| Other |"), valid + "\n<a id=\"technology-stack\"></a>"}) {
            var findings = TechnologyRules.inspect(changed, selected);
            Assertions.assertFalse(findings.isEmpty(), changed);
            Assertions.assertTrue(findings.stream().allMatch(row -> row.rule().equals("DOC-TECHNOLOGY")
                    && row.path().equals("README.md") && !row.hint().isBlank()), findings.toString());
        }
        Assertions.assertTrue(TechnologyRules.inspect("<!-- Not a section -->\n" + valid + "\n## Other\n\nLiteral supporting prose.", selected).isEmpty());
    }

    @Test public void orientationAndActiveFeedbackRoutesMustRemainVisibleBeforeDetail() {
        String valid = "# Framework\n\n## At a glance\n\nJUnit selects Playwright or Selenium and publishes Extent evidence.\n\n"
                + "## Details\n\n[Active feedback](docs/feedback/README.md)\n\n[Practices](docs/BestPractices.md)\n";
        Assertions.assertTrue(TechnologyRules.orientation(valid).isEmpty());
        for (String changed : new String[]{"<!--\n" + valid + "\n-->", "```markdown\n" + valid + "\n```",
                valid.replace("## At a glance", "## Execution"), valid.replace("Selenium", "another provider"),
                valid.replace("[Active feedback]", "[Accepted work]"), valid.replace("docs/BestPractices.md", "docs/Testing.md")}) {
            var findings = TechnologyRules.orientation(changed);
            Assertions.assertFalse(findings.isEmpty(), changed);
            Assertions.assertTrue(findings.stream().allMatch(row -> row.path().equals("README.md") && !row.hint().isBlank()), findings.toString());
        }
    }

    private static String catalog(Map<String,String> selected) {
        var text = new StringBuilder("<a id=\"technology-stack\"></a>\n\n## Technology stack\n\n<details>\n"
                + "<summary>Technology stack — runtime, reporting and verification</summary>\n\n"
                + "| Technology | Selection | Role | Owner |\n|---|---|---|---|\n");
        selected.forEach((name, version) -> text.append("| ").append(name).append(" | ").append(version).append(" | Selected contract | [Owner](")
                .append(TechnologyRules.owners(selected).get(name)).append(") |\n"));
        return text.append("\n</details>\n").toString();
    }

    @Test public void visibleReadingRoutesFollowTheActualGuideInventoryAndRejectDecorativeLinks() {
        String root = "# Framework\n\n[Map](docs/README.md)\n";
        String index = "# Documentation\n\n| Decision | Owner |\n|---|---|\n| Verify | [Testing](Testing.md) |\n";
        Assertions.assertTrue(TechnologyRules.readingRoutes(root, index, java.util.List.of("Testing.md")).isEmpty());
        for (String hidden : new String[]{"<!-- " + index + " -->", "```markdown\n" + index + "```\n",
                "<details>\n<summary>Support</summary>\n" + index + "</details>", "`[Testing](Testing.md)`"}) {
            var findings = TechnologyRules.readingRoutes(root, hidden, java.util.List.of("Testing.md"));
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("DOC-GUIDE-ROUTE")
                    && row.path().equals("docs/README.md") && row.hint().contains("Recheck:")), findings.toString());
        }
        Assertions.assertTrue(TechnologyRules.readingRoutes(root, index, java.util.List.of("Testing.md", "NewGuide.md"))
                .stream().anyMatch(row -> row.observed().contains("NewGuide.md")));
        Assertions.assertTrue(TechnologyRules.readingRoutes("`[Map](docs/README.md)`", index, java.util.List.of("Testing.md"))
                .stream().anyMatch(row -> row.rule().equals("DOC-DOCS-ROUTE")));
        Assertions.assertTrue(TechnologyRules.readingRoutes(root, index + "\n[New](NewGuide.md)", java.util.List.of("Testing.md", "NewGuide.md")).isEmpty());
    }
}
