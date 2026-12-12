package com.atf.governance;

import com.atf.governance.application.ShopScenarioSources;
import com.atf.governance.maven.MavenRules;
import atf.governance.LibraryIdentity;
import atf.governance.ProjectScope;
import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.documentation.profiled.TextIdentityRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.maven.MavenProject;
import atf.governance.ownership.LegacyImplementationRules;
import atf.governance.publication.PublishedLibrary;
import atf.governance.sources.MavenSourceOwnership;
import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.ReportCatalogRules;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ProjectGovernanceTest {
    private static final List<String> MODULES = ConsumerGovernancePolicy.MODULES;
    private static final String TEST_CHANGE_REGISTER = "docs/governance/ATF_Test_Changes_Baseline.md";
    private static final Pattern CONTROL_BLOCK = Pattern.compile("(?ms)^```yaml\\ntestChanges:\\n.*?^```[ \\t]*$");
    // The historic verified blocks are bound to their original identifiers and wording by their receipts.
    private static final Set<String> HISTORICAL_CONTROL_BLOCKS = Set.of(
            "ad831672212e1b6f171d99f04b6fb48c6ed7f02b12ec3a433609e7da4247ae3e",
            "6f788ad40c1aa4bd3a8f43551687a8c85e530512bd25e9df0aeedea215a6b14b",
            "e203d54873e039f980e2fae2859423ff1bd56dc9d9eb10eaa1ddbeb88d18ef1a",
            "a4daf4ee6ffa12a86e395e4c66fb1db42fbcaed7e7befb65fe7cdb69fa59a9bf");

    @Test public void selectedRunnerPolicyActuallyBoundsTheNativeFork() throws Exception {
        String pom = Files.readString(RunConfiguration.findRoot().resolve("pom.xml"));
        var findings = MavenRules.runnerMemory(pom);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        var competingFork = MavenRules.runnerMemory(pom.replace("<forkCount>1</forkCount>", "<forkCount>2</forkCount>"));
        Assertions.assertTrue(competingFork.stream().anyMatch(finding -> finding.rule().equals("JUNIT-MEMORY")
                && finding.path().equals("pom.xml") && finding.hint().contains("forkCount 1")), competingFork::toString);
        Assertions.assertTrue(Runtime.getRuntime().maxMemory() <= 512L * 1024 * 1024,
                "JUNIT-MEMORY: Repair hint: run this gate in the configured bounded Surefire fork, not an unbounded JVM.");
    }

    @Test public void shopOwnsTheApplicationCompositionAndNoForwardingModuleRemains() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = MavenRules.applicationOwner(Files.readString(root.resolve("pom.xml")), Files.readString(root.resolve("atf-shop/pom.xml")));
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        Assertions.assertFalse(Files.exists(root.resolve("atf-tests")),
                "APP-OWNER-LAYOUT: Repair hint: keep application pages and scenarios under atf-shop and all governance under atf-governance; archive obsolete generated targets outside the project. Owner: atf-shop. Recheck: mvn -pl atf-governance -am verify.");
    }

    @Test public void ownedJavaSourcesRespectPackageAndSdkBoundaries() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = new ArrayList<BoundaryRules.Finding>();
        var ownedJava = MavenSourceOwnership.requireJava(root, MODULES, Set.of(".git", "target"));
        try (var context = JavaSourceContext.analyze(root, ownedJava)) {
            Assertions.assertEquals(1, context.taskCount(), "GOV-SOURCE-BATCH: Repair hint: share one admitted syntax task across the complete source inventory.");
            for (var source : context.sources()) {
                String relative = source.relativePath().toString().replace('\\', '/');
                String module = relative.substring(0, relative.indexOf('/'));
                findings.addAll(BoundaryRules.inspect(module, relative, source.text(), source.facts()));
            }
            var sharedOwnership = LegacyImplementationRules.inspect(context, GovernanceProfiles.legacy());
            Assertions.assertAll(
                    () -> Assertions.assertTrue(findings.isEmpty(), findings::toString),
                    () -> Assertions.assertTrue(sharedOwnership.isEmpty(), sharedOwnership::toString));
        }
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

        String spacingPath = "atf-ui/src/main/java/com/atf/ui/Probe.java";
        String spacingSource = "package com.atf.ui;\nclass Probe {\nvoid first() {}\nvoid second() {}\n}";
        var spacingFindings = BoundaryRules.inspect("atf-ui", spacingPath, spacingSource);
        Assertions.assertTrue(spacingFindings.stream().anyMatch(row -> row.rule().equals("CODE-METHOD-SEPARATION")
                && row.path().equals(spacingPath) && row.observed().equals("second at line 4")
                && row.hint().contains("Owner: atf-governance/") && row.hint().contains("Recheck:")), spacingFindings::toString);
        var repairedSpacing = BoundaryRules.inspect("atf-ui", spacingPath,
                spacingSource.replace("\nvoid second()", "\n \t\nvoid second()"));
        Assertions.assertTrue(repairedSpacing.isEmpty(), repairedSpacing::toString);
    }

    @Test public void thePhysicalReportingPairMatchesItsRecordedProvenance() throws Exception {
        Path root = RunConfiguration.findRoot();
        Assertions.assertFalse(Files.exists(root.resolve("library-provenance.json")), "LAYOUT: Repair hint: provenance belongs only in lib/library-provenance.json.");
        for (String legacy : List.of("atf.yaml", "atf.yml", "config/atf.yml"))
            Assertions.assertFalse(Files.exists(root.resolve(legacy)), "LAYOUT: Repair hint: Reporting YAML belongs only in config/atf.yaml, without shadow copies.");
        var libraries = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("libraries");
        Assertions.assertEquals(1, libraries.size(), "Repair hint: ATF consumes only the standalone Reporting pair.");
        var library = libraries.get(0);
        var descriptor = new PublishedLibrary.Pair(library.path("coordinate").asText(),
                library.path("jar").asText(), library.path("pom").asText(),
                library.path("jarSha256").asText(), library.path("pomSha256").asText());
        var loaded = LibraryIdentity.loaded(atf.reporting.ui.UiExtentReportSession.class);
        var reporting = PublishedLibrary.verifyPair(root, descriptor, loaded);
        try (var jar = new java.util.jar.JarFile(reporting.jar().toFile())) {
            Assertions.assertNotNull(jar.getEntry("atf/reporting/ui/UiExtentReportSession.class"));
            Assertions.assertTrue(jar.stream().noneMatch(entry -> entry.getName().startsWith("com/atf/")));
        }
        Assertions.assertTrue(Files.readString(root.resolve("config/atf.yaml")).contains("assertionMaxDisplayCharacters: 240"), "Repair hint: preserve the library's 240-character default preview; full values belong in the audit.");
        Assertions.assertThrows(ClassNotFoundException.class, () -> Class.forName("org.testng.TestNG"));
    }

    @Test public void applicationTestsUseOneNeutralScenarioForBothEngines() {
        String path = ShopScenarioSources.TEST_ROOT + "/com/atf/shop/ui/ProbeUiIT.java";
        var expected = java.util.Set.of("com.atf.shop.ui.ProbeUiIT#scenario");
        String source = """
                package com.atf.shop.ui;
                import org.junit.jupiter.api.DisplayName;
                import org.junit.jupiter.api.Test;

                class ProbeUiIT {
                    @Test
                    @DisplayName(value = "Inspect catalog")
                    void scenario() {
                        String example = "if (example) @Tag org.openqa.selenium.WebDriver";
                    }
                }
                """;
        java.util.function.Function<String, List<BoundaryRules.Finding>> inspect = text -> ShopScenarioSources.inspect(
                atf.governance.jvm.layers.JavaLayerRules.from(java.util.Map.of(path, text), java.util.Map.of()), expected);
        Assertions.assertTrue(inspect.apply(source).isEmpty(), "An actual named test admits illustrative text in its body.");
        String nestedOwner = source.replace("class ProbeUiIT {", "class ProbeUiIT {\n    static class Hidden {") + "}\n";
        for (String invalid : List.of(source.replace("@Test", "@Test\n    @org.junit.jupiter.api.Disabled"),
                source.replace("\"Inspect catalog\"", "\" \""), source.replace("void scenario()", "void helper()"),
                source.replace("void scenario()", "void scenario(String title)"), nestedOwner)) {
            var findings = inspect.apply(invalid);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("SCENARIO-IDENTITY")
                    && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings::toString);
        }
        for (String invalid : List.of(source.replace("String example", "if (true) { }\n        String example"),
                source.replace("@Test", "@Test\n    @org.junit.jupiter.api.Tag(\"engine\")"),
                source.replace("class ProbeUiIT {", "class ProbeUiIT {\n"
                        + "    @org.junit.jupiter.api.Nested class Hidden { @Test void extra() {} }"),
                source.replace("String example", "org.openqa.selenium.WebDriver driver = null;\n        String example"))) {
            var findings = inspect.apply(invalid);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("SCENARIO-NEUTRAL")
                    && row.path().equals(path) && row.observed().contains(" at line ")
                    && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings::toString);
        }
        Assertions.assertTrue(inspect.apply(source).isEmpty(), "Restoring the neutral executable source repairs the same gate.");
    }

    @Test public void productionDependencyScopesAndReusableIdentitiesHaveOwnedHints() throws Exception {
        Path root = RunConfiguration.findRoot();
        var findings = new ArrayList<BoundaryRules.Finding>();
        Assertions.assertEquals(MODULES, MavenProject.read(root.resolve("pom.xml")).modules(),
                "GOV-MODULES: Repair hint: explicitly admit every selected module in the consumer policy.");
        ProjectScope.required(root, MODULES.stream().map(module -> module + "/pom.xml").toList());
        for (String module : MODULES) findings.addAll(MavenRules.inspect(module, Files.readString(root.resolve(module + "/pom.xml"))));
        for (var entry : CanonicalFiles.inventory(root, GovernanceProfiles.DOCUMENT_EXCLUSIONS)) {
            String relative = entry.relative();
            if (entry.directory() || relative.equals(".git") || relative.startsWith("lib/") || relative.endsWith(".html")
                    || (relative.startsWith("artifacts/") && !relative.endsWith(".md"))) continue;
            Assertions.assertFalse(entry.escaped(),
                    "GENERIC-IDENTITY-SCOPE: Repair hint: keep reviewed source and documentation inside the checkout: " + relative);
            String text = Files.readString(entry.path());
            if (relative.equals(TEST_CHANGE_REGISTER)) text = withoutHistoricalControls(text);
            TextIdentityRules.inspect(relative, text, GovernanceProfiles.NUMBERED_IDENTITY,
                    relative.endsWith(".md")).forEach(identity -> findings.add(new BoundaryRules.Finding(
                            "GENERIC-IDENTITY", relative, identity,
                            "Use com.atf.<owner>, com.atf Maven coordinates and generic document titles. Keep checkout identity outside reusable sources; preserve third-party publication provenance.")));
        }
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    private static String withoutHistoricalControls(String register) throws NoSuchAlgorithmException {
        var digest = MessageDigest.getInstance("SHA-256");
        return CONTROL_BLOCK.matcher(register.replace("\r\n", "\n")).replaceAll(block -> {
            String text = block.group();
            String hash = HexFormat.of().formatHex(digest.digest(text.getBytes(StandardCharsets.UTF_8)));
            return HISTORICAL_CONTROL_BLOCKS.contains(hash) ? "" : Matcher.quoteReplacement(text);
        });
    }

    @Test public void documentationKeepsOwnerRoutesLegendsAndCollapsedCommands() throws Exception {
        Path root = RunConfiguration.findRoot();
        ProjectScope.required(root, MODULES.stream().map(module -> module + "/README.md").toList());
        var documents = DocumentationRules.maintainedInventory(root);
        Assertions.assertFalse(documents.isEmpty(), "DOC-INVENTORY-EMPTY: Repair hint: restore the maintained Markdown owners.");
        var documentationFindings = new ArrayList<BoundaryRules.Finding>();
        for (var document : documents) {
            Assertions.assertFalse(document.escaped(), "DOC-SCOPE: Repair hint: restore " + document.relative() + " inside the project.");
            documentationFindings.addAll(DocumentationRules.inspect(root, document.relative(), Files.readString(document.path())));
        }
        Assertions.assertTrue(documentationFindings.isEmpty(), documentationFindings.toString());
        String diagramOwner = "docs/governance/Governance.md";
        var governanceDocument = documents.stream().filter(document -> document.relative().equals(diagramOwner))
                .findFirst().orElseThrow(() -> new AssertionError("Restore the maintained governance guide: " + diagramOwner));
        String actualDiagram = Files.readString(governanceDocument.path());
        assertDiagramFinding(root, diagramOwner, actualDiagram.replace(DocumentationRules.COMPACT_FLOW, "%% Missing profile"), "DOC-DIAGRAM-STYLE");
        assertDiagramFinding(root, diagramOwner, actualDiagram.replaceFirst("-->\\|[^|]+\\|", "-->"), "DOC-DIAGRAM-EDGE");
        Assertions.assertTrue(DocumentationRules.inspect(root, diagramOwner, actualDiagram).isEmpty(),
                "Restoring the actual governance guide must clear the diagram findings.");
        Assertions.assertFalse(Files.exists(root.resolve("atf-atlas"))); Assertions.assertFalse(Files.exists(root.resolve("AGENTS.md")));
        String readme = Files.readString(root.resolve("README.md"));
        Assertions.assertFalse(readme.contains("main_RO") || readme.contains("main_ro"));
        String feedbackPath = "docs/feedback/README.md";
        var feedback = FeedbackTableRules.inspect(Files.readString(root.resolve(feedbackPath)), GovernanceProfiles.FEEDBACK);
        Assertions.assertTrue(feedback.isEmpty(), () -> feedback.stream().map(check -> new BoundaryRules.Finding(
                check.code(), feedbackPath, "line " + check.line() + ": " + check.observed(), check.hint())).toList().toString());
        var ownership = GovernanceOwnershipRules.inspect(root);
        Assertions.assertTrue(ownership.isEmpty(), ownership.toString());
        var route = TechnologyRules.retainedEvidenceRoutes(Files.readString(root.resolve("artifacts/reports/README.md")));
        Assertions.assertTrue(route.isEmpty(), route.toString());
    }

    private static void assertDiagramFinding(Path root, String path, String mutated, String rule) {
        var findings = DocumentationRules.inspect(root, path, mutated);
        Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.rule().equals(rule)
                && finding.path().equals(path) && finding.observed().startsWith("line ")
                && finding.hint().contains("Recheck:")), findings.toString());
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

        String architecture = Files.readString(root.resolve("docs/architecture/Architecture.md"));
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
        for (String engine : ReportCatalogRules.ENGINES) {
            Path html = root.resolve(ReportCatalogRules.DIRECTORY).resolve(ReportCatalogRules.reportLink(engine));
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
