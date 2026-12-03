package com.atf.governance;

import atf.governance.Admission;
import atf.governance.LibraryIdentity;
import atf.governance.ProjectScope;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.documentation.profiled.TextIdentityRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.evidence.CohortRules;
import atf.governance.jvm.JavaDeclarationSpacing;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaTestDeclarations;
import atf.governance.jvm.layers.JavaLayerRules;
import atf.governance.jvm.tests.ReviewedTestMethods;
import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import atf.governance.maven.MavenProject;
import atf.governance.ownership.LegacyImplementationRules;
import atf.governance.publication.PublishedLibrary;
import atf.governance.reports.NativeAnalyzerReports;
import atf.governance.reports.NativeTestDocument;
import atf.governance.reports.NativeTestReports;
import atf.governance.reports.NativeXmlReports;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import com.atf.core.RunConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import java.util.stream.StreamSupport;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** Consumer qualification executes the physical publication and preserves native wrapper discovery. */
public final class SharedGovernanceAdoptionTest {
    private static final String CONSUMER_SPACING_CASE = "com.atf.governance.JavaSeparationRulesTest#";
    private static final String PRODUCER_SPACING_TEST = "atf.governance.jvm.JavaDeclarationSpacingTest";
    private static final Map<String, String> PRODUCER_OWNED_SPACING_CASES = Map.of(
            CONSUMER_SPACING_CASE + "commentOnlyLinesAndBlankLinesInsideCommentsCannotSupplySeparation",
            PRODUCER_SPACING_TEST + "#commentInternalBlanksAndAnnotationFormattingCannotSatisfyEitherPolicy",
            CONSUMER_SPACING_CASE + "annotationsBelongToTheirMethodAndCannotDonateInternalBlankLines",
            PRODUCER_SPACING_TEST + "#commentInternalBlanksAndAnnotationFormattingCannotSatisfyEitherPolicy",
            CONSUMER_SPACING_CASE + "bodylessInterfaceMethodsRecordsAndAnonymousTypesKeepTheirOwnBoundaries",
            PRODUCER_SPACING_TEST + "#actualMethodsConstructorsAndNestedTypesKeepTheirOwnAdjacency");

    @Test public void actualLoadedGovernancePairMatchesItsRecordedRoleAndHash() throws Exception {
        Path root = RunConfiguration.findRoot();
        JsonNode role = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        Assertions.assertEquals(ConsumerGovernancePolicy.GOVERNANCE_COORDINATE, role.path("coordinate").asText());
        Assertions.assertEquals(ConsumerGovernancePolicy.PUBLICATION_SCHEMA, role.path("policySchema").asInt());
        Assertions.assertFalse(role.path("sourceIncluded").asBoolean(true));
        Assertions.assertFalse(role.path("provisional").asBoolean(), "GOV-PUBLICATION: Repair hint: seal the source-bound qualification before declaring final consumer acceptance.");
        var loaded = LibraryIdentity.loaded(MarkdownSource.class);
        for (Class<?> mechanism : List.of(DocumentationLocalLinks.class, FeedbackTableRules.class,
                TechnologyOverviewRules.class, TextIdentityRules.class, MarkdownCodeSpans.class,
                CanonicalFiles.class, CohortRules.class, SourceRoot.class, SourceInventory.class, JavaDeclarationSpacing.class,
                JavaSourceContext.class, JavaTestDeclarations.class, JavaLayerRules.class, ReviewedTestMethods.class,
                MavenProject.class,
                LegacyImplementationRules.class, NativeAnalyzerReports.class, NativeTestReports.class, NativeTestDocument.class, NativeXmlReports.class))
            Assertions.assertEquals(loaded, LibraryIdentity.loaded(mechanism),
                    "GOV-PUBLICATION: Repair hint: load " + mechanism.getName() + " from the declared Governance Kit JAR.");
        var accepted = PublishedLibrary.verify(root, descriptor(role), loaded);
        Assertions.assertEquals(role.path("coordinate").asText(), accepted.coordinate());
        requireProducerSpacingQualification(role);
        Assertions.assertEquals(1, role.path("dependencies").size());
        var lexical = role.path("dependencies").get(0);
        Assertions.assertEquals(ConsumerGovernancePolicy.LEXICAL_COORDINATE, lexical.path("coordinate").asText());
        PublishedLibrary.verifyPair(root, pair(lexical), LibraryIdentity.loaded(atf.core.files.AtfJavaSourceReferences.class));
        try (var jar = new JarFile(accepted.jar().toFile())) {
            Assertions.assertNotNull(jar.getEntry("atf/governance/markdown/MarkdownChecks.class"));
            Assertions.assertTrue(jar.stream().noneMatch(entry -> entry.getName().startsWith("com/atf/")
                    || entry.getName().startsWith("org/junit/") || entry.getName().startsWith("org/testng/")),
                    "GOV-OWNERSHIP: Repair hint: publish shared engines without consumer code or a native runner.");
        }
    }

