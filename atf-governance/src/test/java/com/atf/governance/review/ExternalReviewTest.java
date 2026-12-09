package com.atf.governance.review;

import com.atf.governance.review.receipts.DocumentationReceiptReview;
import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class ExternalReviewTest {
    @TempDir Path root;

    @Test public void externalDocumentationReceiptRejectsStaleOrIncompleteInventoryAndAcceptsARealRepair() throws Exception {
        Files.writeString(root.resolve("README.md"), "# Source\n");
        Path generated = Files.createDirectories(root.resolve("target")).resolve("generated.md");
        Files.writeString(generated, "# Generated output\n");
        var receipt = JsonEvidence.object().put("tool", "TranslationRules").put("exitCode", 0).put("output", "PASSED: paired documents");
        var documents = receipt.putObject("documents");
        var row = documents.putObject("README.md");
        String hash = CanonicalFiles.digest(root.resolve("README.md")); row.put("enSha256", hash).put("roSha256", "b".repeat(64));
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
        Files.writeString(root.resolve("README.md"), "# Changed source\n");
        var stale = DocumentationReceiptReview.inspect(root, receipt);
        Assertions.assertTrue(stale.stream().anyMatch(f -> f.rule().equals("DOC-PAIR-RECEIPT") && f.path().equals("README.md")
                && f.hint().contains("Repair hint:") && f.hint().contains("Owner:") && f.hint().contains("Recheck:")));
        row.put("enSha256", CanonicalFiles.digest(root.resolve("README.md")));
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
        String borrowed = CanonicalFiles.digest(generated);
        documents.putObject("target/generated.md").put("enSha256", borrowed).put("roSha256", borrowed);
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).stream()
                .anyMatch(f -> f.rule().equals("DOC-PAIR-RECEIPT") && f.path().equals("target/generated.md")));
        documents.remove("target/generated.md");
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
    }

    @Test public void claimedTranslationSuccessCannotReplaceTheActualSuccessfulReceiptShape() throws Exception {
        var receipt = JsonEvidence.object().put("tool", "TranslationRules").put("exitCode", 0).put("output", "PASSED: paired");
        receipt.putObject("documents");
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
        for (String value : List.of("wrong tool", "missing status")) {
            var changed = receipt.deepCopy(); changed.put(value.equals("wrong tool") ? "tool" : "output", value);
            Assertions.assertFalse(DocumentationReceiptReview.inspect(root, changed).isEmpty());
        }
        var coerced = receipt.deepCopy(); coerced.put("exitCode", "0");
        Assertions.assertFalse(DocumentationReceiptReview.inspect(root, coerced).isEmpty());
    }
}
