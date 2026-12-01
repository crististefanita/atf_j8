package com.atf.governance.documentation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class FeedbackRulesTest {
    private static final String PATH = "docs/feedback/README.md";
    private static final String ACTIVE = "| F-001 | Missing proof | OPEN | [Owner](owner.md): retain the original result |\n";

    @Test public void findingIdentitiesStatesAndActiveOwnersHaveRepairableRefusals() {
        Assertions.assertTrue(FeedbackRules.inspect(PATH, ACTIVE).isEmpty());
        assertRule(ACTIVE + ACTIVE, "FEEDBACK-ID");
        assertRule(ACTIVE.replace("[Owner](owner.md)", "someone"), "FEEDBACK-OWNER");
        assertRule(ACTIVE.replace("OPEN", "MAYBE"), "FEEDBACK-STATE");
        Assertions.assertTrue(FeedbackRules.inspect(PATH, ACTIVE.replace("OPEN", "CLOSED").replace("[Owner](owner.md)", "accepted history")).isEmpty());
    }

    @Test public void examplesCannotImpersonateTheRegisterOrItsEmptyState() {
        assertRule("```markdown\n" + ACTIVE + "```", "FEEDBACK-INDEX");
        assertRule("<!-- No active findings. -->", "FEEDBACK-INDEX");
        Assertions.assertTrue(FeedbackRules.inspect(PATH, "No active findings.").isEmpty());
        Assertions.assertTrue(FeedbackRules.inspect(PATH, "Nu există constatări active.").isEmpty());
    }

    @Test public void comparativeScoresNeedBoundedIntegersAndThreePinnedReferences() {
        String pins = "<a id=\"comparison-baselines\"></a>\n[A](https://github.com/example/one/tree/" + "a".repeat(40) + ")\n"
                + "[B](https://github.com/example/two/tree/" + "b".repeat(40) + ")\n"
                + "[C](https://github.com/example/three/tree/" + "c".repeat(40) + ")\n";
        String table = "<a id=\"comparison-scorecard\"></a>\n\n| Axis | Current | A | B | C |\n|---|---|---|---|---|\n| Evidence | 1 | 100 | 95 | 97 |\n";
        Assertions.assertTrue(FeedbackRules.inspect(PATH, ACTIVE + pins + table).isEmpty());
        for (String invalid : new String[]{"0", "101", "unknown"})
            assertRule(ACTIVE + pins + table.replace("| 1 |", "| " + invalid + " |"), "FEEDBACK-SCORE");
        assertRule(ACTIVE + table, "FEEDBACK-BASELINE");
        assertRule(ACTIVE + table + pins, "FEEDBACK-BASELINE");
        assertRule(ACTIVE + pins.replace("example/two", "example/one").replace("example/three", "example/one") + table, "FEEDBACK-BASELINE");
        assertRule(ACTIVE + "<!-- " + pins + " -->\n" + table, "FEEDBACK-BASELINE");
    }

    private static void assertRule(String text, String rule) {
        var findings = FeedbackRules.inspect(PATH, text);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.path().equals(PATH)
                && !row.hint().isBlank()), findings.toString());
    }
}
