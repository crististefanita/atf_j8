package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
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
        for (var axis : review.path("axes")) {
            String id = axis.path("id").asText(); observed.add(id);
            String family = List.of("retrieval", "admission", "semantic-calibration").contains(id) ? "RAG" : "ATF";
            if (!axis.path("family").asText().equals(family) || !List.of("PASS", "PARTIAL", "BLOCKED", "NOT_RUN").contains(axis.path("status").asText())
                    || axis.path("score").asInt() < 1 || axis.path("score").asInt() > 100
                    || axis.path("rationale").asText().isBlank() || axis.path("limits").asText().isBlank() || axis.path("citations").isEmpty())
                findings.add("RAG-QUALITY: Repair hint: provide family, status, 1..100 judgment, rationale, limits and citations for " + id);
            for (var citation : axis.path("citations")) {
                Path file = EvidenceFiles.resolve(root, citation.path("path").asText());
                long lines;
                try (var source = java.nio.file.Files.lines(file)) { lines = source.count(); }
                if (!CanonicalFiles.digest(file).equals(citation.path("sha256").asText()) || citation.path("firstLine").asInt() < 1
                        || citation.path("lastLine").asInt() < citation.path("firstLine").asInt() || citation.path("lastLine").asInt() > lines)
                    findings.add("RAG-CITATION: Repair hint: cite exact current source bytes and a real line range for " + id);
            }
        }
        if (!observed.equals(AXES) || review.path("axes").size() != AXES.size())
            findings.add("RAG-QUALITY: Repair hint: evaluate all distinct RAG and ATF axes without duplicate or invented dimensions.");
        return List.copyOf(findings);
    }
}
