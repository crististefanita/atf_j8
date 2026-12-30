package com.atf.governance.documentation;

import com.atf.governance.DocumentationRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class DocumentationRulesTest {
    @Test public void typedExamplesAndSemanticMarkupRemainPortableAcrossRenderers() throws Exception {
        Path root = fixture();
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
        String dense = "Name the adapter before starting a browser operation.\n".repeat(5);
        var reading = DocumentationRules.inspect(root, "README.md", dense).stream()
                .filter(finding -> finding.rule().equals("DOC-READING")).toList();
        Assertions.assertEquals(1, reading.size(), "Repair hint: a physical line break does not split a paragraph.");
        Assertions.assertTrue(reading.getFirst().hint().contains("table for comparisons"));
        Assertions.assertTrue(reading.getFirst().hint().contains("diagram with a legend"));
        String repairedTable = "| Boundary | Owner |\n|---|---|\n| Browser lifetime | Adapter |";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", repairedTable).isEmpty());
        String link = "See [the ownership guide](https://example.invalid/" + "owner/".repeat(50) + ") for details.";
        Assertions.assertFalse(DocumentationRules.inspect(root, "README.md", link).stream()
                .anyMatch(finding -> finding.rule().equals("DOC-READING")),
                "Repair hint: measure the visible label, not the URL.");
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

    @Test public void diagramRelationshipsComeFromEdgesRatherThanLabelsOrComments() throws Exception {
        Path root = fixture(); Files.writeString(root.resolve("owner.java"), "owned source");
        String context = "\n```\n\n" + legend()
                + "<details>\n<summary>References</summary>\n\n[Owner](owner.java)\n\n</details>";
        String valid = "```mermaid\n" + DocumentationRules.COMPACT_FLOW + "\nflowchart LR\nA[\"Input\"] -->|feeds| B[\"Decision\"] -->|records| C[\"Outcome\"]";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", valid + context).isEmpty());
        String longOpening = valid + "\nC -->|drives| D[\"Browser\"] -->|adds| E[\"Details\"] -->|records| F[\"Report\"]";
        var opening = DocumentationRules.inspect(root, "README.md", longOpening + context).stream()
                .filter(finding -> finding.rule().equals("DOC-DIAGRAM-OVERVIEW")).findFirst().orElseThrow();
        Assertions.assertTrue(opening.hint().contains("five left-to-right stages"));
        String rebalanced = longOpening.replace(" -->|records| F[\"Report\"]", "\nC -->|records| F[\"Report\"]");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", rebalanced + context).isEmpty());
        assertFinding(root, valid.replace("Decision", "Decision with an overloaded implementation label") + context, "DOC-DIAGRAM-LABEL");
        assertFinding(root, valid.replace("-->|feeds|", "-->") + context, "DOC-DIAGRAM-EDGE");
        String isolated = "```mermaid\nflowchart LR\nA --> B\n%% B --> C\nC[\"Decorative B --> C\"]";
        assertFinding(root, isolated + context, "DOC-DIAGRAM-RELATIONS");
    }

    @Test public void javaLinksRequireOrderedBoundsAndTheNamedShopDeclaration() throws Exception {
        Path root = fixture();
        String owner = "atf-shop/README.md";
        Path java = root.resolve("atf-shop/ShopOrder.java");
        Files.createDirectories(java.getParent());
        String source = """
                final class ShopOrder {
                    @Deprecated
                    public void order() { }
                    public void neighbor() { }
                }
                """;
        Files.writeString(java, source);
        String link = "[`ShopOrder.order`](ShopOrder.java#L3)";
        Assertions.assertTrue(DocumentationRules.inspect(root, owner, link).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, owner, link.replace("#L3", "")).isEmpty());
        assertJavaLinkFinding(root, "docs/Guide.md", "[Source](../atf-shop/ShopOrder.java#L9999)", "DOC-JAVA-RANGE");

        for (String invalid : List.of("L0", "L4-L3", "L3-L9999")) {
            assertJavaLinkFinding(root, owner, link.replace("L3)", invalid + ")"), "DOC-JAVA-RANGE");
        }
        assertJavaLinkFinding(root, owner, link.replace("L3)", "L2)"), "DOC-JAVA-DECLARATION");
        assertJavaLinkFinding(root, owner, link.replace("ShopOrder.order", "AnotherClass.order"), "DOC-JAVA-DECLARATION");

        Files.writeString(java, source.replace("    @Deprecated", "    // public void order() { }\n    @Deprecated"));
        assertJavaLinkFinding(root, owner, link, "DOC-JAVA-DECLARATION");
        Assertions.assertTrue(DocumentationRules.inspect(root, owner, link.replace("L3)", "L4)")).isEmpty());
        Assertions.assertTrue(DocumentationRules.inspect(root, owner,
                "[Source excerpt](ShopOrder.java#L3)").isEmpty(), "A descriptive label supplies an interval, not a method identity.");
        Assertions.assertTrue(DocumentationRules.inspect(root, owner,
                "Use ``[`ShopOrder.order`](ShopOrder.java#L9999)`` as a literal example.").isEmpty());
    }

    private static void assertJavaLinkFinding(Path root, String owner, String text, String rule) {
        var findings = DocumentationRules.inspect(root, owner, text);
        Assertions.assertEquals(List.of(rule), findings.stream().map(row -> row.rule()).toList(), findings.toString());
        Assertions.assertEquals(owner, findings.getFirst().path());
        Assertions.assertTrue(findings.getFirst().observed().contains("line 1") && !findings.getFirst().hint().isBlank());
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
