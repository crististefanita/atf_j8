package com.atf.governance;

import com.atf.governance.maven.MavenRules;
import atf.governance.jvm.JavaSourceContext;
import atf.governance.ownership.LegacyImplementationRules;
import com.atf.governance.evidence.ReportCatalogRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class OwnershipRulesTest {
    @TempDir Path root;

    @Test public void misplacedPolicyAndEmptyLegacyFoldersHaveAnOwnedRepair() throws Exception {
        Path old = Files.createDirectories(root.resolve("atf-shop/governance"));
        assertRule(GovernanceOwnershipRules.inspect(root), "GOVERNANCE-OWNER");
        Path policy = Files.writeString(old.resolve("evidence-contract.json"), "{}");
        Path owner = Files.createDirectories(root.resolve("atf-governance/contracts/shop"));
        Files.move(policy, owner.resolve(policy.getFileName())); Files.delete(old);
        Assertions.assertTrue(GovernanceOwnershipRules.inspect(root).isEmpty());
        Path source = Files.createDirectories(root.resolve("atf-shop/src/main/java/com/atf/shop"));
        Files.writeString(source.resolve("ShopContractTest.java"), "domain validation");
        Assertions.assertTrue(GovernanceOwnershipRules.inspect(root).isEmpty(), "Component contract checks remain with their actual runtime owner.");
    }

    @Test public void governanceImportsAndQualifiedCallsCannotLeakIntoOtherOwners() throws Exception {
        String path = "atf-shop/src/test/java/com/atf/shop/Probe.java";
        for (String source : List.of("package com.atf.shop; import com.atf.governance.BoundaryRules; class Probe {}",
                "package com.atf.shop; class Probe { com.atf.governance.review.contract.ReviewContract contract; }"))
            assertRule(BoundaryRules.inspect("atf-shop", path, source), "GOVERNANCE-DEPENDENCY");
        Assertions.assertTrue(BoundaryRules.inspect("atf-shop", path,
                "package com.atf.shop; class Probe { String example = \"com.atf.governance.BoundaryRules\"; }").isEmpty());
    }

    @Test public void copiedGovernanceTypesCannotHideBehindAnApplicationNamespace() throws Exception {
        String path = "atf-shop/src/test/java/com/atf/shop/ReviewContract.java";
        for (String type : List.of("ReviewContract", "GenericNamingRules", "MarkdownAnchors"))
            assertRule(BoundaryRules.inspect("atf-shop", path.replace("ReviewContract", type),
                    "package com.atf.shop; class " + type + " {}"), "GOVERNANCE-OWNER");
        Assertions.assertTrue(BoundaryRules.inspect("atf-shop-contracts",
                "atf-shop-contracts/src/test/java/com/atf/shop/contracts/ShopApiRulesTest.java",
                "package com.atf.shop.contracts; class ShopApiRulesTest {}").isEmpty());
        var profile = GovernanceProfiles.legacy();
        String oldType = profile.catalog().typeNames().stream().sorted().findFirst().orElseThrow();
        Path copied = write("atf-governance/src/main/java/relocated/" + oldType + ".java");
        Files.writeString(copied, "package relocated;\nclass " + oldType + " {}");
        try (var context = JavaSourceContext.analyze(root, List.of(copied))) {
            var findings = LegacyImplementationRules.inspect(context, profile);
            Assertions.assertTrue(findings.stream().anyMatch(finding -> finding.code().equals("GOV-LEGACY-TYPE")
                    && finding.file().equals(root.relativize(copied)) && finding.line() == 2 && !finding.hint().isBlank()),
                    findings::toString);
        }
        Files.writeString(copied, "package relocated;\nclass ProjectSpecificCheck {}");
        try (var context = JavaSourceContext.analyze(root, List.of(copied))) {
            var findings = LegacyImplementationRules.inspect(context, profile);
            Assertions.assertTrue(findings.isEmpty(), findings::toString);
        }
    }

    @Test public void reportCatalogRejectsAuxiliaryFilesAndEmptyFoldersAndAcceptsTheirRemoval() throws Exception {
        write("artifacts/README.md");
        write("artifacts/component/README.md");
        String release = "artifacts/e2e/";
        write(release + "README.md");
        for (String engine : List.of("selenium", "playwright")) {
            write(release + engine + "/extent-report.html");
        }
        write("artifacts/component/runs/quality-review/summary.tsv");
        write("artifacts/e2e/runs/shop/extent-report.html");
        Assertions.assertTrue(ReportCatalogRules.inspect(root).isEmpty());
        Path json = write(release + "release.json");
        Path folder = Files.createDirectories(root.resolve("artifacts/e2e/unowned"));
        var rejected = ReportCatalogRules.inspect(root);
        assertRule(rejected, "REPORT-CONTENT");
        assertRule(rejected, "REPORT-FOLDER");
        Files.delete(json);
        Files.delete(folder);
        Path receipt = write("artifacts/component/reporting-j34/verification.json");
        Path guide = write("artifacts/component/reporting-j34/README.md");
        assertRule(ReportCatalogRules.inspect(root), "REPORT-LIBRARY");
        Files.delete(receipt);
        Files.delete(guide);
        Files.delete(guide.getParent());
        Assertions.assertTrue(ReportCatalogRules.inspect(root).isEmpty());
        Files.delete(root.resolve(release + "selenium/extent-report.html"));
        assertRule(ReportCatalogRules.inspect(root), "REPORT-MISSING");
    }

    @Test public void datedCopiesOfAnAcceptedReportAreRefusedByTheStableCatalog() throws Exception {
        write("artifacts/README.md");
        write("artifacts/component/README.md");
        write("artifacts/e2e/README.md");
        write("artifacts/e2e/playwright/extent-report.html");
        write("artifacts/e2e/selenium/extent-report.html");
        Path dated = write("artifacts/releases/20261202-120000/playwright/extent-report.html");
        assertRule(ReportCatalogRules.inspect(root), "REPORT-FOLDER");
        assertRule(ReportCatalogRules.inspect(root), "REPORT-CONTENT");
        Files.move(dated, root.resolve("external-history.html"));
        Files.delete(dated.getParent());
        Files.delete(dated.getParent().getParent());
        Files.delete(dated.getParent().getParent().getParent());
        Assertions.assertTrue(ReportCatalogRules.inspect(root).isEmpty());
    }

    @Test public void dependencyModelsRejectGovernanceInEveryOtherProductionOwner() throws Exception {
        String dependency = "<dependency><groupId>com.atf</groupId><artifactId>atf-governance</artifactId></dependency>";
        for (String module : List.of("atf-shop", "atf-rag", "atf-core", "atf-reporting")) for (String scope : List.of("", "test", "provided", "runtime")) {
            String scoped = dependency.replace("</dependency>", "<scope>" + scope + "</scope></dependency>");
            assertRule(MavenRules.inspect(module, "<project><dependencies>" + scoped + "</dependencies></project>"), "MAVEN-OWNER");
        }
    }

    private Path write(String relative) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); return Files.writeString(file, "original bytes");
    }

    private static void assertRule(List<BoundaryRules.Finding> findings, String rule) {
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && !row.path().isBlank()
                && !row.observed().isBlank() && !row.hint().isBlank()), findings.toString());
    }
}
