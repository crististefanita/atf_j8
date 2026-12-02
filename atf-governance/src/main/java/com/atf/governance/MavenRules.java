package com.atf.governance;

import atf.governance.maven.MavenPolicyRules;
import atf.governance.maven.MavenProject;
import java.util.ArrayList;
import java.util.List;

/** Stable project findings adapt shared Maven mechanisms and the declared local graph. */
public final class MavenRules {
    private MavenRules() { }

    public static List<BoundaryRules.Finding> runnerMemory(String xml) throws Exception {
        if (MavenPolicyRules.runnerMemory(MavenProject.parse(xml), MavenProfiles.MEMORY)) return List.of();
        return List.of(new BoundaryRules.Finding("JUNIT-MEMORY", "pom.xml", "Unbounded or competing test forks",
                "Declare one effective -Xmx of 128m..512m and forkCount 1; retain the bounded shared JVM policy instead of relying on the machine default."));
    }

    public static List<BoundaryRules.Finding> inspect(String module, String xml) throws Exception {
        return MavenPolicyRules.dependencies(MavenProject.parse(xml), module, MavenProfiles.dependencies()).stream().map(finding -> {
            var dependency = finding.dependency();
            return new BoundaryRules.Finding("MAVEN-OWNER", module + "/pom.xml",
                    dependency.groupId() + ':' + dependency.artifactId() + ':' + (dependency.scope().isEmpty() ? "compile" : dependency.scope()),
                    MavenProfiles.HINTS.get(finding.rule()));
        }).toList();
    }

    public static List<BoundaryRules.Finding> applicationOwner(String parentXml, String ownerXml) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        for (String code : MavenPolicyRules.requirements(MavenProject.parse(parentXml), MavenProfiles.reactor()))
            findings.add(new BoundaryRules.Finding(code, "pom.xml", "Ambiguous application owner",
                    "Declare atf-shop once and remove the retired forwarding module. Owner: pom.xml. Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
        for (String id : MavenPolicyRules.requirements(MavenProject.parse(ownerXml), MavenProfiles.application())) {
            String code = id.split(":", 2)[0];
            findings.add(new BoundaryRules.Finding(code, "atf-shop/pom.xml", id,
                    "Keep reusable application helpers neutral, lifecycle and both providers test-scoped, and the complete existing opt-in selection unsuppressed. Owner: atf-shop/pom.xml. Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
        }
        return List.copyOf(findings);
    }

    static org.w3c.dom.Document model(String xml) throws Exception { return MavenProject.parseDocument(xml); }
}
