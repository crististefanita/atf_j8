package com.atf.governance;

import atf.governance.ProjectScope;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.maven.MavenProject;
import com.atf.core.RunConfiguration;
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
    private static final List<String> MODULES = ConsumerGovernancePolicy.MODULES;

    @Test public void shopOwnsTheApplicationCompositionAndNoForwardingModuleRemains() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = MavenRules.applicationOwner(Files.readString(root.resolve("pom.xml")), Files.readString(root.resolve("atf-shop/pom.xml")));
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        Assertions.assertFalse(Files.exists(root.resolve("atf-tests")),
                "APP-OWNER-LAYOUT: Repair hint: keep application pages and scenarios under atf-shop and all governance under atf-governance; archive obsolete generated targets outside the project. Owner: atf-shop. Recheck: mvn -pl atf-governance -am verify.");
    }

    @Test public void ownedJavaSourcesRespectPackageAndSdkBoundaries() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        Assertions.assertEquals(MODULES, MavenProject.read(root.resolve("pom.xml")).modules(),
                "GOV-MODULE-INVENTORY: Repair hint: align the explicit source-owner profile with the declared reactor before scanning; an omitted module cannot qualify an incomplete source inventory.");
        var selected = new java.util.ArrayList<Path>();
        for (String module : MODULES) for (String sourceSet : List.of("main", "test")) {
            Path java = root.resolve(module + "/src/" + sourceSet + "/java");
            Assertions.assertTrue(Files.isDirectory(java), "GOV-INVENTORY: Repair hint: restore required source root " + java);
            List<String> required;
            try (var files = Files.walk(java)) {
                required = files.filter(Files::isRegularFile).filter(file -> file.toString().endsWith(".java"))
                        .map(file -> root.relativize(file).toString().replace('\\', '/')).toList();
            }
            selected.addAll(ProjectScope.required(root, required).files());
        }
        try (var context = JavaSourceContext.analyze(root, selected)) {
            Assertions.assertEquals(1, context.taskCount(), "GOV-SOURCE-BATCH: Repair hint: share one admitted syntax task across the complete source inventory.");
            for (var source : context.sources()) {
                String relative = source.relativePath().toString().replace('\\', '/');
                String module = relative.substring(0, relative.indexOf('/'));
                findings.addAll(BoundaryRules.inspect(module, relative, source.text(), source.facts()));
                findings.addAll(GovernanceOwnershipRules.inspectLegacy(relative, source.text(), source.facts()));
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
        String source = Files.readString(RunConfiguration.findRoot().resolve("atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java"));
        Assertions.assertFalse(source.contains("org.openqa.selenium")); Assertions.assertFalse(source.contains("com.microsoft.playwright"));
        Assertions.assertFalse(source.matches("(?s).*\\b(?:if|switch)\\s*\\(.*"), "Repair hint: put engine variation behind UiEngineProvider, not in the business test.");
        Assertions.assertTrue(source.contains("@DisplayName") || source.contains("@org.junit.jupiter.api.DisplayName"),
                "E2E-STORY: Repair hint: keep a concise business display name on the single shared scenario.");
    }

    @Test public void productionDependencyScopesAndReusableIdentitiesHaveOwnedHints() throws Exception {
        Path root = RunConfiguration.findRoot(); var findings = new java.util.ArrayList<BoundaryRules.Finding>();
        Assertions.assertEquals(MODULES, MavenProject.read(root.resolve("pom.xml")).modules(),
                "GOV-MODULES: Repair hint: explicitly admit every selected module in the consumer policy.");
        ProjectScope.required(root, MODULES.stream().map(module -> module + "/pom.xml").toList());
        for (String module : MODULES) findings.addAll(MavenRules.inspect(module, Files.readString(root.resolve(module + "/pom.xml"))));
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> {
                Path relative = root.relativize(path);
                return java.util.stream.StreamSupport.stream(relative.spliterator(), false).noneMatch(part ->
                        List.of("target", ".git", "current", "runs").contains(part.toString()))
                        && !relative.toString().startsWith("lib")
                        && !(relative.toString().replace('\\', '/').startsWith("artifacts/")
                                && !relative.getFileName().toString().endsWith(".md"))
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
        var ownership = GovernanceOwnershipRules.inspect(root);
        Assertions.assertTrue(ownership.isEmpty(), ownership.toString());
        String current = com.atf.governance.evidence.ReportCatalogRules.current(root);
        var route = TechnologyRules.currentEvidenceRoute(Files.readString(root.resolve("artifacts/releases/README.md")), current);
        Assertions.assertTrue(route.isEmpty(), route.toString());
    }

    @Test public void documentationMapRoutesTheCurrentGuideInventoryWithoutRepeatingOwnership() throws Exception {
        Path root = RunConfiguration.findRoot();
        try (var files = Files.list(root.resolve("docs"))) {
            var guides = files.filter(path -> Files.isRegularFile(path) || Files.isRegularFile(path.resolve("README.md")))
                    .map(path -> path.getFileName().toString() + (Files.isDirectory(path) ? "/README.md" : ""))
                    .filter(name -> name.endsWith(".md") && !name.equals("README.md") && !name.equals("feedback/README.md")).sorted().toList();
            var findings = TechnologyRules.readingRoutes(Files.readString(root.resolve("README.md")),
                    Files.readString(root.resolve("docs/README.md")), guides);
            Assertions.assertTrue(findings.isEmpty(), findings.toString());
        }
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
                List.of("## The evidence flow", "## Fluxul dovezilor")))
            Assertions.assertTrue(markers.stream().anyMatch(readme::contains), "DOC-ORIENTATION: Repair hint: keep the business/runtime/reporting overview before operational detail: " + markers);
        var recipeFindings = DocumentationRules.inspect(root, "README.md", readme).stream()
                .filter(row -> List.of("DOC-COMMAND", "DOC-DISCLOSURE", "DOC-SUMMARY").contains(row.rule())).toList();
        Assertions.assertTrue(recipeFindings.isEmpty(), "DOC-DISCLOSURE: Repair hint: qualify actual closed, labeled recipes rather than requiring a fixed authoring sentence: " + recipeFindings);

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
        String current = com.atf.governance.evidence.ReportCatalogRules.current(root);
        for (String engine : List.of("playwright", "selenium")) {
            Path html = root.resolve("artifacts/releases/" + current + '/' + engine + "/extent-report.html");
            Assertions.assertTrue(Files.isRegularFile(html), "REPORT-CATALOG: Repair hint: restore the retained original engine report. Owner: artifacts. Missing: " + root.relativize(html));
            var report = org.jsoup.Jsoup.parse(Files.readString(html));
            var classes = report.select("#test-view .test-list > .test-list-wrapper > .test-list-item > .test-item").stream()
                    .filter(item -> item.select("> .test-detail > .name").text().equals("CatalogUiIT")).toList();
            Assertions.assertEquals(1, classes.size(), "REPORT-IDENTITY: Repair hint: retain exactly one original CatalogUiIT class in the shared engine report.");
            var contents = classes.getFirst().select("> .test-contents");
            Assertions.assertEquals(1, contents.size(), "REPORT-IDENTITY: Repair hint: retain the original catalog class contents.");
            Assertions.assertEquals("CatalogUiIT", contents.getFirst().select("> .detail-head .info > h5").text(),
                    "REPORT-IDENTITY: Repair hint: preserve the catalog class heading belonging to these comparisons.");
            var scenarios = contents.getFirst().select("> .mt-4 > .accordion > .card");
            Assertions.assertEquals(1, scenarios.size(), "REPORT-IDENTITY: Repair hint: retain exactly one original catalog scenario under its class.");
            Assertions.assertEquals("Catalog navigation preserves the selected product",
                    scenarios.getFirst().select("> .card-header .card-title > a.node > span").text(),
                    "REPORT-IDENTITY: Repair hint: preserve the original catalog scenario title belonging to these comparisons.");
            var rows = scenarios.getFirst().select("table.helm-validation-table tbody > tr");
            Assertions.assertEquals(4, rows.size(), "REPORT-COMPARISONS: Repair hint: preserve the four original catalog comparisons while rotating releases.");
            Assertions.assertEquals(List.of("Catalog product has a name", "Product detail route",
                    "Selected product name is preserved", "Product detail offers its purchase action"),
                    rows.stream().map(row -> row.select("td").getFirst().text()).toList());
            String selectedName = rows.get(0).select("td").get(2).text(); Assertions.assertFalse(selectedName.isBlank());
            Assertions.assertTrue(rows.get(1).select("td").get(2).text().startsWith("/product/"));
            Assertions.assertEquals(selectedName, rows.get(2).select("td").get(1).text(), "REPORT-ORACLE: Repair hint: use the catalog observation as the independent expected detail name.");
            Assertions.assertEquals(selectedName, rows.get(2).select("td").get(2).text());
            Assertions.assertEquals("Add to cart", rows.get(3).select("td").get(1).text());
            Assertions.assertEquals("Add to cart", rows.get(3).select("td").get(2).text());
        }
    }
}
