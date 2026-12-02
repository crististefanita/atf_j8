package com.atf.governance.review;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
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
        try (var files = Files.walk(root)) {
            for (Path file : files.filter(Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                String path = root.relativize(file).toString().replace('\\', '/');
                if (path.contains("/target/") || path.startsWith("target/") || path.startsWith(".git/")) continue;
                observed.add(path); var row = receipt.path("documents").path(path);
                String en = row.path("enSha256").asText(), ro = row.path("roSha256").asText();
                String actual = EvidenceFiles.digest(EvidenceFiles.resolve(root, path));
                if (!en.matches("[a-f0-9]{64}") || !ro.matches("[a-f0-9]{64}") || !actual.equals(en) && !actual.equals(ro))
                    add(findings, path, "Rerun the paired audit after changing Markdown; preserve exact EN and RO document digests.");
            }
        }
        var declared = new HashSet<String>(); receipt.path("documents").fieldNames().forEachRemaining(declared::add);
        if (!receipt.path("documents").isObject() || !observed.equals(declared))
            add(findings, ReviewInputs.DOCUMENTATION, "Bind the complete maintained Markdown inventory, without missing or borrowed documents.");
        return List.copyOf(findings);
    }

    private static void add(List<BundleReview.Finding> findings, String path, String repair) {
        findings.add(new BundleReview.Finding("DOC-PAIR-RECEIPT", path, "Repair hint: " + repair
                + " Owner: atf-governance. Recheck: TranslationRules <english-root> <romanian-root>, then GovernanceReview verify with explicit external evidence directories."));
    }
}
