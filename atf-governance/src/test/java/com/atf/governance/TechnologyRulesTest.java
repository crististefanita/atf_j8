package com.atf.governance;

import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class TechnologyRulesTest {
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
                .replace("<version>" + originalVersions.get("ExtentReports") + "</version>", "<version>6.0.0</version>"));
        var changed = TechnologyRules.selected(fixture);
        Assertions.assertEquals("2.0.0", changed.get("Playwright"));
        Assertions.assertEquals("6.0.0", changed.get("ExtentReports"));
        Assertions.assertEquals(originalVersions.get("Reporting"), changed.get("Reporting"));
    }

    @Test public void missingStaleDuplicatedAndUnownedClaimsHaveActionableHints() throws Exception {
        var selected = TechnologyRules.selected(RunConfiguration.findRoot());
        String valid = catalog(selected);
        Assertions.assertTrue(TechnologyRules.inspect(valid, selected).isEmpty());
        for (String changed : new String[]{"# Framework", valid.replace(selected.get("Playwright"), "0.0.0"),
                valid + "\n| Java | 21 | Compilation | [Build](pom.xml) |", valid.replace("[Owner](pom.xml)", "Unlinked owner"),
                valid.replace("[Owner](atf-playwright/README.md)", "[Owner](atf-selenium/README.md)"),
                valid + "\n| Allure | none | Report | [Build](pom.xml) |"}) {
            var findings = TechnologyRules.inspect(changed, selected);
            Assertions.assertFalse(findings.isEmpty(), changed);
            Assertions.assertTrue(findings.stream().allMatch(row -> row.rule().equals("DOC-TECHNOLOGY") && !row.hint().isBlank()));
        }
    }

    private static String catalog(Map<String,String> selected) {
        var text = new StringBuilder("<a id=\"technology-stack\"></a>\n\n## Technologies\n\n| Technology | Selection | Role | Owner |\n|---|---|---|---|\n");
        selected.forEach((name, version) -> text.append("| ").append(name).append(" | ").append(version).append(" | Selected contract | [Owner](")
                .append(TechnologyRules.owners(selected).get(name)).append(") |\n"));
        return text.toString();
    }
}
