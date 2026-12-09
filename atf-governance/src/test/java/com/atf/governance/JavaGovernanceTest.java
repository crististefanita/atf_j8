package com.atf.governance;

import atf.governance.packages.PackageCohesionRules;
import atf.governance.sources.SourceInventory;
import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class JavaGovernanceTest {
    private static final String MAIN = "atf-ui/src/main/java/com/atf/ui/Probe.java";

    @Test public void fullyQualifiedLegacyAnnotationsAndAssertionsCannotBypassRunnerAdmission() throws Exception {
        for (String declaration : List.of("@org.testng.annotations.Test void sample() {}",
                "@org.junit.Test void sample() {}", "void sample() { org.junit.Assert.fail(); }",
                "void sample() { junit.framework.Assert.fail(); }")) {
            var findings = BoundaryRules.inspect("atf-ui", MAIN, "package com.atf.ui; class Probe { " + declaration + " }");
            assertFinding(findings, "RUNNER-JUPITER", MAIN);
        }
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN,
                "package com.atf.ui; class Probe { /* @org.testng.annotations.Test */ String example = \"org.junit.Assert.fail()\"; }").isEmpty());
    }

    @Test public void qualifiedJupiterTypesStillRespectProductionOwnership() throws Exception {
        String source = "package com.atf.ui; class Probe { @org.junit.jupiter.api.Test void sample() {} }";
        assertFinding(BoundaryRules.inspect("atf-ui", MAIN, source), "RUNNER-OWNER", MAIN);
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN.replace("/main/", "/test/"), source).isEmpty());
        Assertions.assertTrue(BoundaryRules.inspect("atf-junit", "atf-junit/src/main/java/com/atf/junit/Probe.java",
                source.replace("com.atf.ui", "com.atf.junit")).isEmpty());
        String adapter = "atf-junit/src/main/java/com/atf/junit/Probe.java";
        assertFinding(BoundaryRules.inspect("atf-junit", adapter,
                "package com.atf.junit; class Probe { org.junit.platform.launcher.Launcher launcher; }"), "RUNNER-OWNER", adapter);
    }

    @Test public void malformedJavaFailsWithItsOwnSourceDiagnosticBeforeOtherPolicies() throws Exception {
        var findings = BoundaryRules.inspect("atf-ui", MAIN, "package com.atf.ui; class Probe { void broken( }");
        assertFinding(findings, "JAVA-SYNTAX", MAIN);
        Assertions.assertTrue(findings.stream().allMatch(row -> row.rule().equals("JAVA-SYNTAX") && row.observed().contains("line ")));
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN, "package com.atf.ui; class Probe { void repaired() {} }").isEmpty());
    }

    @Test public void methodBudgetUsesAstSpansAndAcceptsTheExactBoundary() throws Exception {
        String header = "package com.atf.ui; class Probe { int value;\n";
        String work = "void work() {\n" + "value++;\n".repeat(98) + "}\n";
        String boundary = header + work + "// owned explanation\n".repeat(218) + "}";
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN, boundary).isEmpty());
        var findings = BoundaryRules.inspect("atf-ui", MAIN, boundary.replace("}\n", "value++;\n}\n"));
        assertFinding(findings, "CODE-METHOD-SIZE", MAIN);
        assertFinding(findings, "CODE-CLASS-SIZE", MAIN);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.observed().contains("101 lines")));
    }

    @Test public void reactorJavaPackagesUseThePublishedJ0Budget() throws Exception {
        Path project = RunConfiguration.findRoot();
        var inventory = new TreeMap<String, List<String>>();
        for (String module : ConsumerGovernancePolicy.MODULES) {
            for (String sourceSet : List.of("main", "test")) {
                Path sources = project.resolve(module).resolve("src/" + sourceSet + "/java");
                String prefix = module + ":" + sourceSet + ":";
                packageInventory(sources).forEach((owner, files) -> inventory.put(prefix + owner, files));
            }
        }
        Assertions.assertFalse(inventory.isEmpty(), "Authored reactor Java sources must be present");
        var findings = PackageCohesionRules.check(inventory, 8, Map.of());
        Assertions.assertTrue(findings.isEmpty(), () -> "Split the oversized Java package by responsibility: " + findings);
    }

    @Test public void ninthGovernanceFileIsRejectedUntilItMovesToAnOwnedPackage(@TempDir Path sources) throws Exception {
        Path owner = Files.createDirectories(sources.resolve("com/atf/governance"));
        for (int index = 1; index <= 8; index++) {
            Files.writeString(owner.resolve("Rule" + index + ".java"), "package com.atf.governance;");
        }
        Assertions.assertTrue(PackageCohesionRules.check(packageInventory(sources), 8, Map.of()).isEmpty());

        Path ninth = Files.writeString(owner.resolve("Rule9.java"), "package com.atf.governance;");
        var findings = PackageCohesionRules.check(packageInventory(sources), 8, Map.of());
        Assertions.assertEquals(1, findings.size());
        Assertions.assertEquals("com.atf.governance", findings.getFirst().scope());
        Assertions.assertTrue(findings.getFirst().files().contains("Rule9.java"));

        Path maven = Files.createDirectory(owner.resolve("maven"));
        Files.delete(ninth);
        Files.writeString(maven.resolve("Rule9.java"), "package com.atf.governance.maven;");
        Assertions.assertTrue(PackageCohesionRules.check(packageInventory(sources), 8, Map.of()).isEmpty());
    }

    private static Map<String, List<String>> packageInventory(Path sourceRoot) throws Exception {
        var inventory = new TreeMap<String, List<String>>();
        for (Path file : SourceInventory.files(sourceRoot)) {
            String name = file.getFileName().toString();
            if (!name.endsWith(".java") || name.equals("package-info.java") || name.equals("module-info.java")) continue;
            String owner = sourceRoot.relativize(file.getParent()).toString().replace(java.io.File.separatorChar, '.');
            inventory.computeIfAbsent(owner, ignored -> new ArrayList<>()).add(name);
        }
        return inventory;
    }

    private static void assertFinding(List<BoundaryRules.Finding> findings, String rule, String path) {
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.path().equals(path)
                && !row.observed().isBlank() && !row.hint().isBlank()), findings.toString());
    }
}
