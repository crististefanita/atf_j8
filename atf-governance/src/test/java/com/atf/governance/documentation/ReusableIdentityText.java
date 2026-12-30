package com.atf.governance.documentation;

import java.security.NoSuchAlgorithmException;
import java.util.regex.Pattern;

/** Retains pinned third-party and historical source references when checking reusable text. */
public final class ReusableIdentityText {
    private static final Pattern PINNED_WORKFLOW_SOURCE = Pattern.compile(
            "(?m)^\\h*(?:-\\h+)?uses:\\h+[\\w.-]+/[\\w.-]+/\\.github/actions/[\\w.-]+@[a-f0-9]{40}\\h*$"
                    + "|^\\h*repository:\\h+[\\w.-]+/[\\w.-]+\\h*\\R\\h*ref:\\h+[a-f0-9]{40}\\h*$");
    private ReusableIdentityText() { }

    public static String withoutPinnedWorkflowSources(String workflow) {
        return PINNED_WORKFLOW_SOURCE.matcher(workflow).replaceAll("");
    }

    public static String withoutHistoricalControls(String register) throws NoSuchAlgorithmException {
        return GovernedIdentityText.withoutHistoricalControls(register);
    }
}
