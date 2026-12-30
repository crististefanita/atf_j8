package com.atf.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class SourceRetrievalTest {
    @TempDir Path root;

    @Test public void retrievalCitesExactFreshLinesAndExcludesSecretsAndGeneratedOutputs() throws Exception {
        String source = "atf-shop/src/main/java/com/atf/shop/Order.java";
        String component = "atf-shop/src/test/java/com/atf/shop/OrderTest.java";
        write(source, "package com.atf.shop;\nclass Order { /* independent total */ }\n");
        write(component, "class OrderTest {}\n");
        write("atf-shop/README.md", "Shop owns the order flow.\n");
        write("atf-shop/pom.xml", "<project/>\n");
        write("atf-shop/notes/README.md", "independent total draft");
        write("atf-shop/notes/src/main/java/Draft.java", "independent total draft");
        write("atf-shop/src/legacy/java/Legacy.java", "independent total retired");
        write("atf-shop/src/main/java/target/Generated.java", "independent total generated");
        write("atf-unowned/src/main/java/Lookalike.java", "independent total without a module POM");
        write("config/account.local.properties", "independent total secret");
        write("artifacts/runs/report.html", "independent total generated");
        Assertions.assertEquals(List.of("atf-shop/README.md", "atf-shop/pom.xml", source, component),
                SourceRetrieval.inventory(root), "RAG-SCOPE: Repair hint: keep discovery within the owner module's Java lanes.");
        var found = SourceRetrieval.retrieve(root, "independent total", 5);
        Assertions.assertEquals(1, found.size()); var citation = found.getFirst();
        Assertions.assertEquals(1, citation.firstLine()); Assertions.assertEquals(2, citation.lastLine());
        Assertions.assertEquals(sha(root.resolve(citation.path())), citation.sha256());
        write(citation.path(), "package com.atf.shop; class Order { /* revised total */ }");
        Assertions.assertNotEquals(citation.sha256(), SourceRetrieval.retrieve(root, "total", 5).getFirst().sha256());
        Assertions.assertThrows(IllegalArgumentException.class, () -> SourceRetrieval.retrieve(root, "", 5));
    }

    @Test public void declaredContextCannotSelectPrivateGeneratedOrEscapedFiles() throws Exception {
        write("config/public.json", "{\"context\":\"owned source\"}");
        for (String path : Set.of("config/account.local.properties", "CONFIG/ACCOUNT.LOCAL.PROPERTIES", ".git",
                "config/.env", "config/stage.env", "config/test.local", "artifacts/audit.json", "target/generated.java",
                "atf-shop/src/main/java/obj/Generated.java", "a/../outside.java")) {
            write(path, "scope sentinel");
            Assertions.assertThrows(IllegalArgumentException.class, () -> SourceRetrieval.inventory(root, Set.of(path)));
        }
        Assertions.assertEquals(1, SourceRetrieval.retrieve(root, "owned source", 5, Set.of("config/public.json")).size());
        Assertions.assertTrue(SourceRetrieval.inventory(root).isEmpty());
    }

    @Test public void searchMatchesWholeWordsAndIdentifierSegments() throws Exception {
        String source = "atf-shop/src/main/java/com/atf/shop/CartTotal.java";
        write("docs/Glossary.md", "Cartography totals on this guide.\n");
        write("atf-shop/pom.xml", "<project/>\n");
        write(source, "class CartTotal { /* UI amount */ }\n");

        var matches = SourceRetrieval.retrieve(root, "cart total UI", 5);
        Assertions.assertEquals(List.of(source),
                matches.stream().map(SourceRetrieval.Citation::path).toList(),
                "RAG-MATCH: Repair hint: match whole words or identifier segments, including UI.");
        Assertions.assertEquals(3, matches.getFirst().matches());
        Assertions.assertEquals(source, SourceRetrieval.retrieve(root, "UI", 5).getFirst().path());
    }

    @Test public void romanianTermsRetrieveTheOriginalUtf8Excerpt() throws Exception {
        String source = "docs/Checkout.md";
        String excerpt = "Țară\nDate pentru factură";
        write(source, excerpt + "\n");

        for (String query : List.of("țară", "TARA")) {
            var citations = SourceRetrieval.retrieve(root, query, 5);
            Assertions.assertEquals(1, citations.size(),
                    "RAG-MATCH: Repair hint: make query and source use the same Unicode word normalization.");
            var citation = citations.getFirst();
            Assertions.assertEquals(source, citation.path());
            Assertions.assertEquals(1, citation.firstLine());
            Assertions.assertEquals(2, citation.lastLine());
            Assertions.assertEquals(excerpt, citation.excerpt());
            Assertions.assertEquals(sha(root.resolve(source)), citation.sha256());
        }
    }

    @Test void literalAndTranslatedFormsContributeOneMatchPerConcept() throws Exception {
        String source = "docs/Terms.md";
        write(source, "Order, invoice and factură.\n");

        var result = SourceRetrieval.retrieve(root, "comandă factură facturii invoice", 3);
        Assertions.assertEquals(source, result.getFirst().path());
        Assertions.assertEquals(2, result.getFirst().matches());
    }

    @Test void lexicalContextCoversOtherSourcesBeforeRepeatingOne() throws Exception {
        String first = "docs/Guide.md";
        String second = "docs/Results.md";
        String third = "docs/Test.md";
        write(first, "Invoice evidence\n" + "Example\n".repeat(19) + "Invoice evidence\n");
        write(second, "Evidence in the report\n");
        write(third, "Evidence in the test\n");

        var result = SourceRetrieval.retrieve(root, "invoice evidence", 4);
        Assertions.assertEquals(List.of(first, second, third, first),
                result.stream().map(SourceRetrieval.Citation::path).toList());
        Assertions.assertEquals(List.of(1, 1, 1, 21), result.stream().map(SourceRetrieval.Citation::firstLine).toList());
        Assertions.assertEquals(List.of(result.getFirst()), SourceRetrieval.retrieve(root, "invoice evidence", 1));
        Assertions.assertEquals(List.of(first, second, third),
                SourceRetrieval.retrieve(root, "evidence", 3).stream().map(SourceRetrieval.Citation::path).toList());
    }

    @Test void matchingOwnerProseCitesItsAdmittedLinksInOrder() throws Exception {
        String owner = "atf-shop/README.md";
        String policy = "config/public.json";
        String implementation = "atf-shop/src/main/java/com/atf/shop/Receipt.java";
        String selector = "atf-shop/src/test/java/com/atf/shop/ReceiptTest.java";
        String query = "identitatea facturii";
        String prose = "Verificarea urmărește identitatea facturii.\n"
                + "See the [policy](../config/public.json),\n"
                + "[implementation](src/main/java/com/atf/shop/Receipt.java) and [test](src/test/java/com/atf/shop/ReceiptTest.java).\n"
                + "Compare [local credentials](../config/shop.local.properties), [private note](../notes/internal.md) and [external](//example).";
        write(owner, "# Shop\n\n" + prose + "\n");
        write("atf-shop/pom.xml", "<project/>\n");
        write(policy, "{\"proof\":\"accepted\"}\n");
        write(implementation, "class Receipt {}\n");
        write(selector, "class ReceiptTest {}\n");
        write("config/shop.local.properties", query + '\n');
        write("notes/internal.md", query + '\n');
        write("docs/Example.md", "Identitatea facturii\n");

        var result = SourceRetrieval.retrieve(root, query, 4, Set.of(policy));
        Assertions.assertEquals(List.of(owner, policy, implementation, selector),
                result.stream().map(SourceRetrieval.Citation::path).toList(), "Follow admitted links in reading order");
        Assertions.assertEquals(prose, result.getFirst().excerpt(), "Cite the original wrapped paragraph");
        Assertions.assertEquals(3, result.getFirst().firstLine(), "Preserve the start of the paragraph");
        Assertions.assertEquals(6, result.getFirst().lastLine(), "Preserve the end of the paragraph");
        Assertions.assertEquals(0, result.get(1).matches(), "A linked source need not share query terms");
        Assertions.assertEquals(sha(root.resolve(policy)), result.get(1).sha256(), "Keep the linked file's identity");
        Assertions.assertEquals(List.of(result.getFirst()), SourceRetrieval.retrieve(root, query, 1, Set.of(policy)),
                "Keep the citation budget for linked context");
        Assertions.assertFalse(SourceRetrieval.retrieve(root, query, 5).stream()
                .anyMatch(citation -> citation.path().equals(policy)), "A link cannot admit an undeclared file");
        Assertions.assertTrue(SourceRetrieval.retrieve(root, "unmatched", 5, Set.of(policy)).isEmpty(),
                "A query without matching words has no context");

        String moved = implementation.replace("Receipt.java", "Invoice.java");
        Files.move(root.resolve(implementation), root.resolve(moved));
        write(owner, "# Shop\n\n" + prose.replace("Receipt.java", "Invoice.java") + "\n");
        Assertions.assertEquals(List.of(owner, policy, moved, selector),
                SourceRetrieval.retrieve(root, query, 4, Set.of(policy)).stream()
                        .map(SourceRetrieval.Citation::path).toList(), "Follow a moved source by its updated link");

        write(owner, "# Shop\n\n<!--\n" + prose + "\n-->\n\n````markdown\n```\n" + prose + "\n````\n");
        Assertions.assertFalse(SourceRetrieval.retrieve(root, query, 5, Set.of(policy)).stream()
                .anyMatch(citation -> citation.path().equals(policy)), "Hidden examples cannot introduce related sources");
    }

    @Test void aFolderReadmeCanPointToOneOwnedGuide() throws Exception {
        String owner = "docs/architecture/README.md";
        String guide = "docs/architecture/Configuration.md";
        write(owner, "# Architecture\n\n- [Configuration contract](Configuration.md#getting-started)\n"
                + "- [Release process](Release.md)\n");
        write(guide, "## Getting started\nThe runtime settings are loaded once.\n");
        write("docs/architecture/Release.md", "Deliver the verified artifacts.\n");

        var result = SourceRetrieval.retrieve(root, "configuration contract", 3);
        Assertions.assertEquals(List.of(owner, guide), result.stream().map(SourceRetrieval.Citation::path).toList(),
                "Follow one relevant bullet without bringing its neighbor");
        Assertions.assertEquals("## Getting started" + '\n' + "The runtime settings are loaded once.",
                result.get(1).excerpt());
        Assertions.assertEquals("- [Configuration contract](Configuration.md#getting-started)", result.getFirst().excerpt(),
                "Retain the visible link and fragment in the citation");
    }

    @Test void readmeRouteCitesExactLineTargetsEvenWithABetterLexicalNeighbor() throws Exception {
        String readme = "atf-shop/README.md";
        String source = "atf-shop/src/main/java/Checks.java";
        String method = "    void requested() {\n        observe();\n    }";
        String neighbor = "    void nearby() {} // checkout invoice";
        String second = "    void verifyIdentity() {}";
        String java = "class Checks {\n" + method + "\n" + "\n".repeat(16) + neighbor + "\n" + second + "\n}\n";
        write("atf-shop/pom.xml", "<project/>\n");
        write(source, java);

        for (String label : List.of("requested", "`Checks.requested`")) {
            write(readme, "Checkout invoice [" + label + "](src/main/java/Checks.java#L2-L4) · "
                    + "[identity](src/main/java/Checks.java#L22) · [same method](src/main/java/Checks.java#L2-L4). "
                    + "`[Example](src/main/java/Checks.java#L21)`\n");
            var citations = SourceRetrieval.retrieve(root, "checkout invoice", 5);
            String digest = sha(root.resolve(source));
            Assertions.assertEquals(List.of(citations.getFirst(),
                    new SourceRetrieval.Citation(source, digest, 2, 4, method, 0),
                    new SourceRetrieval.Citation(source, digest, 22, 22, second, 0)), citations, label);
            Assertions.assertEquals(readme, citations.getFirst().path());
            Assertions.assertEquals(List.of(citations.getFirst()),
                    SourceRetrieval.retrieve(root, "checkout invoice", 1));
        }

        write(readme, "Checkout invoice [contract](src/main/java/Checks.java#L2-L22)\n");
        var wholeTarget = SourceRetrieval.retrieve(root, "checkout invoice", 2).get(1);
        Assertions.assertEquals(new SourceRetrieval.Citation(source, sha(root.resolve(source)), 2, 22,
                String.join("\n", java.lines().toList().subList(1, 22)), 2), wholeTarget);
    }

    @Test void unresolvedLineTargetsLeaveTheSourceInOrdinaryLexicalSearch() throws Exception {
        String source = "atf-shop/src/main/java/Checks.java";
        String readme = "atf-shop/README.md";
        write("atf-shop/pom.xml", "<project/>\n");
        write(source, "\n".repeat(20) + "class Checks {} // checkout invoice total\n");

        for (String fragment : List.of("L999", "L4-L2", "L2-L99", "L9999999999", "L0")) {
            write(readme, "Checkout invoice [contract](src/main/java/Checks.java#" + fragment + ")\n");
            var citations = SourceRetrieval.retrieve(root, "checkout invoice total", 2);
            Assertions.assertEquals(List.of(source, readme),
                    citations.stream().map(SourceRetrieval.Citation::path).toList(), fragment);
            Assertions.assertEquals(21, citations.getFirst().firstLine(), fragment);
        }
    }

    @Test void explicitMarkdownRoutesIgnoreLiteralAnchorsAndRefuseAmbiguousTargets() throws Exception {
        String readme = "docs/README.md";
        String guide = "docs/Guide.md";
        String marker = "<a id=\"accepted-proof\"></a>";
        String examples = "```markdown\n" + marker + "\n```\n"
                + "<!--\n" + marker + "\n    -->\n\n    " + marker + "\n  \t" + marker + "\n";
        String section = marker + "\n## Recorded result\nObserved values establish the result.";
        String neighboringSection = "## Other evidence\nCheckout invoice total keyword neighbor.";
        write(readme, "Checkout invoice [evidence](Guide.md#accepted-proof)\n");
        write(guide, examples + "\n" + section + "\n\n" + neighboringSection + "\n");

        var citations = SourceRetrieval.retrieve(root, "checkout invoice total", 2);
        Assertions.assertEquals(readme, citations.getFirst().path());
        var target = citations.get(1);
        Assertions.assertEquals(guide, target.path());
        Assertions.assertEquals(11, target.firstLine());
        Assertions.assertEquals(0, target.matches());
        Assertions.assertEquals(section + "\n", target.excerpt());
        Assertions.assertEquals(sha(root.resolve(guide)), target.sha256());

        write(guide, examples + "\n" + section.replace("Recorded result", "Accepted proof")
                + "\n\n" + neighboringSection + "\n");
        Assertions.assertEquals(readme, SourceRetrieval.retrieve(root, "checkout invoice total", 2).getFirst().path(),
                "The explicit anchor and its own heading identify the same section");

        write(guide, examples + "\n" + section + "\n\n" + neighboringSection + "\n\n"
                + "## Accepted proof\nAn unrelated heading with the same identifier.\n");
        Assertions.assertEquals(guide, SourceRetrieval.retrieve(root, "checkout invoice total", 2).getFirst().path(),
                "An explicit anchor and heading in different sections leave only lexical context");

        write(guide, examples + "\n" + section + "\n\n" + neighboringSection + "\n\n" + marker + "\n");
        Assertions.assertEquals(guide, SourceRetrieval.retrieve(root, "checkout invoice total", 2).getFirst().path());
    }

    @Test void indentedReadmeExamplesAreSearchableWithoutFollowingTheirLinks() throws Exception {
        String readme = "README.md";
        String guide = "docs/Guide.md";
        String literal = "Approval receipt evidence [native check](docs/Guide.md#verification)";
        write(guide, "## Verification\nThe bound identity is recorded here.\n");

        for (String indent : List.of("    ", "\t", " \t", "  \t")) {
            write(readme, "# Archive\n\n" + indent + literal + "\n");
            var citations = SourceRetrieval.retrieve(root, "approval receipt evidence", 2);
            Assertions.assertEquals(List.of(readme), citations.stream().map(SourceRetrieval.Citation::path).toList());
            Assertions.assertTrue(citations.getFirst().excerpt().contains(indent + literal),
                    "The example remains ordinary source context");
        }

        write(readme, "# Archive\n\n" + literal + "\n");
        var citations = SourceRetrieval.retrieve(root, "approval receipt evidence", 2);
        Assertions.assertEquals(List.of(readme, guide), citations.stream().map(SourceRetrieval.Citation::path).toList());
        Assertions.assertEquals(0, citations.get(1).matches(), "Follow the same link when it is readable prose");
    }

    @Test void readmeLinksFollowListAndParagraphIndentation() throws Exception {
        String readme = "README.md";
        String guide = "docs/Guide.md";
        String literal = "Approval receipt evidence [`native check`](docs/Guide.md#verification)";
        write(guide, "## Verification\nThe bound identity is recorded here.\n");

        for (String prose : List.of(
                "Operational scope:\n    " + literal,
                "- Scope\n    - " + literal,
                "- Scope\n\n    " + literal,
                "- Scope\n    - Archive\n\n      " + literal)) {
            write(readme, "# Archive\n\n" + prose + "\n");
            var citations = SourceRetrieval.retrieve(root, "approval receipt evidence", 2);
            Assertions.assertEquals(List.of(readme, guide), citations.stream().map(SourceRetrieval.Citation::path).toList(), prose);
        }

        write(readme, "# Archive\n\n- Scope\n\n      " + literal + "\n");
        var citations = SourceRetrieval.retrieve(root, "approval receipt evidence", 2);
        Assertions.assertEquals(List.of(readme), citations.stream().map(SourceRetrieval.Citation::path).toList(),
                "Code blocks can start inside a list item after a blank line");
    }

    @Test void malformedUtf8PreservesDiscoveredContextAndRefusesDeclaredSource() throws Exception {
        String invalid = "docs/Invalid.md";
        String valid = "docs/Valid.md";
        write(valid, "Invoice evidence\n");
        Files.write(root.resolve(invalid), new byte[]{(byte) 0xC3, 0x28});

        var context = SourceRetrieval.retrieveContext(root, "invoice evidence", 5, Set.of());
        Assertions.assertEquals(List.of(valid), context.citations().stream().map(SourceRetrieval.Citation::path).toList(),
                "Keep the valid neighbor of a broken document");
        Assertions.assertEquals(List.of(new SourceRetrieval.Diagnostic("RAG-SOURCE-UTF8", invalid)), context.diagnostics(),
                "Report the skipped file by path");
        var rejection = Assertions.assertThrows(IllegalArgumentException.class,
                () -> SourceRetrieval.retrieveContext(root, "invoice evidence", 5, Set.of(invalid)),
                "A declared source cannot be skipped");
        Assertions.assertTrue(rejection.getMessage().contains("RAG-SOURCE-UTF8 " + invalid),
                "Identify the rejected declared source");
    }

    private void write(String relative, String value) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, value);
    }

    private static String sha(Path file) throws Exception {
        return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
