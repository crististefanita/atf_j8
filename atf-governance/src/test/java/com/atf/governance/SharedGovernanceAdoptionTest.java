package com.atf.governance;

import atf.governance.Admission;
import atf.governance.LibraryIdentity;
import atf.governance.ProjectScope;
import atf.governance.publication.PublishedLibrary;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import atf.governance.reports.NativeTestReports;
import atf.governance.reports.NativeXmlReports;
import com.atf.core.RunConfiguration;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.support.descriptor.MethodSource;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;

/** Consumer qualification executes the physical publication and preserves native wrapper discovery. */
public final class SharedGovernanceAdoptionTest {
    @Test public void actualLoadedGovernancePairMatchesItsRecordedRoleAndHash() throws Exception {
        Path root = RunConfiguration.findRoot();
        JsonNode role = new ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("governanceLibrary");
        Assertions.assertEquals(ConsumerGovernancePolicy.GOVERNANCE_COORDINATE, role.path("coordinate").asText());
        Assertions.assertEquals(ConsumerGovernancePolicy.PUBLICATION_SCHEMA, role.path("policySchema").asInt());
        Assertions.assertFalse(role.path("sourceIncluded").asBoolean(true));
        Assertions.assertFalse(role.path("provisional").asBoolean(), "GOV-PUBLICATION: Repair hint: seal the source-bound qualification before declaring final consumer acceptance.");
        var loaded = LibraryIdentity.loaded(MarkdownSource.class);
        for (Class<?> reader : List.of(NativeTestReports.class, NativeXmlReports.class))
            Assertions.assertEquals(loaded, LibraryIdentity.loaded(reader),
                    "GOV-PUBLICATION: Repair hint: load the native XML readers from the same declared Governance Kit JAR.");
        var accepted = PublishedLibrary.verify(root, descriptor(role), loaded);
        Assertions.assertEquals(role.path("coordinate").asText(), accepted.coordinate());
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

    @Test public void admissionRejectsEmptyOrMissingScopeAndOmittedExecutedRules() throws Exception {
        Path root = RunConfiguration.findRoot();
        var required = ConsumerGovernancePolicy.MODULES.stream().map(module -> module + "/README.md").toList();
        Assertions.assertEquals(10, ProjectScope.required(root, required).files().size());
        Assertions.assertThrows(java.io.IOException.class, () -> ProjectScope.required(root, List.of()));
        Assertions.assertThrows(java.io.IOException.class, () -> ProjectScope.required(root, List.of("missing-required.md")));
        Assertions.assertThrows(java.io.IOException.class, () -> ProjectScope.required(root, List.of("../README.md")));
        Set<String> rules = ConsumerGovernancePolicy.REQUIRED_DOCUMENT_RULES;
        var executed = new HashSet<String>();
        MarkdownChecks.typedFences(MarkdownSource.parse("\u0060\u0060\u0060\nexample\n\u0060\u0060\u0060")).forEach(check -> executed.add(check.code()));
        MarkdownChecks.disclosures(MarkdownSource.parse("<details><summary>Open</summary>\n")).forEach(check -> executed.add(check.code()));
        MarkdownChecks.tables(MarkdownSource.parse("| One | Two |\n|---|---|\n| one |\n")).forEach(check -> executed.add(check.code()));
        MarkdownChecks.prose(MarkdownSource.parse("word ".repeat(120)), ConsumerGovernancePolicy.PROSE_CHARACTERS)
                .forEach(check -> executed.add(check.code()));
        MarkdownChecks.presentation(MarkdownSource.parse("<style>body{width:1px}</style>"), java.util.regex.Pattern.compile("<style>"))
                .forEach(check -> executed.add(check.code()));
        MarkdownChecks.collapsedCommands(MarkdownSource.parse("mvn verify"), java.util.regex.Pattern.compile("^mvn "), Set.of())
                .forEach(check -> executed.add(check.code()));
        Admission.requireRules(rules, executed);
        Assertions.assertThrows(IllegalStateException.class, () -> Admission.requireRules(rules, Set.of("DOC-DISCLOSURE")));
        Assertions.assertThrows(IllegalArgumentException.class, () -> Admission.requireRules(Set.of(), executed));
    }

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
        var renames = java.util.Map.of(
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
        var missing = new HashSet<>(expected); missing.removeAll(discovered);
        Assertions.assertTrue(missing.isEmpty(), "GOV-NATIVE-DISCOVERY: Repair hint: restore actual Jupiter discovery for " + missing);
        try (var source = getClass().getResourceAsStream("/governance/native-identities-3011fbc.txt")) {
            Assertions.assertNotNull(source, "GOV-NATIVE-BASELINE: retain the actual independent pre-migration discovery inventory.");
            var actualBaseline = new String(source.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList();
            Assertions.assertEquals(109, actualBaseline.size());
            var missingCurrent = new HashSet<>(actualBaseline); missingCurrent.removeAll(discovered);
            Assertions.assertTrue(missingCurrent.isEmpty(), "GOV-NATIVE-DISCOVERY: Restore actual pre-migration Jupiter methods " + missingCurrent);
        }
    }
}
