package com.atf.governance;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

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
        String template = "package com.atf.ui; class Probe { int value;\nvoid work() {\n%s}\n}";
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN, template.formatted("value++;\n".repeat(98))).isEmpty());
        var findings = BoundaryRules.inspect("atf-ui", MAIN, template.formatted("value++;\n".repeat(99)));
        assertFinding(findings, "CODE-METHOD-SIZE", MAIN);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.observed().contains("101 lines")));
    }

    @Test public void classBudgetIncludesNestedDeclarationsAndAcceptsRepairedSmallTypes() throws Exception {
        String source = "package com.atf.ui; class Probe {\n" + "// owned explanation\n".repeat(319) + "}";
        assertFinding(BoundaryRules.inspect("atf-ui", MAIN, source), "CODE-CLASS-SIZE", MAIN);
        Assertions.assertTrue(BoundaryRules.inspect("atf-ui", MAIN, source.replace("// owned explanation\n".repeat(319), "int value;\n")).isEmpty());
    }

    private static void assertFinding(List<BoundaryRules.Finding> findings, String rule, String path) {
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.path().equals(path)
                && !row.observed().isBlank() && !row.hint().isBlank()), findings.toString());
    }
}
