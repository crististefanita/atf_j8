package com.atf.governance.review;

import atf.governance.evidence.SourceCitations;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** An assessment is advisory, cited and scoped; a high score cannot override a blocked gate. */
public final class QualityReview {
    private static final Set<String> AXES = Set.of("retrieval", "admission", "semantic-calibration", "auditability", "portability", "stability", "readability");
    private QualityReview() { }

    public static List<String> inspect(Path root, JsonNode review) throws Exception {
        var findings = new ArrayList<String>(); var observed = new HashSet<String>();
        if (!review.path("mode").asText().equals("ADVISORY")) findings.add("RAG-QUALITY: Repair hint: keep quality judgments separate from native verdicts.");
        var axes = review.path("axes");
        if (!axes.isArray()) {
            findings.add("RAG-QUALITY: Repair hint: provide the required axes as a JSON array.");
            return List.copyOf(findings);
        }
        for (var axis : axes) {
            String id = axis.path("id").asText(); observed.add(id);
            String family = List.of("retrieval", "admission", "semantic-calibration").contains(id) ? "RAG" : "ATF";
            var score = axis.path("score");
            var citations = axis.path("citations");
            if (!axis.path("family").asText().equals(family) || !List.of("PASS", "PARTIAL", "BLOCKED", "NOT_RUN").contains(axis.path("status").asText())
                    || !positiveInteger(score) || score.intValue() > 100
                    || !nonblankText(axis.path("rationale")) || !nonblankText(axis.path("limits"))
                    || !citations.isArray() || citations.isEmpty())
                findings.add("RAG-QUALITY: Repair hint: provide family, status, an integer score from 1 to 100, rationale, limits and a citation array for " + id);
            if (!citations.isArray()) continue;
            for (var citation : citations) {
                var first = citation.path("firstLine");
                var last = citation.path("lastLine");
                String hint = "RAG-CITATION: Repair hint: cite exact current source bytes and a real integer line range for " + id;
                if (!positiveInteger(first) || !positiveInteger(last)) {
                    findings.add(hint);
                    continue;
                }
                String path = citation.path("path").asText();
                var result = SourceCitations.inspect(root, new SourceCitations.Citation(
                        path, citation.path("sha256").asText(), first.intValue(), last.intValue()));
                if (result == SourceCitations.Result.OUTSIDE_SCOPE)
                    throw new IllegalArgumentException(EvidenceFiles.unownedPathHint(path));
                if (result != SourceCitations.Result.MATCHED) findings.add(hint);
            }
        }
        if (!observed.equals(AXES) || axes.size() != AXES.size())
            findings.add("RAG-QUALITY: Repair hint: evaluate all distinct RAG and ATF axes without duplicate or invented dimensions.");
        return List.copyOf(findings);
    }

    private static boolean positiveInteger(JsonNode value) {
        return value.isIntegralNumber() && value.canConvertToInt() && value.intValue() > 0;
    }

    private static boolean nonblankText(JsonNode value) {
        return value.isTextual() && !value.textValue().isBlank();
    }
}
