package com.atf.governance.review.receipts;

import com.atf.governance.review.BundleReview;
import com.atf.governance.review.ReviewInputs;
import atf.governance.evidence.CanonicalFiles;
import com.atf.governance.DocumentationRules;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

/** External paired-document receipts remain bound to the exact maintained inventory. */
public final class DocumentationReceiptReview {
    private DocumentationReceiptReview() { }

    public static List<BundleReview.Finding> inspect(Path root, JsonNode receipt) throws Exception {
        var findings = new ArrayList<BundleReview.Finding>(); var observed = new HashSet<String>();
        if (!receipt.path("tool").asText().equals("TranslationRules") || !receipt.path("exitCode").isInt()
                || receipt.path("exitCode").intValue() != 0 || !receipt.path("output").asText().startsWith("PASSED:"))
            add(findings, ReviewInputs.DOCUMENTATION, "Retain the actual successful TranslationRules invocation; a label alone cannot establish paired documentation.");
        for (var entry : DocumentationRules.maintainedInventory(root)) {
            if (entry.escaped()) { add(findings, entry.relative(), "Restore canonical document ownership before binding its receipt."); continue; }
            observed.add(entry.relative());
        }
        var declared = new java.util.TreeMap<String,List<String>>();
        receipt.path("documents").fields().forEachRemaining(entry -> declared.put(entry.getKey(),
                List.of(entry.getValue().path("enSha256").asText(), entry.getValue().path("roSha256").asText())));
        if (!receipt.path("documents").isObject()) add(findings, ReviewInputs.DOCUMENTATION, "Declare the complete paired document inventory.");
        // An explicitly empty historical receipt checks its shape; current generators require owned sources.
        if (!observed.isEmpty() || !declared.isEmpty())
            for (var entry : CanonicalFiles.inspectAlternatives(root, observed, declared))
                add(findings, entry.path(), "Rerun the paired audit against the exact maintained inventory; preserve valid EN and RO digests and reject missing, stale or borrowed documents.");
        return List.copyOf(findings);
    }

    private static void add(List<BundleReview.Finding> findings, String path, String repair) {
        findings.add(new BundleReview.Finding("DOC-PAIR-RECEIPT", path, "Repair hint: " + repair
                + " Owner: atf-governance. Recheck: TranslationRules <english-root> <romanian-root>, then GovernanceReview verify with explicit external evidence directories."));
    }
}
