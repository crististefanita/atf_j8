package com.atf.governance.review;

import com.atf.governance.review.contract.ReviewContract;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Applies the named UI/API policy without inventing evidence for a UI-only invocation. */
final class EvidencePolicy {
    private EvidencePolicy() { }

    static List<String> inspect(ReviewContract.Mode mode, List<String> published, JsonNode audit, List<String> sourceFindings) {
        boolean known = mode != null;
        boolean uiOnly = mode == ReviewContract.Mode.UI_ONLY, hasApi = false, compared = false, invalidShape = false;
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            hasApi |= !event.path("exchanges").isEmpty();
            compared |= event.path("kind").asText().equals("VALIDATION") && event.path("comparisons").isArray() && !event.path("comparisons").isEmpty();
            invalidShape |= event.has("exchanges") && !event.path("exchanges").isArray();
        }
        var findings = new ArrayList<String>();
        if (!known || uiOnly == hasApi || !compared || invalidShape)
            findings.add("RAG-EVIDENCE-POLICY: preserve actual comparisons and the named UI-only or UI/API policy; one cannot substitute for the other");
        for (String rule : published)
            if (!(rule.equals("request response evidence split") && known && uiOnly && !hasApi && compared && !invalidShape && sourceFindings.isEmpty())) findings.add(rule);
        return List.copyOf(findings);
    }
}
