package com.atf.governance;

import com.atf.core.RunConfiguration;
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

    @Test public void ownedJavaSourcesRespectPackageAndSdkBoundaries() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        for (String module : MODULES) {
          for (String sourceSet : List.of("main", "test")) {
            Path java = root.resolve(module + "/src/" + sourceSet + "/java");
            if (!Files.isDirectory(java)) continue;
            try (var files = Files.walk(java)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList())
                    findings.addAll(BoundaryRules.inspect(module, root.relativize(file).toString(), Files.readString(file)));
            }
          }
        }
        Assert.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void negativeBoundariesHaveOwnedHintsAndARealRepair() throws Exception {
        var wrong = BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui { org.openqa.selenium.WebDriver driver; }");
        Assert.assertTrue(wrong.stream().anyMatch(finding -> finding.rule().equals("SDK-OWNER")));
        Assert.assertTrue(wrong.stream().allMatch(finding -> !finding.hint().isBlank()));
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui { String example = \"org.openqa.selenium.WebDriver\"; }").isEmpty());
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui {}").isEmpty());
        Assert.assertTrue(BoundaryRules.inspect("atf-reporting", "Copy.java", "package atf.reporting; class Copy {}")
                .stream().anyMatch(finding -> finding.rule().equals("LIBRARY-SOURCE")));
        String comment = "package com.atf.ui; // Observa" + (char)0x021b + "ie\nclass Ui {}";
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", comment).stream().anyMatch(finding -> finding.rule().equals("CODE-ENGLISH")));
        String localizedData = "package com.atf.ui; class Ui { String data = \"" + ((char)0x021b + "x").repeat(15_000) + "\"; }";
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", localizedData).isEmpty(),
                "Repair hint: analyze literal source spans with the Java parser; long product data must not exhaust a regex stack.");
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "atf-ui/src/main/java/com/other/Ui.java", "package com.atf.ui; class Ui {}")
                .stream().anyMatch(row -> row.rule().equals("PACKAGE-PATH")));
        Assert.assertTrue(BoundaryRules.inspect("atf-ui", "atf-ui/src/main/java/com/atf/ui/Ui.java", "package com.atf.ui; class Ui {}").isEmpty());
    }

    @Test public void thePhysicalReportingPairMatchesItsRecordedProvenance() throws Exception {
        Path root = RunConfiguration.findRoot(); var libraries = new ObjectMapper().readTree(root.resolve("library-provenance.json").toFile()).path("libraries");
        Assert.assertEquals(libraries.size(), 1, "Repair hint: ATF consumes only the standalone Reporting pair.");
        var library = libraries.get(0);
        for (String kind : List.of("jar", "pom")) {
            byte[] bytes = Files.readAllBytes(root.resolve(library.path(kind).asText()));
            String actual = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            Assert.assertEquals(actual, library.path(kind + "Sha256").asText(), "Repair hint: restore the published pair; do not repin an unexplained binary.");
        }
        try (var jar = new java.util.jar.JarFile(root.resolve(library.path("jar").asText()).toFile())) {
            Assert.assertNotNull(jar.getEntry("atf/reporting/ui/UiExtentReportSession.class"));
            Assert.assertTrue(jar.stream().noneMatch(entry -> entry.getName().startsWith("com/atf/")));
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
        String source = Files.readString(RunConfiguration.findRoot().resolve("atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java"));
        Assert.assertFalse(source.contains("org.openqa.selenium")); Assert.assertFalse(source.contains("com.microsoft.playwright"));
        Assert.assertFalse(source.matches("(?s).*\\b(?:if|switch)\\s*\\(.*"), "Repair hint: put engine variation behind UiEngineProvider, not in the business test.");
        Assert.assertTrue(source.contains("expectSelectedName(selected)"));
    }

    @Test public void productionDependencyScopesAndReusableIdentitiesHaveOwnedHints() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        for (String module : MODULES) findings.addAll(MavenRules.inspect(module, Files.readString(root.resolve(module + "/pom.xml"))));
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> {
                Path relative = root.relativize(path);
                return java.util.stream.StreamSupport.stream(relative.spliterator(), false).noneMatch(part ->
                        List.of("target", ".git", "current", "runs").contains(part.toString()))
                        && !relative.toString().startsWith("lib") && !relative.toString().equals("library-provenance.json")
                        && !relative.toString().endsWith(".html");
            }).toList()) findings.addAll(GenericNamingRules.inspect(root.relativize(file).toString().replace('\\', '/'), Files.readString(file)));
        }
        Assert.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void documentationKeepsOwnerRoutesLegendsAndCollapsedCommands() throws Exception {
        Path root = RunConfiguration.findRoot();
        for (String module : MODULES) Assert.assertTrue(Files.isRegularFile(root.resolve(module + "/README.md")), "Repair hint: document the owner " + module);
        try (var walk = Files.walk(root)) {
            for (Path file : walk.filter(path -> path.toString().endsWith(".md")
                    && java.util.stream.StreamSupport.stream(root.relativize(path).spliterator(), false)
                    .noneMatch(part -> part.toString().equals("target") || part.toString().equals(".git"))).toList()) {
                String text = Files.readString(file); int disclosures = 0;
                Assert.assertTrue(DocumentationRules.inspect(root, root.relativize(file).toString(), text).isEmpty(),
                        DocumentationRules.inspect(root, root.relativize(file).toString(), text).toString());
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

    @Test public void publicTechnologySummaryMatchesTheSelectedDependencyModels() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = TechnologyRules.inspect(Files.readString(root.resolve("README.md")), TechnologyRules.selected(root));
        Assert.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void extentArtifactAndAuditMarkersRemainExplicit() throws Exception {
        Path root = RunConfiguration.findRoot();
        Assert.assertTrue(Files.readString(root.resolve("atf.yaml")).contains("fileName: extent-report.html"),
                "REPORT-NAME: Repair hint: keep the configured artifact name explicit as extent-report.html.");
        String reportRun = Files.readString(root.resolve("atf-reporting/src/main/java/com/atf/reporting/ReportRun.java"));
        Assert.assertTrue(reportRun.contains("REPORT_FILE_NAME = \"extent-report.html\""),
                "REPORT-NAME: Repair hint: declare one stable Java source constant for the consumer artifact name.");
        Assert.assertTrue(reportRun.contains(".fileName(REPORT_FILE_NAME)"),
                "REPORT-NAME: Repair hint: pass the stable source constant to the published renderer.");
        Assert.assertFalse(reportRun.contains(".fileName(\"index.html\")"),
                "REPORT-NAME: Repair hint: do not restore a generic index filename in the adapter.");
        String reportTest = Files.readString(root.resolve("atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java"));
        for (String marker : List.of("GIVEN Acquire configured browser", "WHEN Open catalog", "THEN Catalog ready",
                "expected value", "observed value", "terminal verdict"))
            Assert.assertTrue(reportTest.contains(marker),
                    "REPORT-AUDIT: Repair hint: component proof must retain the auditable marker: " + marker);
    }

    @Test public void businessOrientationAndEvidenceContractRemainVisible() throws Exception {
        Path root = RunConfiguration.findRoot();
        String readme = Files.readString(root.resolve("README.md"));
        for (List<String> markers : List.of(List.of("## At a glance", "## Privire de ansamblu"),
                List.of("## Technology stack", "## Tehnologii folosite"),
                List.of("## Module ownership", "## Responsabilitatea modulelor"),
                List.of("## The evidence flow", "## Fluxul dovezilor"),
                List.of("Technical recipes stay collapsed", "Rețetele tehnice rămân")))
            Assert.assertTrue(markers.stream().anyMatch(readme::contains),
                    "DOC-ORIENTATION: Repair hint: keep the business/runtime/reporting overview before operational detail: " + markers);

        String architecture = Files.readString(root.resolve("docs/Architecture.md"));
        Assert.assertTrue(architecture.contains("## Module ownership") || architecture.contains("## Responsabilitatea modulelor"));
        Assert.assertTrue(architecture.split("```mermaid", -1).length - 1 >= 2,
                "DOC-DIAGRAM: Repair hint: keep module ownership and runtime lifecycle as separate readable diagrams.");

        String reporting = Files.readString(root.resolve("docs/Reporting.md"));
        for (List<String> markers : List.of(List.of("## Evidence contract", "## Contractul dovezilor"),
                List.of("Source event", "Eveniment sursă"), List.of("HTML evidence", "Dovadă HTML"),
                List.of("Proof limit", "Limita dovezii"), List.of("`GIVEN`"), List.of("`WHEN`"),
                List.of("`THEN`"), List.of("`RESULT`")))
            Assert.assertTrue(markers.stream().anyMatch(reporting::contains),
                    "REPORT-CONTRACT: Repair hint: map every source event to rendered evidence, owner and proof limit: " + markers);

        try (var files = Files.walk(root.resolve("docs"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".md")
                    && !path.startsWith(root.resolve("docs/feedback"))).toList())
                Assert.assertFalse(Files.readString(file).contains("index.html"),
                        "REPORT-NAME: Repair hint: use extent-report.html in active documentation: " + root.relativize(file));
        }
    }

    @Test public void retainedExtentArtifactIsCheckedAsEvidenceNotAsSourceText() throws Exception {
        Path artifact = RunConfiguration.findRoot().resolve("artifacts/reports/accepted/reporting-component/extent-report.html");
        Assert.assertTrue(Files.isRegularFile(artifact),
                "REPORT-ARTIFACT: Repair hint: retain the accepted component Extent HTML beside its ownership note.");
        String html = Files.readString(artifact);
        for (String marker : List.of("ActionProbe", "GIVEN Acquire configured browser", "WHEN Open catalog",
                "THEN Catalog ready", "Selected product", "UI validation"))
            Assert.assertTrue(html.contains(marker),
                    "REPORT-ARTIFACT: Repair hint: the retained HTML must preserve the audit marker: " + marker);
    }
}