    private static PublishedLibrary.Pair pair(JsonNode row) {
        return new PublishedLibrary.Pair(row.path("coordinate").asText(), row.path("jar").asText(), row.path("pom").asText(),
                row.path("jarSha256").asText(), row.path("pomSha256").asText());
    }

    private static PublishedLibrary.Descriptor descriptor(JsonNode row) {
        var inputs = new java.util.ArrayList<PublishedLibrary.SourceInput>();
        for (var input : row.path("producerInputFiles")) inputs.add(new PublishedLibrary.SourceInput(
                input.path("path").asText(), input.path("sha256").asText()));
        var qualification = row.path("nativeQualification");
        return new PublishedLibrary.Descriptor(row.path("coordinate").asText(), row.path("jar").asText(), row.path("pom").asText(),
                row.path("jarSha256").asText(), row.path("pomSha256").asText(), row.path("sourceIncluded").asBoolean(true),
                row.path("producerSourceInputsSha256").asText(), inputs, new PublishedLibrary.Qualification(
                        qualification.path("tests").asInt(), qualification.path("failures").asInt(-1),
                        qualification.path("errors").asInt(-1), qualification.path("skipped").asInt(-1)));
    }

    @Test public void admissionRejectsEmptyOrMissingScopeAndOmittedExecutedRules(@TempDir Path fixture) throws Exception {
        Path root = RunConfiguration.findRoot();
        var required = ConsumerGovernancePolicy.MODULES.stream().map(module -> module + "/README.md").toList();
        Assertions.assertEquals(required.size(), ProjectScope.required(root, required).files().size());
        Assertions.assertThrows(java.io.IOException.class, () -> ProjectScope.required(root, List.of()));
        Assertions.assertThrows(java.io.IOException.class, () -> ProjectScope.required(fixture, required));
        Set<String> rules = ConsumerGovernancePolicy.REQUIRED_DOCUMENT_RULES;
        var executed = new HashSet<String>();
        String path = "docs/guide.md";
        for (var probe : List.of(
                new DocumentationProbe("DOC-FENCE-LANGUAGE", "```\nexample\n```", "```text\nexample\n```"),
                new DocumentationProbe("DOC-DISCLOSURE", "<details>\n<summary>Execution recipe</summary>",
                        "<details>\n<summary>Execution recipe</summary>\n\nRead the result.\n\n</details>"),
                new DocumentationProbe("DOC-TABLE-SHAPE", "| Step | Proof |\n| --- | --- |\n| Verify |",
                        "| Step | Proof |\n| --- | --- |\n| Verify | Original outcome |"),
                new DocumentationProbe("DOC-READING", "word ".repeat(120), "- Verify the original outcome."),
                new DocumentationProbe("DOC-STYLE", "<style>body{width:1px}</style>", "Read the result."),
                new DocumentationProbe("DOC-COMMAND", "mvn verify", "<details>\n<summary>Execution recipe</summary>\n\n```powershell\nmvn verify\n```\n\n</details>"))) {
            var invalid = DocumentationRules.inspect(fixture, path, probe.invalid());
            var matched = invalid.stream().filter(finding -> finding.rule().equals(probe.rule())).toList();
            Assertions.assertFalse(matched.isEmpty(), () -> "GOV-ADOPTION: execute " + probe.rule() + " through DocumentationRules: " + invalid);
            for (var finding : matched) {
                Assertions.assertEquals(path, finding.path());
                Assertions.assertTrue(finding.observed().startsWith("line "));
                Assertions.assertTrue(finding.hint().contains("Recheck:"));
                executed.add(finding.rule());
            }
            var repaired = DocumentationRules.inspect(fixture, path, probe.repaired());
            Assertions.assertTrue(repaired.isEmpty(), () -> "GOV-ADOPTION: recheck the repaired " + probe.rule() + " fixture: " + repaired);
        }
        Admission.requireRules(rules, executed);
        Assertions.assertThrows(IllegalStateException.class, () -> Admission.requireRules(rules, Set.of("DOC-DISCLOSURE")));
    }

    private record DocumentationProbe(String rule, String invalid, String repaired) { }

    @Test public void commonToolingCannotLeakIntoApplicationProductionEdges() throws Exception {
        String dependency = "<project><dependencies><dependency><groupId>atf.api</groupId>"
                + "<artifactId>atf-governance-kit</artifactId></dependency></dependencies></project>";
        Assertions.assertTrue(MavenRules.inspect("atf-governance", dependency).isEmpty());
        for (String module : ConsumerGovernancePolicy.MODULES) if (!module.equals("atf-governance"))
            Assertions.assertTrue(MavenRules.inspect(module, dependency).stream().anyMatch(finding ->
                    finding.rule().equals("MAVEN-OWNER") && finding.path().equals(module + "/pom.xml") && !finding.hint().isBlank()));
    }

