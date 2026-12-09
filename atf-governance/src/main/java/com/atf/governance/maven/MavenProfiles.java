package com.atf.governance.maven;

import atf.governance.maven.MavenPolicyRules;
import com.atf.governance.ConsumerGovernancePolicy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import static atf.governance.maven.MavenPolicyRules.ANY;

/** Dependency authority, required declarations and JVM limits are project data. */
public final class MavenProfiles {
    private static final Set<String> PRODUCTION = Set.of("compile", "runtime");
    public static final MavenPolicyRules.RunnerMemory MEMORY = new MavenPolicyRules.RunnerMemory(
            "/project/build/pluginManagement/plugins/plugin[artifactId='maven-surefire-plugin']/configuration",
            "atf.test.heap.max", ConsumerGovernancePolicy.HEAP_MINIMUM_MIB, ConsumerGovernancePolicy.HEAP_MAXIMUM_MIB, ConsumerGovernancePolicy.FORKS);
    public static final Map<String,String> HINTS = Map.ofEntries(
            Map.entry("RETIRED", "Keep application tests and helpers with atf-shop; do not reintroduce a forwarding test module."),
            Map.entry("GRAPH", "Keep production dependencies within the documented owner graph; application helpers use atf-ui and the Shop contract library."),
            Map.entry("GOVERNANCE", "Keep governance as a downstream verification owner in every scope; move governance tests and helpers there instead of importing it from another module."),
            Map.entry("RUNNER", "Use JUnit Jupiter only; remove the retired runner or Vintage engine from every scope."),
            Map.entry("JUPITER", "Only atf-junit exports the Jupiter API. Keep engines, launchers and all other JUnit dependencies in test scope."),
            Map.entry("SDK", "Declare browser SDKs only at their provider; application tests select provider modules in test scope."),
            Map.entry("REPORTING", "Consume the renderer through atf-reporting; direct verification dependencies belong in test scope."),
            Map.entry("KIT", "Keep shared governance tooling in atf-governance; application runtime modules must not acquire verification engines."));

    private MavenProfiles() { }

    public static List<MavenPolicyRules.Rule> dependencies() {
        var rules = new ArrayList<MavenPolicyRules.Rule>();
        rules.add(rule("RETIRED", "com.atf", "atf-tests", Set.of(), List.of()));
        var edges = new ArrayList<MavenPolicyRules.Allowance>();
        ConsumerGovernancePolicy.PRODUCTION_EDGES.forEach((module, targets) -> targets.forEach(target -> edges.add(allow(module, "com.atf", target))));
        rules.add(rule("GRAPH", "com.atf", ANY, PRODUCTION, edges));
        rules.add(rule("GOVERNANCE", "com.atf", "atf-governance", Set.of(), List.of(allow("atf-governance", "com.atf", "atf-governance"))));
        for (String group : List.of("org.testng", "junit", "org.junit.vintage")) rules.add(rule("RUNNER", group, ANY, Set.of(), List.of()));
        for (String group : List.of("org.junit.jupiter", "org.junit.platform")) rules.add(rule("JUPITER", group, ANY, PRODUCTION,
                List.of(allow("atf-junit", "org.junit.jupiter", "junit-jupiter-api"))));
        rules.add(rule("SDK", "com.microsoft.playwright", ANY, Set.of(), List.of(allow("atf-playwright", ANY, ANY))));
        rules.add(rule("SDK", "org.seleniumhq.selenium", ANY, Set.of(), List.of(allow("atf-selenium", ANY, ANY))));
        rules.add(rule("REPORTING", "atf.api", "atf-reporting", PRODUCTION, List.of(allow("atf-reporting", ANY, ANY))));
        rules.add(rule("KIT", "atf.api", "atf-governance-kit", Set.of(), List.of(allow("atf-governance", ANY, ANY))));
        return List.copyOf(rules);
    }

    public static List<MavenPolicyRules.Requirement> reactor() {
        return List.of(new MavenPolicyRules.Requirement("APP-OWNER-REACTOR", List.of(
                text("count(/project/modules/module[text()='atf-shop'])", "1"), text("count(/project/modules/module[text()='atf-tests'])", "0"))));
    }

    public static List<MavenPolicyRules.Requirement> application() {
        var required = new ArrayList<MavenPolicyRules.Requirement>();
        for (String artifact : List.of("atf-junit", "atf-playwright", "atf-selenium", "junit-jupiter")) {
            String group = artifact.equals("junit-jupiter") ? "org.junit.jupiter" : "com.atf";
            String path = "/project/dependencies/dependency[groupId='" + group + "' and artifactId='" + artifact + "']";
            required.add(new MavenPolicyRules.Requirement("APP-OWNER-SCOPE:" + artifact,
                    List.of(text("count(" + path + ")", "1"), text(path + "/scope", "test"))));
        }
        String selection = "/project/profiles/profile[id='ui']/build/plugins/plugin[artifactId='maven-surefire-plugin']/configuration";
        required.add(new MavenPolicyRules.Requirement("APP-OWNER-SELECTION", List.of(
                new MavenPolicyRules.Expectation(selection + "/includes/include", List.of("**/*Test.java", "**/*UiIT.java"), true),
                text(selection + "/failIfNoTests", "true"), text("count(//skipTests[text()='true'] | //maven.test.skip[text()='true'])", "0"))));
        return List.copyOf(required);
    }

    private static MavenPolicyRules.Expectation text(String xpath, String value) {
        return new MavenPolicyRules.Expectation(xpath, List.of(value), false);
    }

    private static MavenPolicyRules.Rule rule(String id, String group, String artifact, Set<String> scopes, List<MavenPolicyRules.Allowance> allowances) {
        return new MavenPolicyRules.Rule(id, Set.of(), group, artifact, scopes, allowances);
    }

    private static MavenPolicyRules.Allowance allow(String module, String group, String artifact) {
        return new MavenPolicyRules.Allowance(module, group, artifact, Set.of());
    }
}
