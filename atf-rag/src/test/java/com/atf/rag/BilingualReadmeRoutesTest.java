package com.atf.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class BilingualReadmeRoutesTest {
    @TempDir Path root;

    @Test void invoiceParaphrasesReachTheAdmittedContractAndPurchaseTest() throws Exception {
        String owner = "atf-shop/README.md";
        String contract = "config/shop-contract.json";
        String purchaseTest = "atf-shop/src/test/java/PurchaseTest.java";
        String prose = "Shop purchase confirmation connects the checkout invoice number with the placed order.\n"
                + "Read the [evidence contract](../config/shop-contract.json) and the [purchase test]"
                + "(src/test/java/PurchaseTest.java).";
        write(owner, "# Shop\n\n" + prose + "\n");
        write("atf-shop/pom.xml", "<project/>\n");
        write(contract, "{}\n");
        write(purchaseTest, "class PurchaseTest {}\n");

        for (String query : List.of("În Shop, cum verific că factura vine din comanda confirmată?",
                "Where does the checkout check tie the invoice number to the confirmed purchase?")) {
            var result = SourceRetrieval.retrieveContext(root, query, 3, Set.of(contract));
            Assertions.assertEquals(List.of(owner, contract, purchaseTest),
                    result.citations().stream().map(SourceRetrieval.Citation::path).toList(), query);
            Assertions.assertEquals(prose, result.citations().getFirst().excerpt(), query);
        }
    }

    @Test void catalogNavigationParaphrasesCiteTheExactComponentTest() throws Exception {
        String owner = "atf-shop/README.md";
        String test = "atf-shop/src/test/java/CatalogNavigationTest.java";
        String row = "| Catalog navigation keeps the selected product ID on the detail page and shows its name. | "
                + "[Rejects the same name at a different ID](src/test/java/CatalogNavigationTest.java#L4-L6) |";
        String declaration = "    void refusesDifferentProductIdEvenWhenTheNameMatches() {\n"
                + "        check();\n    }";
        write("atf-shop/pom.xml", "<project/>\n");
        write(owner, "# Shop\n\n" + row + "\n");
        write(test, "class CatalogNavigationTest {\n\n\n" + declaration + "\n}\n");
        write("docs/CatalogNotes.md", "The detail page shows the name and identity of the selected product in the catalog.\n");

        for (String query : List.of(
                "Which check confirms the selected product identity and name on the catalog detail page?",
                "Ce verificare confirmă identitatea și numele produsului selectat din catalog după deschiderea detaliilor?",
                "Verificare pentru produsul selectat din catalog: același nume la deschiderea detaliilor?",
                "Care test prinde un produs cu același nume, dar cu alt identificator, când deschid detaliile din catalog?")) {
            var citations = SourceRetrieval.retrieve(root, query, 2);
            Assertions.assertEquals(List.of(owner, test),
                    citations.stream().map(SourceRetrieval.Citation::path).toList(), query);
            var component = citations.get(1);
            Assertions.assertEquals(4, component.firstLine(), query);
            Assertions.assertEquals(6, component.lastLine(), query);
            Assertions.assertEquals(declaration, component.excerpt(), query);
        }
    }

    @Test void romanianQuestionsFollowTheEnglishOwnerRoute() throws Exception {
        String owner = "atf-shop/README.md";
        String test = "atf-shop/src/test/java/InvoiceTest.java";
        String guide = "docs/Results.md";
        String prose = "Shop compares the invoice to the order identity.\n"
                + "Read the [invoice test](src/test/java/InvoiceTest.java) and the [results](../docs/Results.md).";
        write(owner, "# Shop\n\n" + prose + "\n");
        write("atf-shop/pom.xml", "<project/>\n");
        write(test, "class InvoiceTest {}\n");
        write(guide, "Open the accepted report.\n");

        for (String query : List.of("Cum verific identitatea facturii după finalizarea comenzii?",
                "Cum verific identitatea facturii dupa finalizarea comenzii?")) {
            var result = SourceRetrieval.retrieve(root, query, 3);
            Assertions.assertEquals(List.of(owner, test, guide), result.stream().map(SourceRetrieval.Citation::path).toList());
            Assertions.assertEquals(prose, result.getFirst().excerpt());
        }
    }

    @Test void checkoutRenderingQuestionsCiteTheConsolidatedTest() throws Exception {
        write("atf-shop/pom.xml", "<project/>\n");
        String owner = "atf-shop/README.md";
        String test = "atf-shop/src/test/java/ShopSingleFlowUiIT.java";
        write(owner, "# Shop\n\n| Checkout rendering. A visible element with positive area accompanies payment and confirmation. "
                + "The consolidated test keeps both checks in one checkpoint. "
                + "| [Consolidated UI flow](src/test/java/ShopSingleFlowUiIT.java#L2-L4) |\n");
        assertExactRoute(owner, test, List.of(
                "Which test keeps both payment and confirmation in one checkout checkpoint?",
                "Ce test din checkout verifică un element vizibil cu arie pozitivă în etapa de plată și confirmare?",
                "Ce test verifică plata și confirmarea în același checkpoint la checkout?"));
    }

    @Test void receiptQuestionsCiteTheAdmissionTest() throws Exception {
        write("atf-governance/pom.xml", "<project/>\n");
        String owner = "atf-governance/README.md";
        String test = "atf-governance/src/test/java/EvidenceAdmissionTest.java";
        write(owner, "# Governance\n\n- [shopCaptureAdmitsOnlyItsObservedOriginAndItsRequestedExecution]"
                + "(src/test/java/EvidenceAdmissionTest.java#L2-L4) admits each original with its own ID "
                + "and refuses the other receipt even with the same Reporting JAR.\n");
        assertExactRoute(owner, test, List.of(
                "Which test admits a captured Shop run only with its original execution ID and observed Reporting origin?",
                "Ce test admite o execuție Shop capturată doar cu identificatorul execuției originale și originea Reporting observată?"));
    }

    private void assertExactRoute(String owner, String test, List<String> queries) throws Exception {
        String declaration = "    void rejectsWrongEvidence() {\n        check();\n    }";
        write(test, "class Case {\n" + declaration + "\n}\n");
        for (String query : queries) {
            var citations = SourceRetrieval.retrieve(root, query, 2);
            Assertions.assertEquals(List.of(owner, test),
                    citations.stream().map(SourceRetrieval.Citation::path).toList(), query);
            var proof = citations.get(1);
            Assertions.assertEquals(2, proof.firstLine(), query);
            Assertions.assertEquals(4, proof.lastLine(), query);
            Assertions.assertEquals(declaration, proof.excerpt(), query);
        }
    }

    private void write(String relative, String value) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, value);
    }
}
