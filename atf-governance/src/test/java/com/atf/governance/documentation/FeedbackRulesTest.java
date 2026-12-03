package com.atf.governance.documentation;

import static atf.governance.documentation.profiled.FeedbackTableRules.inspect;
import static com.atf.governance.GovernanceProfiles.FEEDBACK;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class FeedbackRulesTest {
    private static final String PATH = "docs/feedback/README.md";
    private static final String ACTIVE = "| F-001 | P2 | [Owner](owner.md) | Repair the local contract and verify its original observable result |\n";

    @Test public void activeItemsRequireUniqueIdsLocalOwnersAndCategoricalPriority() {
        Assertions.assertTrue(inspect(ACTIVE, FEEDBACK).isEmpty());
        assertRule(ACTIVE + ACTIVE, "FEEDBACK-ID");
        assertRule(ACTIVE.replace("[Owner](owner.md)", "someone"), "FEEDBACK-OWNER");
        assertRule(ACTIVE.replace("owner.md", "C:/workspace/owner.md"), "FEEDBACK-OWNER");
        assertRule(ACTIVE.replace("owner.md", "HTTPS://example.invalid/owner.md"), "FEEDBACK-LOCAL");
        assertRule(ACTIVE.replace("P2", "97"), "FEEDBACK-PRIORITY");
        assertRule(ACTIVE + ACTIVE.replace("F-001", "F-002").replace("P2", "P1"), "FEEDBACK-PRIORITY");
    }

    @Test public void completedWorkAndDisguisedRegistersAreRejected() {
        assertRule(ACTIVE.replace("Repair the local contract and verify its original observable result", "CLOSED"), "FEEDBACK-ACTIVE");
        assertRule(ACTIVE.replace("Repair the local contract", "Implemented the local contract"), "FEEDBACK-ACCEPTANCE");
        assertRule("~~~markdown\n" + ACTIVE + "~~~", "FEEDBACK-CONTENT");
        assertRule("<!-- No active findings. -->", "FEEDBACK-INDEX");
        assertRule(ACTIVE + "\nNo active findings.", "FEEDBACK-INDEX");
        Assertions.assertTrue(inspect("No active findings.", FEEDBACK).isEmpty());
        Assertions.assertTrue(inspect("Nu există constatări active.", FEEDBACK).isEmpty());
    }

    @Test public void ratingsComparativeReferencesAndClosedHistoryCannotReturn() {
        assertRule(ACTIVE + "\n## Comparative review\n\n| Axis | Current | Reference |\n|---|---|---|\n| Quality | 97 | 98 |", "FEEDBACK-CONTENT");
        assertRule(ACTIVE + "\n[Research](https://github.com/example/reference/tree/" + "a".repeat(40) + ")", "FEEDBACK-LOCAL");
        assertRule(ACTIVE + "\n## Completed work\n\nEverything was verified.", "FEEDBACK-CONTENT");
        assertRule(ACTIVE + "\nQuality: 98/100", "FEEDBACK-CONTENT");
        for (String reference : new String[]{"ATF-J" + 1, "ATF_AI", "Whist", "main_mcp"})
            assertRule(ACTIVE + "\n" + reference, "FEEDBACK-LOCAL");
        assertRule(ACTIVE + "\n<!-- Archived assessment -->", "FEEDBACK-CONTENT");
        Assertions.assertTrue(inspect(ACTIVE.replace("original observable result", "original result at 1100 px without clipping"), FEEDBACK).isEmpty());
        Assertions.assertTrue(inspect(ACTIVE.replace("original observable result", "operating system output without clipping"), FEEDBACK).isEmpty());
    }

    private static void assertRule(String text, String rule) {
        var findings = inspect(text, FEEDBACK);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.code().equals(rule) && row.line() > 0
                && !row.hint().isBlank()), PATH + " " + findings);
    }
}
