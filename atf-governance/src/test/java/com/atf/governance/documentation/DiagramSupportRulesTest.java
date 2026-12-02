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
            Assertions.assertTrue(inspect(GRAPH + legend(label, BULLETS) + REFERENCES).isEmpty());
            Assertions.assertTrue(inspect(GRAPH + legend(label, "- Arrows show delegation\n  between owned participants.\n- The oracle stays independent.\n") + REFERENCES).isEmpty());
        }
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", BULLETS).replace("<details>", "<details data-open='false' title='open support'>") + REFERENCES).isEmpty());
    }

    @Test public void proseLabelsCommentsInlineExamplesAndFencesCannotSupplyALegend() throws Exception {
        for (String fake : List.of("Legend: text only.\n", "<!-- " + legend("Legend", BULLETS) + " -->\n",
                "`<details><summary>Legend</summary></details>`\n", "```html\n" + legend("Legend", BULLETS) + "```\n",
                legend("References mentioning Legend", BULLETS)))
            assertRule(GRAPH + fake + REFERENCES, "DOC-LEGEND");
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", BULLETS) + REFERENCES).isEmpty());
    }

    @Test public void paragraphDecorativeNestedAndNumberedBulletsDoNotRepairTheExplanation() throws Exception {
        for (String body : List.of("Arrows connect owners. This is a paragraph.\n", "- One point only.\n",
                BULLETS + "An unrelated paragraph remains.\n", "1. First point.\n2. Second point.\n",
                BULLETS + "  - Nested detail.\n", BULLETS + "\n  A hidden extra paragraph.\n",
                "- <p hidden>Hidden prose</p>\n- Another apparent point.\n", "```text\n" + BULLETS + "```\n"))
            assertRule(GRAPH + legend("Legend", body) + REFERENCES, "DOC-LEGEND-BULLETS");
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", BULLETS) + REFERENCES).isEmpty());
    }

    @Test public void legendsStayClosedBalancedAndDirectlyBelowTheirOwnDiagram() throws Exception {
        String valid = legend("Legend", BULLETS);
        for (String attributes : List.of(" open", " open='false'", " OPEN"))
            assertRule(GRAPH + valid.replace("<details>", "<details" + attributes + ">") + REFERENCES, "DOC-LEGEND-COLLAPSE");
        assertRule(GRAPH + valid.replace("</details>", ""), "DOC-LEGEND-COLLAPSE");
        assertRule(GRAPH + valid.replace("<summary>", "Text before label.\n<summary>") + REFERENCES, "DOC-LEGEND-COLLAPSE");
        assertRule(GRAPH + "Unrelated opening prose.\n" + valid + REFERENCES, "DOC-LEGEND-POSITION");
        assertRule(GRAPH + valid.replace(BULLETS, BULLETS + legend("Nested", BULLETS)) + REFERENCES, "DOC-LEGEND-COLLAPSE");
        assertRule(GRAPH + valid + valid + REFERENCES, "DOC-LEGEND");
    }

    @Test public void sourceReferencesRemainSeparateClosedAndAfterTheLegend() throws Exception {
        String valid = legend("Legend", BULLETS);
        for (String references : List.of("", REFERENCES.replace("<details>", "<details open>"),
                REFERENCES.replace("[Owner](owner.java)", "`[Owner](owner.java)`"),
                "```html\n" + REFERENCES + "```\n", "<!-- " + REFERENCES + " -->"))
            assertRule(GRAPH + valid + references, "DOC-REFERENCES");
        assertRule(GRAPH + REFERENCES + valid, "DOC-REFERENCES");
        Assertions.assertTrue(inspect(GRAPH + valid + REFERENCES).isEmpty());
    }

    @Test public void readingBudgetsRejectLongOrExcessiveItemsAndAcceptTheRealRepair() throws Exception {
        String boundary = "x".repeat(200);
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", "- " + boundary + "\n- One explicit proof limit.\n") + REFERENCES).isEmpty());
        assertRule(GRAPH + legend("Legend", "- " + boundary + "x\n- One explicit proof limit.\n") + REFERENCES, "DOC-LEGEND-READING");
        assertRule(GRAPH + legend("Legend", "- One distinct point.\n".repeat(6)) + REFERENCES, "DOC-LEGEND-BULLETS");
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", BULLETS) + REFERENCES).isEmpty());
    }

    @Test public void aLaterDiagramCannotLendItsLegendToTheFirstDiagram() throws Exception {
        var findings = inspect(GRAPH + GRAPH + legend("Legend", BULLETS) + REFERENCES);
        Assertions.assertEquals(1, findings.stream().filter(row -> row.rule().equals("DOC-LEGEND")).count());
        Assertions.assertTrue(inspect(GRAPH + legend("Legend", BULLETS) + REFERENCES + GRAPH + legend("Legend", BULLETS) + REFERENCES).isEmpty());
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
