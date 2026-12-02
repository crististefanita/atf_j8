package com.atf.governance.documentation;

import atf.governance.documentation.profiled.FeedbackTableRules;
import com.atf.governance.BoundaryRules;
import com.atf.governance.GovernanceProfiles;
import java.util.List;

/** The active-table schema is local policy; parsing and rule execution are shared. */
public final class FeedbackRules {
    private FeedbackRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String markdown) {
        return FeedbackTableRules.inspect(markdown, GovernanceProfiles.FEEDBACK).stream()
                .map(check -> new BoundaryRules.Finding(check.code(), path, "line " + check.line() + ": " + check.observed(), check.hint())).toList();
    }
}
