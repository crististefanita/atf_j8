package com.atf.governance.review;

import com.atf.governance.evidence.SourceOwnerProfile;
import com.atf.governance.review.contract.ReviewContract;
import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class ReviewContractTest {
    private static final String POLICY = "atf-governance/contracts/example/acceptance.json";
    private static final String VALID = """
            {"schemaVersion":1,"scenarios":[
              {"testClass":"org.example.FirstIT","method":"reads","evidence":"UI_ONLY"},
              {"testClass":"org.example.SecondIT","method":"submits","evidence":"UI_API"}],
             "parity":{"expectedValues":[{"owner":"API","comparison":"Record key","format":"ULID"}],"routeSegments":["records"]},
             "executionConfiguration":[],"supportingSources":[]}
            """;
    @TempDir Path allocation;

    @Test public void anotherApplicationOwnsItsSelectionWithoutChangingTheAlgorithm() throws Exception {
        Assertions.assertNull(ReviewContract.class.getResource("/test-alignment.json"),
                "RAG-APPLICATION-OWNER: Repair hint: remove retired application resources from the shared classpath; recheck with mvn -pl atf-governance -am clean verify.");
        Path root = project(); var contract = ReviewContract.load(root);
        Assertions.assertEquals(2, contract.scenarios().size());
        Assertions.assertEquals(ReviewContract.Mode.UI_API, contract.scenarios().get("org.example.SecondIT#submits"));
        Assertions.assertEquals(java.util.Set.of(POLICY, ReviewContract.SELECTOR), contract.inputs().keySet());
        Assertions.assertEquals(CanonicalFiles.digest(root.resolve(POLICY)), contract.inputs().get(POLICY));
        Assertions.assertTrue(contract.configurationFiles().isEmpty());
    }

    @Test public void malformedAndCoercedPoliciesHaveExactOwnedRepairHints() throws Exception {
        Path root = project();
        for (String mutation : List.of(VALID.replace("\"schemaVersion\":1", "\"schemaVersion\":\"1\""),
                VALID.replace("\"evidence\":\"UI_API\"", "\"evidence\":\"OPTIONAL\""),
                VALID.replace("\"format\":\"ULID\"", "\"format\":\"ANY_REGEX\""),
                VALID.replace("\"routeSegments\":[\"records\"]", "\"routeSegments\":[\".*\"]"),
                VALID.replace("\"executionConfiguration\":[]", "\"executionConfiguration\":[\"config/account.local.properties\"]"))) {
            write(root, POLICY, mutation);
            var finding = Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewContract.load(root)).finding();
            Assertions.assertEquals(POLICY, finding.path());
            Assertions.assertTrue(finding.hint().contains("Owner: " + POLICY) && finding.hint().contains("Recheck:"));
        }
        write(root, POLICY, VALID);
        Assertions.assertEquals(2, ReviewContract.load(root).scenarios().size());
    }

    @Test public void duplicateIdentityAndRulesCannotInflateOrWaiveTheCohort() throws Exception {
        Path root = project();
        var policy = (ObjectNode) JsonEvidence.read(VALID);
        var scenarios = policy.withArray("scenarios"); scenarios.add(scenarios.get(0).deepCopy());
        write(root, POLICY, policy.toString());
        Assertions.assertEquals("RAG-CONTRACT-SELECTION", Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewContract.load(root)).finding().rule());
        policy = (ObjectNode) JsonEvidence.read(VALID);
        var rules = ((ObjectNode) policy.path("parity")).withArray("expectedValues"); rules.add(rules.get(0).deepCopy());
        write(root, POLICY, policy.toString());
        Assertions.assertEquals("RAG-CONTRACT-NORMALIZATION", Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewContract.load(root)).finding().rule());
    }

    @Test public void contractPathsStayAtTheApplicationOwner() throws Exception {
        Path root = project();
        write(root, ReviewContract.SELECTOR, "{\"schemaVersion\":1,\"contract\":\"../outside.json\"}");
        Assertions.assertEquals("RAG-CONTRACT-OWNER", Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewContract.load(root)).finding().rule());
        write(root, ReviewContract.SELECTOR, "{\"schemaVersion\":1,\"contract\":\"" + POLICY + "\"}");
        write(root, POLICY, VALID.replace("\"supportingSources\":[]", "\"supportingSources\":[\"config/foreign.json\"]"));
        Assertions.assertEquals("RAG-CONTRACT-OWNER", Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewContract.load(root)).finding().rule());
    }

    @Test public void normalizationPreservesUndeclaredValuesNamesAndOwners() throws Exception {
        Path root = project(); var policy = ReviewContract.load(root).parity();
        String first = "01m8sky3stbfd642367n679ent", second = "01M8SHN6ZA7G6K78E157HNTWYF";
        Assertions.assertEquals(policy.expected("API", "Record key", first), policy.expected("API", "Record key", second));
        Assertions.assertNotEquals(policy.expected("UI", "Record key", first), policy.expected("UI", "Record key", second));
        Assertions.assertNotEquals(policy.expected("API", "Total", first), policy.expected("API", "Total", second));
        Assertions.assertNotEquals(policy.url("/undeclared/" + first), policy.url("/undeclared/" + second));
        Assertions.assertEquals(policy.url("/records/" + first + "?quantity=2"), policy.url("/records/" + second + "?quantity=2"));
        Assertions.assertNotEquals(policy.url("/records/" + first + "?quantity=2"), policy.url("/records/" + second + "?quantity=3"));
    }

    @Test public void aRehashedReplacementPolicyCannotBorrowTheCommittedReview() throws Exception {
        Path root = project();
        Path bundle = root.resolve("bundle");
        var modules = SourceOwnerProfile.APPLICATION_MODULES;
        var owners = SourceOwnerProfile.currentApplication();
        String firstOwner = owners.getFirst().path();
        write(root, "pom.xml", """
                <project><modules><module>%s</module></modules></project>
                """.formatted(String.join("</module><module>", modules)));
        write(root, "lib/library-provenance.json", "{\"libraries\":[]}");
        write(root, "bundle/release.json", "{\"schemaVersion\":1}");
        var missing = Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewInputs.capture(root, bundle));
        Assertions.assertEquals("RAG-OWNER-ROOT", missing.finding().rule());
        Assertions.assertTrue(missing.finding().hint().contains("missing or noncanonical owner " + firstOwner));
        Assertions.assertTrue(BundleReview.review(root, bundle, true).findings().stream()
                .anyMatch(finding -> finding.rule().equals("RAG-OWNER-ROOT")));
        for (var owner : owners)
            Files.createDirectories(root.resolve(owner.path()));
        var empty = Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewInputs.capture(root, bundle));
        Assertions.assertEquals("RAG-OWNER-ROOT", empty.finding().rule());
        Assertions.assertTrue(empty.finding().hint().contains("empty required owner " + firstOwner));
        for (var owner : owners)
            write(root, owner.path() + (owner.suffixes().contains(".java") ? "/OwnedFixture.java" : "/fixture.provider"), "owned fixture");
        for (String module : modules)
            write(root, module + "/pom.xml", "<project/>");
        git(root, "init", "-q"); git(root, "add", ".");
        git(root, "-c", "user.name=Review Fixture", "-c", "user.email=review@example.invalid", "commit", "-qm", "Pin contract");
        var receipt = JsonEvidence.object(); receipt.setAll((ObjectNode) JsonEvidence.read(JsonEvidence.write(ReviewInputs.capture(root, bundle))));
        write(root, ReviewInputs.RECEIPT, receipt.toString());
        Assertions.assertTrue(ReviewInputs.inspect(root, bundle, ReviewContract.load(root)).isEmpty());
        write(root, POLICY, VALID.replace("UI_API", "UI_ONLY"));
        var changed = ReviewContract.load(root);
        var findings = ReviewInputs.inspect(root, bundle, changed);
        Assertions.assertTrue(findings.stream().anyMatch(f -> f.rule().equals("RAG-CONTRACT-HASH")));
        receipt.set("contractInputs", JsonEvidence.read(JsonEvidence.write(changed.inputs())));
        write(root, ReviewInputs.RECEIPT, receipt.toString());
        Assertions.assertTrue(ReviewInputs.inspect(root, bundle, changed).stream().anyMatch(f -> f.rule().equals("RAG-CONTRACT-PIN")));
        Assertions.assertThrows(ReviewContract.Invalid.class, () -> ReviewInputs.capture(root, bundle));
        write(root, POLICY, VALID);
        Assertions.assertTrue(ReviewInputs.inspect(root, bundle, ReviewContract.load(root)).stream().anyMatch(f -> f.rule().equals("RAG-CONTRACT-HASH")));
        receipt.set("contractInputs", JsonEvidence.read(JsonEvidence.write(ReviewContract.load(root).inputs())));
        write(root, ReviewInputs.RECEIPT, receipt.toString());
        Assertions.assertTrue(ReviewInputs.inspect(root, bundle, ReviewContract.load(root)).isEmpty());
        write(root, "bundle/release.json", "{\"schemaVersion\":2}");
        Assertions.assertTrue(ReviewInputs.inspect(root, bundle, ReviewContract.load(root)).stream().anyMatch(f -> f.rule().equals("RAG-CONTRACT-BINDING")));
    }

    private Path project() throws Exception {
        Path root = Files.createDirectories(allocation.resolve("review space \u0218"));
        write(root, "atf-governance/pom.xml", "<project/>");
        write(root, ReviewContract.SELECTOR, "{\"schemaVersion\":1,\"contract\":\"" + POLICY + "\"}");
        write(root, POLICY, VALID); return root;
    }

    private static void write(Path root, String path, String content) throws Exception {
        Path file = root.resolve(path); Files.createDirectories(file.getParent()); Files.writeString(file, content);
    }

    private static void git(Path root, String... args) throws Exception {
        var command = new java.util.ArrayList<String>(); command.add("git"); command.addAll(List.of(args));
        var process = new ProcessBuilder(command).directory(root.toFile()).redirectErrorStream(true).start();
        String output = new String(process.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        Assertions.assertEquals(0, process.waitFor(), output);
    }
}
