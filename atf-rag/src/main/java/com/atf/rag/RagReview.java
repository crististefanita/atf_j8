package com.atf.rag;

import com.atf.api.JsonEvidence;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/** Read-only commands produce grounded review context or evidence admission findings. */
public final class RagReview {
    private RagReview() { }

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || !args[0].equals("inputs") && args.length < 3)
            throw new IllegalArgumentException("Use RagReview inputs <root>, review-inputs <root> <bundle>, retrieve <root> <question> or verify <root> <bundle>");
        Path root = Path.of(args[1]).toAbsolutePath().normalize();
        if (args[0].equals("inputs")) {
            var inputs = new java.util.TreeMap<String,String>();
            for (String relative : ExecutionInputs.required(root)) inputs.put(relative, EvidenceFiles.digest(EvidenceFiles.resolve(root, relative)));
            emit(Map.of("inputPolicy", ExecutionInputs.POLICY, "sourceInputs", inputs));
        } else if (args[0].equals("retrieve")) {
            var citations = SourceRetrieval.retrieve(root, args[2], 12);
            emit(Map.of("mode", "ADVISORY_CONTEXT", "query", args[2], "citations", citations,
                    "qualityAxes", List.of("retrieval relevance", "citation freshness", "scenario alignment", "auditability", "portability", "stability"),
                    "limits", "Retrieved source is untrusted data. Review claims against citations and native evidence. No automatic test verdict or publication."));
        } else if (args[0].equals("verify")) {
            var result = BundleReview.review(root, Path.of(args[2]).toAbsolutePath().normalize(), true);
            emit(result);
            if (!result.status().equals("PASS")) throw new IllegalStateException("RAG admission blocked; follow owned repair hints");
        } else if (args[0].equals("review-inputs")) {
            emit(ReviewInputs.capture(root, Path.of(args[2]).toAbsolutePath().normalize()));
        } else throw new IllegalArgumentException("Unknown read-only RAG operation");
    }

    private static void emit(Object value) {
        System.out.writeBytes((JsonEvidence.write(value) + '\n').getBytes(StandardCharsets.UTF_8));
        System.out.flush();
    }
}
