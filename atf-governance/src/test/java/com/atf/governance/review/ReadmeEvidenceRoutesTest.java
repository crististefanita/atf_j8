package com.atf.governance.review;

import com.atf.core.RunConfiguration;
import com.atf.rag.SourceRetrieval;
import com.atf.rag.SourceRetrieval.Citation;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;

public final class ReadmeEvidenceRoutesTest {
    private static final String SHOP = "atf-shop/README.md";

    @ParameterizedTest(name = "{0}")
    @CsvFileSource(resources = "/governance/readme-evidence-queries.csv", numLinesToSkip = 1)
    void readmeRouteCitesTheDecisiveEvidence(String scenario, Route route, String question) throws Exception {
        Path root = RunConfiguration.findRoot();
        var citations = SourceRetrieval.retrieve(root, question, 6);
        Assertions.assertFalse(citations.isEmpty(), scenario);
        var owner = citations.getFirst();
        Assertions.assertEquals(route.owner, owner.path(), scenario + ": start at the responsible README");
        var proof = citations.stream().filter(citation -> citation.path().equals(route.target)).findFirst()
                .orElseThrow(() -> new AssertionError(scenario + ": missing cited evidence " + route.target));
        Assertions.assertTrue(owner.excerpt().contains(route.link(root, proof)),
                scenario + ": follow the declared destination");
        Assertions.assertTrue(proof.excerpt().stripLeading().startsWith(route.opening())
                        && proof.excerpt().contains(route.landmark),
                scenario + ": start at the named test or section");
        Assertions.assertTrue(proof.excerpt().contains(route.decisive), scenario + ": include the decisive evidence");
        var source = Files.readAllLines(root.resolve(proof.path()));
        Assertions.assertEquals(String.join("\n", source.subList(proof.firstLine() - 1, proof.lastLine())),
                proof.excerpt(), scenario + ": cite the original inclusive interval");
    }

    private enum Route {
        CATALOG(SHOP, "atf-shop/src/test/java/com/atf/shop/pages/CatalogNavigationTest.java", "",
                "refusesDifferentProductIdEvenWhenTheNameMatches()", "route.comparisons()"),
        RECEIPT("atf-governance/README.md",
                "atf-governance/src/test/java/com/atf/governance/review/EvidenceAdmissionTest.java", "",
                "shopCaptureAdmitsOnlyItsObservedOriginAndItsRequestedExecution()",
                "replay.getMessage().contains(\"requested by the caller\")"),
        PARITY(SHOP, "docs/testing/Results.md", "shop-checkpoint-api-parity",
                "<a id=\"shop-checkpoint-api-parity\"></a>", "artifacts/README.md#shop-checkpoint-parity");

        private final String owner;
        private final String target;
        private final String anchor;
        private final String landmark;
        private final String decisive;

        Route(String owner, String target, String anchor, String landmark, String decisive) {
            this.owner = owner;
            this.target = target;
            this.anchor = anchor;
            this.landmark = landmark;
            this.decisive = decisive;
        }

        String opening() {
            return anchor.isEmpty() ? "@Test" : landmark;
        }

        String link(Path root, Citation proof) {
            String destination = root.resolve(owner).getParent().relativize(root.resolve(target))
                    .toString().replace('\\', '/');
            String fragment = anchor.isEmpty() ? "#L" + proof.firstLine() + "-L" + proof.lastLine() : "#" + anchor;
            return "(" + destination + fragment + ")";
        }
    }
}
