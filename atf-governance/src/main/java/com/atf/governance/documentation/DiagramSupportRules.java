package com.atf.governance.documentation;

import atf.governance.markdown.MarkdownSource;
import com.atf.governance.BoundaryRules;
import com.atf.governance.ConsumerGovernancePolicy;
import com.atf.governance.GovernanceProfiles;
import java.util.List;

/** Local support labels and budgets configure the shared canonical-model checks. */
public final class DiagramSupportRules {
    private DiagramSupportRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, int firstLine, String adjacent) {
        return atf.governance.documentation.profiled.DiagramSupportRules.support(MarkdownSource.parse(adjacent), GovernanceProfiles.SUPPORT).stream()
                .map(check -> new BoundaryRules.Finding(check.code(), path, "line " + (firstLine + check.line() - 1) + ": " + check.observed(),
                        check.hint() + " Owner: " + path + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".")).toList();
    }
}
