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

    @Test public void romanianRunQuestionFollowsTheReceiptOwnerInAnEnglishCorpus() throws Exception {
        String owner = "docs/testing/Results.md";
        write("atf-reporting/pom.xml", "<project/>");
        write("atf-reporting/README.md",
                "Verify the [receipt for the requested Shop execution](../docs/testing/Results.md#original-run).");
        write(owner, "# Original run\nThe requested Shop execution admits its own receipt.");
        write("docs/testing/Legacy.md", "An original Shop report remains readable.");

        for (String query : List.of("Which receipt verifies the original Shop report for the requested execution?",
                "Care recepție verifică raportul original Shop pentru execuția cerută?",
                "Care recipisă verifică raportul original Shop pentru execuția solicitată?")) {
            var paths = SourceRetrieval.retrieve(root, query, 3).stream().map(SourceRetrieval.Citation::path).toList();
            Assertions.assertEquals(List.of("atf-reporting/README.md", owner, "docs/testing/Legacy.md"), paths,
                    "RAG-ROUTE: Follow the owner link for the same execution concepts in both languages.");
        }
    }

    @Test public void readmeRouteKeepsLinkedCodeLabels() throws Exception {
        String readme = "atf-shop/README.md";
        String owner = "atf-shop/src/main/java/ShopApiRules.java";
        write("atf-shop/pom.xml", "<project/>");
        write(owner, "class Rules {}\n");
        for (String label : List.of("ShopApiRules.order", "`ShopApiRules.order`")) {
            String excerpt = "| Checkout invoice | [" + label + "](src/main/java/ShopApiRules.java#L89-L99) |";
            write(readme, "# Shop\n\n" + excerpt + "\n");
            var citations = SourceRetrieval.retrieve(root, "checkout invoice", 3);
            Assertions.assertEquals(List.of(readme, owner), citations.stream().map(SourceRetrieval.Citation::path).toList(), label);
            Assertions.assertEquals(excerpt, citations.getFirst().excerpt());
            Assertions.assertEquals(3, citations.getFirst().firstLine());
        }
    }

    @Test public void readmeRouteIgnoresLinksInsideCodeExamples() throws Exception {
        String readme = "atf-shop/README.md";
        write("atf-shop/pom.xml", "<project/>");
        for (String file : List.of("Inline", "Nested", "Fenced")) {
            write("docs/" + file + ".md", "Unrelated example destination.\n");
        }
        write(readme, """
                Checkout invoice example: `[Plain label](../docs/Inline.md)`.
                Checkout invoice example: ``[`ShopApiRules.order`](../docs/Nested.md)``.

                ```markdown
                Checkout invoice example: [Fenced label](../docs/Fenced.md).
                ```
                """);

        Assertions.assertEquals(List.of(readme), SourceRetrieval.retrieve(root, "checkout invoice", 5)
                .stream().map(SourceRetrieval.Citation::path).toList());
    }

    private void write(String relative, String value) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, value);
    }

    private static String sha(Path file) throws Exception {
        return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
