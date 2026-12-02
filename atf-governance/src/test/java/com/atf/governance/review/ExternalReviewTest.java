package com.atf.governance.review;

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
        var receipt = JsonEvidence.object().put("tool", "TranslationRules").put("exitCode", 0).put("output", "PASSED: paired documents");
        var row = receipt.putObject("documents").putObject("README.md");
        String hash = EvidenceFiles.digest(root.resolve("README.md")); row.put("enSha256", hash).put("roSha256", "b".repeat(64));
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
        Files.writeString(root.resolve("README.md"), "# Changed source\n");
        var stale = DocumentationReceiptReview.inspect(root, receipt);
        Assertions.assertTrue(stale.stream().anyMatch(f -> f.rule().equals("DOC-PAIR-RECEIPT") && f.path().equals("README.md")
                && f.hint().contains("Repair hint:") && f.hint().contains("Owner:") && f.hint().contains("Recheck:")));
        row.put("enSha256", EvidenceFiles.digest(root.resolve("README.md")));
        Assertions.assertTrue(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
        receipt.withObject("documents").putObject("borrowed.md");
        Assertions.assertFalse(DocumentationReceiptReview.inspect(root, receipt).isEmpty());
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