    @Test public void nativeJupiterDiscoveryPreservesEveryPreviouslyOwnedIdentity() throws Exception {
        Set<String> expected;
        try (var source = getClass().getResourceAsStream("/governance/native-identities.txt")) {
            Assertions.assertNotNull(source);
            expected = Set.copyOf(new String(source.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList());
        }
        Assertions.assertEquals(78, expected.size(), "GOV-NATIVE-BASELINE: Repair hint: retain the original independent identities.");
        // Preserve the published baseline and make the reviewed catalog-boundary renames explicit.
        var renames = Map.of(
                "com.atf.governance.ArtifactReleaseTest#onlyTheLatestTwoIdentifiedEvidenceReleasesRemain",
                "com.atf.governance.ArtifactReleaseTest#onlySelectedExtentOriginalsAndNavigationRemainInThePublishedCatalog",
                "com.atf.governance.ArtifactReleaseTest#renderingAndPairedDocumentationReviewsBindTheActualFiles",
                "com.atf.governance.ArtifactReleaseTest#retainedHtmlKeepsNamedPassedScenariosAndReadableAuthoredComparisons");
        Assertions.assertTrue(expected.containsAll(renames.keySet()), "GOV-NATIVE-MIGRATION: retain an explicit original identity for each reviewed rename.");
        expected = expected.stream().map(identity -> renames.getOrDefault(identity, identity)).collect(java.util.stream.Collectors.toUnmodifiableSet());
        Path classes = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        var request = LauncherDiscoveryRequestBuilder.request().selectors(DiscoverySelectors.selectClasspathRoots(Set.of(classes)))
                .filters(org.junit.platform.launcher.EngineFilter.includeEngines("junit-jupiter")).build();
        var plan = LauncherFactory.create().discover(request); var discovered = new HashSet<String>();
        for (var root : plan.getRoots()) for (var test : plan.getDescendants(root)) if (test.isTest())
            test.getSource().filter(MethodSource.class::isInstance).map(MethodSource.class::cast)
                    .ifPresent(method -> discovered.add(method.getClassName() + '#' + method.getMethodName()));
        requireConsumerDiscovery(expected, discovered);
        try (var source = getClass().getResourceAsStream("/governance/native-identities-3011fbc.txt")) {
            Assertions.assertNotNull(source, "GOV-NATIVE-BASELINE: retain the actual independent pre-migration discovery inventory.");
            var actualBaseline = new String(source.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList();
            Assertions.assertEquals(109, actualBaseline.size());
            requireConsumerDiscovery(Set.copyOf(actualBaseline), discovered);
        }
    }

    private static void requireConsumerDiscovery(Set<String> baseline, Set<String> discovered) {
        Assertions.assertTrue(baseline.containsAll(PRODUCER_OWNED_SPACING_CASES.keySet()),
                "GOV-NATIVE-MIGRATION: retain the original inventory of the transferred spacing cases.");
        var copied = new HashSet<>(PRODUCER_OWNED_SPACING_CASES.keySet());
        copied.retainAll(discovered);
        Assertions.assertTrue(copied.isEmpty(),
                () -> "GOV-NATIVE-MIGRATION: remove duplicated producer spacing cases " + copied);
        var missing = new HashSet<>(baseline);
        missing.removeAll(PRODUCER_OWNED_SPACING_CASES.keySet());
        missing.removeAll(discovered);
        Assertions.assertTrue(missing.isEmpty(),
                () -> "GOV-NATIVE-DISCOVERY: Repair hint: restore actual Jupiter discovery for " + missing);
    }

    private static void requireProducerSpacingQualification(JsonNode role) {
        String path = "src/test/java/" + PRODUCER_SPACING_TEST.replace('.', '/') + ".java";
        String sha256 = "40daf9f0f27aa1e8b562c92a88dcf80f0ed4627ea8536f453610dddcbcd92b78";
        boolean sealedTest = StreamSupport.stream(role.path("producerInputFiles").spliterator(), false).anyMatch(input ->
                input.path("path").asText().equals(path) && input.path("sha256").asText().equals(sha256));
        var reports = role.path("nativeQualification").path("reportFiles");
        boolean qualifiedReport = StreamSupport.stream(reports.spliterator(), false)
                .anyMatch(report -> report.asText().equals("TEST-" + PRODUCER_SPACING_TEST + ".xml"));
        Assertions.assertTrue(sealedTest && qualifiedReport, () ->
                "GOV-NATIVE-MIGRATION: recheck the sealed producer test and its qualified native report for "
                        + PRODUCER_OWNED_SPACING_CASES);
    }
}
