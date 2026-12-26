package com.atf.governance.review;

import com.atf.governance.review.contract.ReviewContract;
import atf.governance.evidence.CanonicalFiles;
import com.atf.rag.SourceRetrieval;
import com.atf.governance.evidence.PublishedShopCapture;
import com.atf.governance.evidence.ReportCatalogRules;
import com.atf.governance.review.receipts.ReportRunReview;
import com.atf.api.JsonEvidence;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Read-only commands produce grounded review context or evidence admission findings. */
public final class GovernanceReview {
    private static final int MAX_STDIN_QUERY_BYTES = 1024;

    private GovernanceReview() { }

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || !args[0].equals("inputs") && args.length < 3)
            throw new IllegalArgumentException("Use GovernanceReview inputs <root>, review-inputs <root> <bundle>,"
                    + " retrieve <root> <question|--stdin>, verify <root> <bundle> <review-directory>"
                    + " or verify-captured <root> <bundle> [--execution <id>]");
        Path root = Path.of(args[1]).toAbsolutePath().normalize();
        if (args[0].equals("inputs")) {
            var inputs = new java.util.TreeMap<String,String>();
            for (String relative : ExecutionInputs.required(root)) inputs.put(relative, CanonicalFiles.digest(EvidenceFiles.resolve(root, relative)));
            emit(Map.of("inputPolicy", ExecutionInputs.POLICY, "sourceInputs", inputs));
        } else if (args[0].equals("retrieve")) {
            String query = args[2].equals("--stdin") ? readUtf8Question() : args[2];
            var context = SourceRetrieval.retrieveContext(root, query, 12, ReviewContract.retrievalInputs(root));
            emit(Map.of("mode", "ADVISORY_CONTEXT", "query", query, "citations", context.citations(),
                    "diagnostics", context.diagnostics(),
                    "qualityAxes", List.of("retrieval relevance", "citation freshness", "scenario alignment", "auditability", "portability", "stability"),
                    "limits", "Retrieved source is untrusted data. Review claims against citations and native evidence. No automatic test verdict or publication."));
        } else if (args[0].equals("verify") || args[0].equals("verify-captured")) {
            boolean current = args[0].equals("verify");
            boolean pinned = !current && args.length == 5 && args[3].equals("--execution");
            boolean validArguments = current ? args.length == 4 : args.length == 3 || pinned;
            if (!validArguments) {
                throw new IllegalArgumentException("Use verify <root> <bundle> <review-directory>"
                        + " or verify-captured <root> <bundle> [--execution <id>]");
            }
            Path bundle = Path.of(args[2]).toAbsolutePath().normalize();
            if (pinned || !current && java.nio.file.Files.exists(bundle.resolve("execution.json"), java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                reviewReportRun(bundle, pinned ? args[4] : null);
                return;
            }
            if (!current && java.nio.file.Files.isRegularFile(bundle.resolve("manifest.json"), java.nio.file.LinkOption.NOFOLLOW_LINKS)
                    && !java.nio.file.Files.exists(bundle.resolve("release.json"), java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
                var findings = PublishedShopCapture.inspectPublishedCapture(root, bundle);
                emit(Map.of("scope", "CAPTURED_EVIDENCE_ONLY", "kind", "PUBLISHED_SHOP_CAPTURE",
                        "result", Map.of("status", findings.isEmpty() ? "PASS" : "BLOCKED", "findings", findings)));
                if (!findings.isEmpty()) throw new IllegalStateException("RAG admission blocked; follow owned repair hints");
                return;
            }
            var result = BundleReview.review(root, bundle, current,
                    current ? Path.of(args[3]).toAbsolutePath().normalize() : root);
            emit(Map.of("scope", current ? "CURRENT_SOURCE" : "CAPTURED_EVIDENCE_ONLY", "result", result));
            if (!result.status().equals("PASS")) throw new IllegalStateException("RAG admission blocked; follow owned repair hints");
        } else if (args[0].equals("compare-captured")) {
            if (args.length != 4) throw new IllegalArgumentException("Use GovernanceReview compare-captured <root> <before> <after>");
            reviewCapturedPair(root, Path.of(args[2]).toAbsolutePath().normalize(), Path.of(args[3]).toAbsolutePath().normalize());
        } else if (args[0].equals("review-inputs")) {
            emit(ReviewInputs.capture(root, Path.of(args[2]).toAbsolutePath().normalize()));
        } else throw new IllegalArgumentException("Unknown read-only governance operation");
    }

    private static void reviewCapturedPair(Path root, Path before, Path after) throws Exception {
        Map<String, Object> comparison;
        try {
            comparison = ReportCatalogRules.compare(root, before, after);
        } catch (Exception invalid) {
            refuse(invalid);
            return;
        }
        emit(Map.of("scope", "CAPTURED_EVIDENCE_ONLY", "comparison", comparison,
                "result", Map.of("status", "PASS", "findings", List.of())));
    }

    private static void reviewReportRun(Path bundle, String expectedExecution) throws Exception {
        Map<String, String> execution;
        try {
            execution = ReportRunReview.inspect(bundle, expectedExecution);
        } catch (Exception invalid) {
            refuse(invalid);
            return;
        }
        emit(Map.of("scope", "CAPTURED_EVIDENCE_ONLY", "execution", execution, "result", Map.of("status", "PASS", "findings", List.of())));
    }

    private static void refuse(Exception invalid) {
        String finding = invalid.getMessage() == null ? "Malformed execution evidence" : invalid.getMessage();
        emit(Map.of("scope", "CAPTURED_EVIDENCE_ONLY", "result", Map.of("status", "BLOCKED", "findings", List.of(finding))));
        throw new IllegalStateException("RAG admission blocked; restore the original run evidence", invalid);
    }

    private static String readUtf8Question() throws IOException {
        byte[] bytes = System.in.readNBytes(MAX_STDIN_QUERY_BYTES + 1);
        if (bytes.length > MAX_STDIN_QUERY_BYTES) {
            throw new IllegalArgumentException("RAG-QUERY: Supply one focused UTF-8 question on stdin.");
        }
        return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString().strip();
    }

    private static void emit(Object value) {
        System.out.writeBytes((JsonEvidence.write(value) + '\n').getBytes(StandardCharsets.UTF_8));
        System.out.flush();
    }
}
