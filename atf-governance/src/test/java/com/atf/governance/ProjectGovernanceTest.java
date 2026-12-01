package com.atf.governance;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.EvidenceInputRules;
import com.atf.governance.documentation.FeedbackRules;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ProjectGovernanceTest {
    @Test public void selectedRunnerPolicyActuallyBoundsTheNativeFork() throws Exception {
        var findings = MavenRules.runnerMemory(Files.readString(RunConfiguration.findRoot().resolve("pom.xml")));
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        Assertions.assertTrue(Runtime.getRuntime().maxMemory() <= 512L * 1024 * 1024,
                "JUNIT-MEMORY: Repair hint: run this gate in the configured bounded Surefire fork, not an unbounded JVM.");
    }
    private static final List<String> MODULES = List.of("atf-core", "atf-api", "atf-ui", "atf-playwright", "atf-selenium",
            "atf-reporting", "atf-junit", "atf-shop", "atf-rag", "atf-tests", "atf-governance");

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
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void negativeBoundariesHaveOwnedHintsAndARealRepair() throws Exception {
        var wrong = BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui { org.openqa.selenium.WebDriver driver; }");
        Assertions.assertTrue(wrong.stream().anyMatch(finding -> finding.rule().equals("SDK-OWNER")));
        Assertions.assertTrue(wrong.stream().allMatch(finding -> !finding.hint().isBlank()));
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui { String example = \"org.openqa.selenium.WebDriver\"; }").isEmpty());
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", "package com.atf.ui; class Ui {}").isEmpty());
        Assertions.assertTrue(BoundaryRules.inspect("atf-reporting", "Copy.java", "package atf.reporting; class Copy {}")
                .stream().anyMatch(finding -> finding.rule().equals("LIBRARY-SOURCE")));
        String comment = "package com.atf.ui; // Observa" + (char)0x021b + "ie\nclass Ui {}";
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", comment).stream().anyMatch(finding -> finding.rule().equals("CODE-ENGLISH")));
        String localizedData = "package com.atf.ui; class Ui { String data = \"" + ((char)0x021b + "x").repeat(15_000) + "\"; }";
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "Ui.java", localizedData).isEmpty(), "Repair hint: analyze literal source spans with the Java parser; long product data must not exhaust a regex stack.");
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "atf-ui/src/main/java/com/other/Ui.java", "package com.atf.ui; class Ui {}")
                .stream().anyMatch(row -> row.rule().equals("PACKAGE-PATH")));
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", "atf-ui/src/main/java/com/atf/ui/Ui.java", "package com.atf.ui; class Ui {}").isEmpty());
    }

    @Test public void thePhysicalReportingPairMatchesItsRecordedProvenance() throws Exception {
        Path root = RunConfiguration.findRoot();
        Assertions.assertFalse(Files.exists(root.resolve("library-provenance.json")), "LAYOUT: Repair hint: provenance belongs only in lib/library-provenance.json.");
        for (String legacy : List.of("atf.yaml", "atf.yml", "config/atf.yml"))
            Assertions.assertFalse(Files.exists(root.resolve(legacy)), "LAYOUT: Repair hint: Reporting YAML belongs only in config/atf.yaml, without shadow copies.");
        var libraries = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("libraries");
        Assertions.assertEquals(1, libraries.size(), "Repair hint: ATF consumes only the standalone Reporting pair.");
        var library = libraries.get(0);
        for (String kind : List.of("jar", "pom")) {
            byte[] bytes = Files.readAllBytes(root.resolve(library.path(kind).asText()));
            String actual = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
            Assertions.assertEquals(library.path(kind + "Sha256").asText(), actual, "Repair hint: restore the published pair; do not repin an unexplained binary.");
        }
        try (var jar = new java.util.jar.JarFile(root.resolve(library.path("jar").asText()).toFile())) {
            Assertions.assertNotNull(jar.getEntry("atf/reporting/ui/UiExtentReportSession.class"));
            Assertions.assertTrue(jar.stream().noneMatch(entry -> entry.getName().startsWith("com/atf/")));
        }
        Assertions.assertTrue(Files.readString(root.resolve("config/atf.yaml")).contains("assertionMaxDisplayCharacters: 240"), "Repair hint: preserve the library's 240-character default preview; full values belong in the audit.");
        Path loaded = Path.of(atf.reporting.ui.UiExtentReportSession.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Assertions.assertTrue(Files.isRegularFile(loaded), "LIBRARY-ORIGIN: Repair hint: load the published JAR, not a copied classes directory.");
        Assertions.assertEquals(library.path("jarSha256").asText(), java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(loaded))), "LIBRARY-ORIGIN: Repair hint: the runtime JAR must match the recorded local pair.");
        Assertions.assertThrows(ClassNotFoundException.class, () -> Class.forName("org.testng.TestNG"));
    }

    @Test public void applicationTestsUseOneNeutralScenarioForBothEngines() throws Exception {
        String source = Files.readString(RunConfiguration.findRoot().resolve("atf-tests/src/test/java/com/atf/tests/ui/CatalogUiIT.java"));
        Assertions.assertFalse(source.contains("org.openqa.selenium")); Assertions.assertFalse(source.contains("com.microsoft.playwright"));
        Assertions.assertFalse(source.matches("(?s).*\\b(?:if|switch)\\s*\\(.*"), "Repair hint: put engine variation behind UiEngineProvider, not in the business test.");
        Assertions.assertTrue(source.contains("@DisplayName") || source.contains("@org.junit.jupiter.api.DisplayName"),
                "E2E-STORY: Repair hint: keep a concise business display name on the single shared scenario.");
    }

    @Test public void productionDependencyScopesAndReusableIdentitiesHaveOwnedHints() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        for (String module : MODULES) findings.addAll(MavenRules.inspect(module, Files.readString(root.resolve(module + "/pom.xml"))));
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> {
                Path relative = root.relativize(path);
                return java.util.stream.StreamSupport.stream(relative.spliterator(), false).noneMatch(part ->
                        List.of("target", ".git", "current", "runs").contains(part.toString()))
                        && !relative.toString().startsWith("lib")
                        && !(relative.toString().replace('\\', '/').startsWith("artifacts/releases/20261201-catalog-baseline/")
                                && relative.getFileName().toString().equals("native-results.xml"))
                        && !relative.toString().endsWith(".html");
            }).toList()) findings.addAll(GenericNamingRules.inspect(root.relativize(file).toString().replace('\\', '/'), Files.readString(file)));
        }
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void documentationKeepsOwnerRoutesLegendsAndCollapsedCommands() throws Exception {
        Path root = RunConfiguration.findRoot();
        for (String module : MODULES) Assertions.assertTrue(Files.isRegularFile(root.resolve(module + "/README.md")), "Repair hint: document the owner " + module);
        try (var walk = Files.walk(root)) {
            for (Path file : walk.filter(path -> path.toString().endsWith(".md")
                    && java.util.stream.StreamSupport.stream(root.relativize(path).spliterator(), false)
                    .noneMatch(part -> part.toString().equals("target") || part.toString().equals(".git"))).toList()) {
                var findings = DocumentationRules.inspect(root, root.relativize(file).toString(), Files.readString(file));
                Assertions.assertTrue(findings.isEmpty(), findings.toString());
            }
        }
        Assertions.assertFalse(Files.exists(root.resolve("atf-atlas"))); Assertions.assertFalse(Files.exists(root.resolve("AGENTS.md")));
        String readme = Files.readString(root.resolve("README.md"));
        Assertions.assertFalse(readme.contains("main_RO") || readme.contains("main_ro"));
        var feedback = FeedbackRules.inspect("docs/feedback/README.md", Files.readString(root.resolve("docs/feedback/README.md")));
        Assertions.assertTrue(feedback.isEmpty(), feedback.toString());
    }

    @Test public void publicTechnologySummaryMatchesTheSelectedDependencyModels() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = TechnologyRules.inspect(Files.readString(root.resolve("README.md")), TechnologyRules.selected(root));
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    @Test public void extentArtifactAndAuditMarkersRemainExplicit() throws Exception {
        Path root = RunConfiguration.findRoot();
        var defaults = new java.util.Properties();
        try (var reader = Files.newBufferedReader(root.resolve("config/atf.properties"))) { defaults.load(reader); }
        for (String key : List.of("ui.browser.binary", "ui.driver.binary"))
            Assertions.assertFalse(defaults.containsKey(key) && defaults.getProperty(key).isBlank(),
                    "CONFIG-OPTIONAL-DEFAULTS: Repair hint: omit empty binary placeholders; retain optional overrides in the reader and local JVM arguments.");
        Assertions.assertTrue(Files.readString(root.resolve("config/atf.yaml")).contains("fileName: extent-report.html"), "REPORT-NAME: Repair hint: keep the configured artifact name explicit as extent-report.html.");
        String reportRun = Files.readString(root.resolve("atf-reporting/src/main/java/com/atf/reporting/ReportRun.java"));
        Assertions.assertTrue(reportRun.contains("REPORT_FILE_NAME = \"extent-report.html\""), "REPORT-NAME: Repair hint: declare one stable Java source constant for the consumer artifact name.");
        Assertions.assertTrue(reportRun.contains(".fileName(REPORT_FILE_NAME)"), "REPORT-NAME: Repair hint: pass the stable source constant to the published renderer.");
        Assertions.assertFalse(reportRun.contains(".fileName(\"index.html\")"), "REPORT-NAME: Repair hint: do not restore a generic index filename in the adapter.");
        String reportTest = Files.readString(root.resolve("atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java"));
        for (String marker : List.of("GIVEN Acquire configured browser", "WHEN Open catalog", "THEN Catalog ready",
                "expected value", "observed value", "terminal verdict"))
            Assertions.assertTrue(reportTest.contains(marker), "REPORT-AUDIT: Repair hint: component proof must retain the auditable marker: " + marker);
    }

    @Test public void businessOrientationAndEvidenceContractRemainVisible() throws Exception {
        Path root = RunConfiguration.findRoot();
        String readme = Files.readString(root.resolve("README.md"));
        var orientation = TechnologyRules.orientation(readme);
        Assertions.assertTrue(orientation.isEmpty(), orientation.toString());
        for (List<String> markers : List.of(List.of("## At a glance", "## Privire de ansamblu"),
                List.of("## Technology stack", "## Tehnologii folosite"),
                List.of("## Module ownership", "## Responsabilitatea modulelor"),
                List.of("## The evidence flow", "## Fluxul dovezilor"),
                List.of("Technical recipes stay collapsed", "Rețetele tehnice rămân")))
            Assertions.assertTrue(markers.stream().anyMatch(readme::contains), "DOC-ORIENTATION: Repair hint: keep the business/runtime/reporting overview before operational detail: " + markers);

        String architecture = Files.readString(root.resolve("docs/Architecture.md"));
        Assertions.assertTrue(architecture.contains("## Module ownership") || architecture.contains("## Responsabilitatea modulelor"));
        Assertions.assertTrue(architecture.split("```mermaid", -1).length - 1 >= 2, "DOC-DIAGRAM: Repair hint: keep module ownership and runtime lifecycle as separate readable diagrams.");

        String reporting = Files.readString(root.resolve("docs/Reporting.md"));
        for (List<String> markers : List.of(List.of("## Evidence contract", "## Contractul dovezilor"),
                List.of("Source event", "Eveniment sursă"), List.of("HTML evidence", "Dovadă HTML"),
                List.of("Proof limit", "Limita dovezii"), List.of("`GIVEN`"), List.of("`WHEN`"),
                List.of("`THEN`"), List.of("`RESULT`")))
            Assertions.assertTrue(markers.stream().anyMatch(reporting::contains), "REPORT-CONTRACT: Repair hint: map every source event to rendered evidence, owner and proof limit: " + markers);

        try (var files = Files.walk(root.resolve("docs"))) {
            for (Path file : files.filter(path -> path.toString().endsWith(".md")
                    && !path.startsWith(root.resolve("docs/feedback"))).toList())
                Assertions.assertFalse(Files.readString(file).contains("index.html"), "REPORT-NAME: Repair hint: use extent-report.html in active documentation: " + root.relativize(file));
        }
    }

    @Test public void retainedExtentArtifactIsCheckedAsEvidenceNotAsSourceText() throws Exception {
        Path root = RunConfiguration.findRoot();
        Path artifact = root.resolve("artifacts/releases/20261201-catalog-baseline/reporting-component/extent-report.html");
        Assertions.assertTrue(Files.isRegularFile(artifact), "REPORT-ARTIFACT: Repair hint: retain the accepted component Extent HTML beside its ownership note.");
        String html = Files.readString(artifact);
        for (String marker : List.of("ActionProbe", "GIVEN Acquire configured browser", "WHEN Open catalog",
                "THEN Catalog ready", "Selected product", "UI validation"))
            Assertions.assertTrue(html.contains(marker), "REPORT-ARTIFACT: Repair hint: the retained HTML must preserve the audit marker: " + marker);
        var receipt = new ObjectMapper().readTree(artifact.resolveSibling("verification.json").toFile());
        Assertions.assertEquals("COMPONENT_ONLY", receipt.path("scope").asText(),
                "REPORT-SCOPE: Repair hint: retain the component boundary; do not promote it to application acceptance.");
        Assertions.assertFalse(receipt.path("realBrowser").asBoolean(true));
        verifySourceInputs(root, receipt, "reporting-component");
        for (String kind : List.of("html", "nativeXml", "source")) {
            Path file = kind.equals("html") ? artifact : kind.equals("nativeXml") ? artifact.resolveSibling("native-results.xml")
                    : root.resolve(receipt.path("sourceTest").asText()).normalize();
            Assertions.assertTrue(file.startsWith(root), "REPORT-SOURCE: Repair hint: keep source evidence project-relative.");
            String digest = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
            Assertions.assertEquals(receipt.path(kind + "Sha256").asText(), digest,
                    "REPORT-STALE: Repair hint: regenerate the selected component artifact and its receipt from the changed source; do not retain stale evidence.");
        }
        var componentNative = MavenRules.model(Files.readString(artifact.resolveSibling("native-results.xml"))).getDocumentElement();
        Assertions.assertEquals("4", componentNative.getAttribute("tests"),
                "REPORT-SCOPE: Repair hint: keep the complete native component selection beside the chosen ActionProbe HTML.");
        Assertions.assertEquals("com.atf.reporting.ReportAdapterTest", componentNative.getAttribute("name"),
                "REPORT-SCOPE: Repair hint: retain the named component class, not an unrelated or historical suite with the same count.");
        for (String outcome : List.of("failures", "errors", "skipped")) Assertions.assertEquals("0", componentNative.getAttribute(outcome));
        for (String engine : List.of("playwright", "selenium")) {
            Path bundle = root.resolve("artifacts/releases/20261201-catalog-baseline/" + engine);
            var observed = new ObjectMapper().readTree(bundle.resolve("verification.json").toFile());
            Assertions.assertEquals("APPLICATION_ACCEPTANCE", observed.path("scope").asText());
            Assertions.assertEquals(engine, observed.path("engine").asText());
            Assertions.assertTrue(observed.path("realBrowser").asBoolean());
            verifySourceInputs(root, observed, engine);
            for (String kind : List.of("html", "nativeXml", "source")) {
                Path file = kind.equals("source") ? root.resolve(observed.path("sourceTest").asText()).normalize()
                        : bundle.resolve(kind.equals("html") ? "extent-report.html" : "native-results.xml");
                Assertions.assertTrue(file.startsWith(root));
                String digest = java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
                Assertions.assertEquals(observed.path(kind + "Sha256").asText(), digest,
                        "REPORT-STALE: Repair hint: retain original source, native XML and Extent from the same qualified " + engine + " run.");
            }
            var nativeResult = MavenRules.model(Files.readString(bundle.resolve("native-results.xml"))).getDocumentElement();
            for (String value : List.of("failures", "errors", "skipped")) Assertions.assertEquals("0", nativeResult.getAttribute(value));
            Assertions.assertEquals("1", nativeResult.getAttribute("tests"));
            var cases = nativeResult.getElementsByTagName("testcase");
            Assertions.assertEquals(1, cases.getLength());
            var nativeCase = (org.w3c.dom.Element) cases.item(0);
            Assertions.assertEquals("com.atf.tests.ui.CatalogUiIT", nativeCase.getAttribute("classname"));
            Assertions.assertEquals("selectedProductKeepsItsIdentityOnTheDetailPage", nativeCase.getAttribute("name"));
            var report = org.jsoup.Jsoup.parse(Files.readString(bundle.resolve("extent-report.html")));
            Assertions.assertEquals(4, report.select("#test-view table.helm-validation-table tbody > tr").size(),
                    "REPORT-COMPARISONS: Repair hint: retain the four original business comparisons in the Tests view.");
            var rows = report.select("#test-view table.helm-validation-table tbody > tr");
            Assertions.assertEquals(List.of("Catalog product has a name", "Product detail route",
                    "Selected product name is preserved", "Product detail offers its purchase action"),
                    rows.stream().map(row -> row.select("td").getFirst().text()).toList(),
                    "REPORT-STORY: Repair hint: keep the original catalog-to-detail business evidence in its authored order.");
            String selected = rows.get(0).select("td").get(2).text();
            Assertions.assertFalse(selected.isBlank());
            Assertions.assertTrue(rows.get(1).select("td").get(2).text().startsWith("/product/"));
            Assertions.assertEquals(selected, rows.get(2).select("td").get(1).text(),
                    "REPORT-ORACLE: Repair hint: use the catalog observation as the independent expected detail name.");
            Assertions.assertEquals(selected, rows.get(2).select("td").get(2).text());
            Assertions.assertEquals("Add to cart", rows.get(3).select("td").get(1).text());
            Assertions.assertEquals("Add to cart", rows.get(3).select("td").get(2).text());
        }
    }

    private static void verifySourceInputs(Path root, com.fasterxml.jackson.databind.JsonNode receipt, String scope) throws Exception {
        Assertions.assertEquals(EvidenceInputRules.POLICY, receipt.path("inputPolicy").asText(),
                "REPORT-SOURCE: Repair hint: review and bind the selected owner closure, without relabeling historical execution as fresh acceptance.");
        Assertions.assertTrue(receipt.path("sourceBaselineCommit").asText().matches("[a-f0-9]{40}") && !receipt.path("inputReview").asText().isBlank(),
                "REPORT-BASELINE: Repair hint: name the byte-verified source baseline and the actual review method.");
        var inputs = new java.util.TreeMap<String,String>();
        receipt.path("sourceInputs").fields().forEachRemaining(entry -> inputs.put(entry.getKey(), entry.getValue().asText()));
        var findings = com.atf.governance.evidence.HistoricalEvidenceRules.inspect(root,
                receipt.path("sourceBaselineCommit").asText(), scope, TechnologyRules.selected(root).get("Reporting"), inputs);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }
}
