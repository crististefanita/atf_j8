package com.atf.governance.documentation;

import com.atf.governance.DocumentationRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class DiagramSupportRulesTest {
    private static final String GRAPH = "```mermaid\nflowchart LR\nA[\"Intent\"] --> B[\"Owner\"] --> C[\"Proof\"]\n```\n\n";
    private static final String BULLETS = "- Arrows connect intent, owner and proof.\n- Structural checks do not certify business completeness.\n";
    private static final String REFERENCES = "\n<details>\n<summary>References</summary>\n\n[Owner](owner.java)\n\n</details>\n";
    @TempDir Path root;

    @Test public void actualClosedBulletLegendsPassInBothLanguagesAndAcceptWrappedLines() throws Exception {
        for (String label : List.of("Legend", "Legend\u0103")) {
            String wrapped = BULLETS.replace("intent, owner and proof.", "intent, owner\n  and proof.");
            Assertions.assertTrue(inspect(GRAPH + legend(label, wrapped) + REFERENCES).isEmpty());
        }
        assertRule(GRAPH + legend("Legend", BULLETS).replace("<details>", "<details open>") + REFERENCES,
                "DOC-LEGEND-COLLAPSE");
    }

    private List<com.atf.governance.BoundaryRules.Finding> inspect(String text) throws Exception {
        Files.writeString(root.resolve("owner.java"), "owned source");
        return DocumentationRules.inspect(root, "README.md", text);
    }

    private void assertRule(String text, String rule) throws Exception {
        var findings = inspect(text);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.path().equals("README.md")
                && row.observed().contains("line ") && row.hint().contains("Owner: README.md") && row.hint().contains("Recheck:")), findings.toString());
    }

    private static String legend(String label, String body) {
        return "<details>\n<summary>" + label + "</summary>\n\n" + body + "\n</details>\n";
    }
}
