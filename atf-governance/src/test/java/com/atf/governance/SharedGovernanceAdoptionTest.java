package com.atf.governance;

import com.atf.governance.maven.MavenRules;
import atf.governance.Admission;
import atf.governance.LibraryIdentity;
import atf.governance.ProjectScope;
import atf.governance.changes.TestChangeGate;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.tables.EvidenceTableRules;
import atf.governance.documentation.profiled.FeedbackTableRules;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.documentation.profiled.TextIdentityRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.evidence.CohortRules;
import atf.governance.evidence.OrderedExecutionEvidence;
import atf.governance.evidence.SourceCitations;
import atf.governance.jvm.JavaDeclarationSpacing;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.jvm.JavaSourceRules;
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
import atf.governance.sources.MavenSourceOwnership;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import com.atf.core.RunConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** Consumer qualification executes the physical publication and preserves native wrapper discovery. */
public final class SharedGovernanceAdoptionTest {
    private static final String TRANSFERRED_TESTS = "/governance/producer-owned-tests.tsv";

    @Test public void actualLoadedGovernancePairMatchesItsRecordedRoleAndHash() throws Exception {
        Path root = RunConfiguration.findRoot();
        JsonNode role = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        Assertions.assertEquals(ConsumerGovernancePolicy.GOVERNANCE_COORDINATE, role.path("coordinate").asText());
        Assertions.assertEquals(ConsumerGovernancePolicy.PUBLICATION_SCHEMA, role.path("policySchema").asInt());
        Assertions.assertFalse(role.path("sourceIncluded").asBoolean(true));
        Assertions.assertFalse(role.path("provisional").asBoolean(), "GOV-PUBLICATION: Repair hint: seal the source-bound qualification before declaring final consumer acceptance.");
        var loaded = LibraryIdentity.loaded(MarkdownSource.class);
        for (Class<?> mechanism : List.of(DocumentationLocalLinks.class, EvidenceTableRules.class, FeedbackTableRules.class,
                TechnologyOverviewRules.class, TextIdentityRules.class, MarkdownCodeSpans.class,
                CanonicalFiles.class, CohortRules.class, OrderedExecutionEvidence.class, SourceCitations.class, TestChangeGate.class,
                MavenSourceOwnership.class, SourceRoot.class, SourceInventory.class,
                JavaDeclarationSpacing.class, JavaSourceContext.class,
                JavaSourceRules.class, JavaTestDeclarations.class, JavaLayerRules.class, ReviewedTestMethods.class,
                MavenProject.class,
                LegacyImplementationRules.class, NativeAnalyzerReports.class, NativeTestReports.class, NativeTestDocument.class, NativeXmlReports.class))
            Assertions.assertEquals(loaded, LibraryIdentity.loaded(mechanism),
                    "GOV-PUBLICATION: Repair hint: load " + mechanism.getName() + " from the declared Governance Kit JAR.");
        var accepted = PublishedLibrary.verify(root, descriptor(role), loaded);
        Assertions.assertEquals(role.path("coordinate").asText(), accepted.coordinate());
        requireProducerQualification(role, transferredTests());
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
                new DocumentationProbe("DOC-TABLE-SHAPE", "| Step | |\n| --- | --- |\n| Verify | Original outcome |",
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
                Assertions.assertTrue(finding.hint().contains("Owner: " + path + ".")
                        && finding.hint().contains("Recheck:"));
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
            expected = Set.copyOf(new String(source.readAllBytes(), StandardCharsets.UTF_8).lines().toList());
        }
        Assertions.assertEquals(78, expected.size(), "GOV-NATIVE-BASELINE: Repair hint: retain the original independent identities.");
        // Preserve both baselines through the move from cohort copies to original before/after evidence.
        var retainedEvidenceRenames = Map.of(
                "com.atf.governance.ArtifactReleaseTest#thePublishedCatalogKeepsSelectedExtentOriginalsAndTheQualifiedShopCohort",
                "com.atf.governance.ArtifactReleaseTest#retainsTwoIndependentRunsWithTheSameShopContract",
                "com.atf.governance.ProjectGovernanceTest#retainedExtentArtifactIsCheckedAsEvidenceNotAsSourceText",
                "com.atf.governance.ProjectGovernanceTest#retainedExtentReportsExposeTheOwnedShopComparisons");
        var renames = Map.of(
                "com.atf.governance.ArtifactReleaseTest#onlyTheLatestTwoIdentifiedEvidenceReleasesRemain",
                "com.atf.governance.ArtifactReleaseTest#thePublishedCatalogKeepsSelectedExtentOriginalsAndTheQualifiedShopCohort",
                "com.atf.governance.ArtifactReleaseTest#renderingAndPairedDocumentationReviewsBindTheActualFiles",
                "com.atf.governance.ArtifactReleaseTest#retainedHtmlKeepsNamedPassedScenariosAndReadableAuthoredComparisons");
        Assertions.assertTrue(expected.containsAll(renames.keySet()), "GOV-NATIVE-MIGRATION: retain an explicit original identity for each reviewed rename.");
        expected = expected.stream().map(identity -> renames.getOrDefault(identity, identity))
                .map(identity -> retainedEvidenceRenames.getOrDefault(identity, identity))
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        Path classes = Path.of(getClass().getProtectionDomain().getCodeSource().getLocation().toURI());
        var request = LauncherDiscoveryRequestBuilder.request().selectors(DiscoverySelectors.selectClasspathRoots(Set.of(classes)))
                .filters(org.junit.platform.launcher.EngineFilter.includeEngines("junit-jupiter")).build();
        var previousOwners = Map.of(
                com.atf.governance.application.ApplicationAlignmentTest.class.getName(), "com.atf.governance.ApplicationAlignmentTest",
                com.atf.governance.application.ApplicationOwnershipRulesTest.class.getName(), "com.atf.governance.ApplicationOwnershipRulesTest",
                com.atf.governance.documentation.DocumentationRulesTest.class.getName(), "com.atf.governance.DocumentationRulesTest",
                com.atf.governance.publication.ArtifactReleaseTest.class.getName(), "com.atf.governance.ArtifactReleaseTest",
                com.atf.governance.publication.ReportingPublicationTest.class.getName(), "com.atf.governance.ReportingPublicationTest");
        var plan = LauncherFactory.create().discover(request); var discovered = new HashSet<String>();
        for (var root : plan.getRoots()) for (var test : plan.getDescendants(root)) if (test.isTest())
            test.getSource().filter(MethodSource.class::isInstance).map(MethodSource.class::cast)
                    .ifPresent(method -> discovered.add(previousOwners.getOrDefault(method.getClassName(), method.getClassName()) + '#' + method.getMethodName()));
        var transferred = transferredTests().keySet();
        var copied = new HashSet<>(transferred);
        copied.retainAll(discovered);
        Assertions.assertTrue(copied.isEmpty(),
                () -> "GOV-NATIVE-MIGRATION: remove duplicated producer-owned cases " + copied);
        requireConsumerDiscovery(expected, discovered, transferred);
        Assertions.assertTrue(discovered.containsAll(Set.of(
                "com.atf.governance.JavaGovernanceTest#reactorJavaPackagesUseThePublishedJ0Budget",
                "com.atf.governance.JavaGovernanceTest#ninthGovernanceFileIsRejectedUntilItMovesToAnOwnedPackage")),
                "GOV-NATIVE-DISCOVERY: run the published package-budget controls in Jupiter.");
        try (var source = getClass().getResourceAsStream("/governance/native-identities-3011fbc.txt")) {
            Assertions.assertNotNull(source, "GOV-NATIVE-BASELINE: retain the actual independent pre-migration discovery inventory.");
            var actualBaseline = new String(source.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
            Assertions.assertEquals(109, actualBaseline.size());
            var catalogRename = Map.of(
                    "com.atf.governance.ArtifactReleaseTest#onlySelectedExtentOriginalsAndNavigationRemainInThePublishedCatalog",
                    "com.atf.governance.ArtifactReleaseTest#thePublishedCatalogKeepsSelectedExtentOriginalsAndTheQualifiedShopCohort",
                    "com.atf.governance.OwnershipRulesTest#sameDayCohortsRequireARealUtcTimestampInsteadOfTopicAlphabeticalOrder",
                    "com.atf.governance.OwnershipRulesTest#datedCopiesOfAnAcceptedReportAreRefusedByTheStableCatalog");
            Assertions.assertTrue(actualBaseline.containsAll(catalogRename.keySet()), "GOV-NATIVE-MIGRATION: retain the original dated-catalog identity.");
            var currentBaseline = actualBaseline.stream().map(identity -> catalogRename.getOrDefault(identity, identity))
                    .map(identity -> retainedEvidenceRenames.getOrDefault(identity, identity))
                    .collect(java.util.stream.Collectors.toUnmodifiableSet());
            requireConsumerDiscovery(currentBaseline, discovered, transferred);
        }
    }

    private static void requireConsumerDiscovery(Set<String> baseline, Set<String> discovered, Set<String> transferred) {
        var missing = new HashSet<>(baseline);
        missing.removeAll(transferred);
        missing.removeAll(discovered);
        Assertions.assertTrue(missing.isEmpty(),
                () -> "GOV-NATIVE-DISCOVERY: Repair hint: restore actual Jupiter discovery for " + missing);
    }

    private static Map<String, String> transferredTests() throws IOException {
        var ownership = new LinkedHashMap<String, String>();
        try (var source = SharedGovernanceAdoptionTest.class.getResourceAsStream(TRANSFERRED_TESTS)) {
            Assertions.assertNotNull(source, "GOV-NATIVE-MIGRATION: restore the transferred test inventory.");
            for (String line : new String(source.readAllBytes(), StandardCharsets.UTF_8).lines().toList()) {
                var columns = line.split("\t", -1);
                Assertions.assertTrue(columns.length == 2 && columns[0].matches("com\\.atf\\.[\\w.]+#\\w+")
                                && columns[1].matches("atf\\.governance\\.[\\w.]+#\\w+"),
                        () -> "GOV-NATIVE-MIGRATION: declare one consumer and one producer test identity: " + line);
                Assertions.assertNull(ownership.putIfAbsent(columns[0], columns[1]),
                        () -> "GOV-NATIVE-MIGRATION: duplicate transfer for " + columns[0]);
            }
        }
        Assertions.assertFalse(ownership.isEmpty(), "GOV-NATIVE-MIGRATION: restore the reviewed transfers.");
        return ownership;
    }

    private static void requireProducerQualification(JsonNode role, Map<String, String> ownership) {
        Set<String> sealedPaths = new HashSet<>();
        for (var input : role.path("producerInputFiles")) sealedPaths.add(input.path("path").asText());
        var nativeQualification = role.path("nativeQualification");
        Set<String> qualified = new HashSet<>();
        for (String identity : textEntries(nativeQualification.path("caseIdentities"))) {
            int parameters = identity.indexOf('(', identity.indexOf('#') + 1);
            qualified.add(parameters < 0 ? identity : identity.substring(0, parameters));
        }
        Set<String> reports = textEntries(nativeQualification.path("reportFiles"));
        ownership.forEach((consumer, producer) -> {
            String ownerClass = producer.substring(0, producer.indexOf('#'));
            String path = "src/test/java/" + ownerClass.replace('.', '/') + ".java";
            Assertions.assertTrue(sealedPaths.contains(path) && reports.contains("TEST-" + ownerClass + ".xml")
                            && qualified.contains(producer),
                    () -> "GOV-NATIVE-MIGRATION: qualify the sealed producer test " + producer + " for " + consumer);
        });
    }

    private static Set<String> textEntries(JsonNode array) {
        var entries = new HashSet<String>();
        for (var entry : array) entries.add(entry.asText());
        return entries;
    }
}
