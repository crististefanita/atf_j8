package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DocumentationRulesTest {
    @Test public void typedExamplesAndSemanticMarkupRemainPortableAcrossRenderers() throws Exception {
        Path root = fixture();
        assertFinding(root, "```\nexample\n```", "DOC-FENCE-LANGUAGE");
        assertFinding(root, "~~~java example\nexample\n~~~", "DOC-FENCE-LANGUAGE");
        assertFinding(root, "![Owned diagram](missing.svg)", "DOC-LINK");
        Files.writeString(root.resolve("owned.svg"), "<svg/>");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "![Owned diagram](owned.svg)").isEmpty());
        sharedReferencesAndFragmentsRejectMissingOwnersThenAcceptTheirRepair(root);
        for (String markup : List.of("<font size='2'>Contract</font>", "<span style='width:10px'>Contract</span>",
                "<details style='color:red'><summary>Detail</summary></details>", "<style>body{width:200px}</style>"))
            assertFinding(root, markup, "DOC-STYLE");
        String repaired = "# Contract\n\n- One owner and one proof boundary.\n\n"
                + "```html\n<span style='width:10px'>Literal example</span>\n```\n\n"
                + "Use `<font>` only as a literal example, not page presentation.\n";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repaired).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "<!-- <div style='width:10px'> -->").isEmpty());
    }

    @Test public void commentedMarkupCannotOwnAnExecutableRecipe() throws Exception {
        Path root = fixture();
        String recipe = "```powershell\nmvn verify\n```";
        String hidden = "<!--\n<details><summary>Commands</summary>\n-->\n" + recipe;
        assertFinding(root, hidden, "DOC-COMMAND");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "<!-- example only -->\n" + disclosure(recipe)).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "```html\n<!-- <details> -->\n```\n").isEmpty());
        assertFinding(root, "<!-- unfinished", "DOC-COMMENT");
    }

    @Test public void MavenWrappersAndShellPromptsObeyTheSameCollapsedRecipeContract() throws Exception {
        Path root = fixture();
        for (String command : List.of("mvn verify", "mvnw verify", "./mvnw verify", ".\\mvnw.cmd verify",
                "PS C:\\project> & mvn.cmd verify", "$ mvn verify")) {
            String recipe = "```powershell\n" + command + "\n```";
            assertFinding(root, recipe, "DOC-COMMAND");
            Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", disclosure(recipe)).isEmpty(), command);
        }
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "Use `mvn verify` from the project root.").isEmpty());
    }

    @Test public void disclosuresRequireVisibleLabelsAndBalancedClosedStructure() throws Exception {
        Path root = fixture();
        assertFinding(root, "<details>\nText\n</details>", "DOC-SUMMARY");
        assertFinding(root, "<details><summary> </summary></details>", "DOC-SUMMARY");
        assertFinding(root, "<details open><summary>Commands</summary></details>", "DOC-DISCLOSURE");
        assertFinding(root, "</details>", "DOC-DISCLOSURE");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", disclosure("Concise supporting detail.")).isEmpty());
    }

    @Test public void tableShapeRejectsRaggedRowsButPreservesLiteralPipeData() throws Exception {
        Path root = fixture();
        String header = "| Input | Meaning |\n|---|---|\n";
        assertFinding(root, header + "| Only one cell |", "DOC-TABLE-SHAPE");
        assertFinding(root, "| Input | |\n|---|---|\n| A | B |", "DOC-TABLE-SHAPE");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", header + "| `a|b` | Choice |\n| a\\|b | Literal |\n").isEmpty());
    }

    @Test public void everyModuleDiagramNeedsItsOwnVisibleLegendAndSourceReferences() throws Exception {
        Path root = fixture(); Files.createDirectories(root.resolve("module"));
        Files.writeString(root.resolve("module/owner.java"), "source reference");
        String graph = "```mermaid\nflowchart LR\nA --> B --> C\n```\n\n";
        var hidden = DocumentationRules.inspect(root, "module/README.md", graph + "<!-- Legend: decorative -->");
        Assertions.assertTrue(hidden.stream().anyMatch(row -> row.rule().equals("DOC-LEGEND")), hidden.toString());
        String valid = graph + legend()
                + "<details>\n<summary>References</summary>\n\n[Owner](owner.java)\n\n</details>";
        Assertions.assertTrue(DocumentationRules.inspect(root, "module/README.md", valid).isEmpty());
    }

    @Test public void diagramRelationshipsComeFromEdgesRatherThanLabelsOrComments() throws Exception {
        Path root = fixture(); Files.writeString(root.resolve("owner.java"), "owned source");
        String context = "\n```\n\n" + legend()
                + "<details>\n<summary>References</summary>\n\n[Owner](owner.java)\n\n</details>";
        String valid = "```mermaid\nflowchart LR\nA[\"Input\"] --> B[\"Decision\"] --> C[\"Outcome\"]";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", valid + context).isEmpty());
        for (String fake : List.of("A[\"B --> C --> D\"]", "A --> B\n%% B --> C\nC[\"Decorative\"]",
                "A --> B\nB --> A\nC[\"Decorative\"]")) {
            var findings = DocumentationRules.inspect(root, "README.md", "```mermaid\nflowchart LR\n" + fake + context);
            Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("DOC-DIAGRAM-RELATIONS") && !row.hint().isBlank()), findings.toString());
        }
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", valid.replace("flowchart LR", "graph TD") + context)
                .stream().anyMatch(row -> row.rule().equals("DOC-DIRECTION")));
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", valid.replace("flowchart LR", "flowchart LR\ndirection TD") + context)
                .stream().anyMatch(row -> row.rule().equals("DOC-DIRECTION")));
    }

    private static void sharedReferencesAndFragmentsRejectMissingOwnersThenAcceptTheirRepair(Path root) throws Exception {
        assertFinding(root, "[Owner][missing]", "DOC-LINK");
        String reference = "![Owned diagram][diagram]\n\n[diagram]: owned.svg\n";
        assertFinding(root, reference.replace("owned.svg", "missing.svg"), "DOC-LINK");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", reference).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "`[Example](missing.md)`").isEmpty(),
                "Inline examples cannot become physical link obligations");
        Files.writeString(root.resolve("owned.html"), "<section id='owned'>Owned</section>");
        assertFinding(root, "[Evidence](owned.html#missing)", "DOC-ANCHOR");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "[Evidence](owned.html#owned)").isEmpty());
    }

    private static Path fixture() throws Exception { return Files.createTempDirectory(Path.of("target"), "document-probe-").toAbsolutePath(); }

    private static String legend() {
        return "<details>\n<summary>Legend</summary>\n\n- Arrows show delegation.\n- An explicit comparison owns acceptance.\n\n</details>\n\n";
    }

    private static String disclosure(String body) { return "<details>\n<summary>Execution recipe</summary>\n\n" + body + "\n\n</details>"; }

    private static void assertFinding(Path root, String text, String rule) {
        var findings = DocumentationRules.inspect(root, "README.md", text);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.path().equals("README.md")
                && row.observed().contains("line ") && !row.hint().isBlank()), findings.toString());
    }
}
