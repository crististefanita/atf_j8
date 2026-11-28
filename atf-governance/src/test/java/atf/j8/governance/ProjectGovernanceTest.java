package atf.j8.governance;

import atf.j8.core.RunConfiguration;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.List;
import org.testng.Assert;
import org.testng.annotations.Test;

public final class ProjectGovernanceTest {
    private static final List<String> MODULES = List.of("atf-core", "atf-ui", "atf-playwright", "atf-selenium",
            "atf-reporting", "atf-testng", "atf-tests", "atf-governance");

    @Test public void ownedProductionSourcesRespectPackageAndSdkBoundaries() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        for (String module : MODULES) {
            Path java = root.resolve(module + "/src/main/java");
            if (!Files.isDirectory(java)) continue;
            try (var files = Files.walk(java)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList())
                    findings.addAll(BoundaryRules.inspect(module, root.relativize(file).toString(), Files.readString(file)));
            }
        }
        Assert.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void negativeBoundariesHaveOwnedHintsAndARealRepair() throws Exception {
        var wrong = BoundaryRules.inspect("atf-ui", "Ui.java", "package atf.j8.ui; class Ui { org.openqa.selenium.WebDriver driver; }");
        Assert.assertTrue(wrong.stream().anyMatch(finding -> finding.rule().equals("SDK-OWNER")));
        Assert.assertTrue(wrong.stream().allMatch(finding -> !finding.hint().isBlank()));
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package atf.j8.ui; class Ui { String example = \"org.openqa.selenium.WebDriver\"; }").isEmpty());
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package atf.j8.ui; class Ui {}").isEmpty());
        Assert.assertTrue(BoundaryRules.inspect("atf-reporting", "Copy.java", "package atf.reporting; class Copy {}")
                .stream().anyMatch(finding -> finding.rule().equals("LIBRARY-SOURCE")));
        String comment = "package atf.j8.ui; // Observa" + (char)0x021b + "ie\nclass Ui {}";
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", comment).stream().anyMatch(finding -> finding.rule().equals("CODE-ENGLISH")));
        String localizedData = "package atf.j8.ui; class Ui { String data = \"" + ((char)0x021b + "x").repeat(15_000) + "\"; }";
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", localizedData).isEmpty(),
                "Repair hint: analyze literal source spans with the Java parser; long product data must not exhaust a regex stack.");
    }

    @Test public void thePhysicalReportingPairMatchesItsRecordedProvenance() throws Exception {
        Path root = RunConfiguration.findRoot(); var libraries = new ObjectMapper().readTree(root.resolve("library-provenance.json").toFile()).path("libraries");
        Assert.assertEquals(libraries.size(), 1, "Repair hint: J8 consumes only the standalone Reporting pair.");
        var library = libraries.get(0);
        for (String kind : List.of("jar", "pom")) {
            byte[] bytes = Files.readAllBytes(root.resolve(library.path(kind).asText()));
            String actual = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            Assert.assertEquals(actual, library.path(kind + "Sha256").asText(), "Repair hint: restore the published pair; do not repin an unexplained binary.");
        }
        try (var jar = new java.util.jar.JarFile(root.resolve(library.path("jar").asText()).toFile())) {
            Assert.assertNotNull(jar.getEntry("atf/reporting/ui/UiExtentReportSession.class"));
            Assert.assertTrue(jar.stream().noneMatch(entry -> entry.getName().startsWith("atf/j8/")));
        }
        Assert.assertTrue(Files.readString(root.resolve("atf.yaml")).contains("assertionMaxDisplayCharacters: 240"),
                "Repair hint: preserve the library's 240-character default preview; full values belong in the audit.");
        Path loaded = Path.of(atf.reporting.ui.UiExtentReportSession.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Assert.assertTrue(Files.isRegularFile(loaded), "LIBRARY-ORIGIN: Repair hint: load the published JAR, not a copied classes directory.");
        Assert.assertEquals(java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(loaded))),
                library.path("jarSha256").asText(), "LIBRARY-ORIGIN: Repair hint: the runtime JAR must match the recorded local pair.");
        Assert.expectThrows(ClassNotFoundException.class, () -> Class.forName("org.junit.jupiter.api.Test"));
    }

    @Test public void applicationTestsUseOneNeutralScenarioForBothEngines() throws Exception {
        String source = Files.readString(RunConfiguration.findRoot().resolve("atf-tests/src/test/java/atf/j8/tests/ui/CatalogUiIT.java"));
        Assert.assertFalse(source.contains("org.openqa.selenium")); Assert.assertFalse(source.contains("com.microsoft.playwright"));
        Assert.assertFalse(source.matches("(?s).*\\b(?:if|switch)\\s*\\(.*"), "Repair hint: put engine variation behind UiEngineProvider, not in the business test.");
        Assert.assertTrue(source.contains("expectSelectedName(selected)"));
    }

    @Test public void documentationKeepsOwnerRoutesLegendsAndCollapsedCommands() throws Exception {
        Path root = RunConfiguration.findRoot();
        for (String module : MODULES) Assert.assertTrue(Files.isRegularFile(root.resolve(module + "/README.md")), "Repair hint: document the owner " + module);
        try (var walk = Files.walk(root)) {
            for (Path file : walk.filter(path -> path.toString().endsWith(".md")
                    && java.util.stream.StreamSupport.stream(root.relativize(path).spliterator(), false)
                    .noneMatch(part -> part.toString().equals("target") || part.toString().equals(".git"))).toList()) {
                String text = Files.readString(file); int disclosures = 0;
                for (String line : text.lines().toList()) {
                    if (line.contains("<details>")) disclosures++;
                    if (line.strip().startsWith("mvn ")) Assert.assertTrue(disclosures > 0, "DOC-COMMAND " + file + ": Repair hint: move executable recipes into a closed details section.");
                    if (line.contains("</details>")) disclosures--;
                }
                if (text.contains("```mermaid")) {
                    Assert.assertFalse(text.contains("flowchart TD"), "Repair hint: prefer a horizontal diagram with an adjacent legend.");
                    Assert.assertTrue(text.contains("Legend") || text.contains("Legendă"), "Repair hint: explain arrow meaning and the proof boundary.");
                }
            }
        }
        Assert.assertFalse(Files.exists(root.resolve("atf-atlas"))); Assert.assertFalse(Files.exists(root.resolve("AGENTS.md")));
        String readme = Files.readString(root.resolve("README.md"));
        Assert.assertFalse(readme.contains("main_RO") || readme.contains("main_ro"));
    }
}
