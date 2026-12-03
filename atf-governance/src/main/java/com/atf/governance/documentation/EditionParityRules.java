package com.atf.governance.documentation;

import atf.governance.documentation.profiled.DocumentationParityRules;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.BoundaryRules;
import com.atf.governance.GovernanceProfiles;
import java.util.List;

/** Native compatibility entry point; edition projection and comparison belong to the shared library. */
public final class EditionParityRules {
    private EditionParityRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String english, String romanian) {
        return DocumentationParityRules.inspect(MarkdownSource.parse(english), MarkdownSource.parse(romanian), GovernanceProfiles.EDITIONS)
                .stream().map(check -> new BoundaryRules.Finding(check.code(), path, check.observed(), check.hint())).toList();
    }
}
