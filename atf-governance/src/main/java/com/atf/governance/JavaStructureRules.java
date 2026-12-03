package com.atf.governance;

import atf.governance.jvm.JavaDeclarationSpacing;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceRules;
import java.util.ArrayList;
import java.util.List;

/** Local limits and stable native diagnostics configure shared declaration analysis. */
final class JavaStructureRules {
    private JavaStructureRules() { }

    static List<BoundaryRules.Finding> inspect(JavaSourceFacts source, String path, String code) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        for (var span : JavaSourceRules.spanBudgets(source, code, ConsumerGovernancePolicy.METHOD_LINES, ConsumerGovernancePolicy.CLASS_LINES))
            findings.add(new BoundaryRules.Finding(span.kind().equals("METHOD") ? "CODE-METHOD-SIZE" : "CODE-CLASS-SIZE", path,
                    span.name() + " at line " + span.line() + " spans " + span.lines() + " lines; maximum " + span.limit(),
                    "Split by responsibility with named helpers or collaborators; keep the oracle and failure ownership intact. Comments and blank lines inside the declaration count."));
        for (var gap : JavaDeclarationSpacing.inspect(source, code, JavaDeclarationSpacing.GapPolicy.ANY_REAL_BLANK))
            findings.add(new BoundaryRules.Finding("CODE-METHOD-SEPARATION", path, gap.method() + " at line " + gap.line(),
                    "Insert a blank physical line between adjacent methods or constructors. Keep annotations and leading documentation with their declaration; comment-only and comment-internal blank lines do not count. Owner: atf-governance/src/main/java/com/atf/governance/JavaStructureRules.java. Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
        return List.copyOf(findings);
    }
}
