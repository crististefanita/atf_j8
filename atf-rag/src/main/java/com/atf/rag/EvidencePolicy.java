package com.atf.rag;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Applies the named UI/API policy without inventing evidence for a UI-only invocation. */
final class EvidencePolicy {
    private static final Set<String> UI_ONLY = Set.of(
            "CatalogUiIT#selectedProductKeepsItsIdentityOnTheDetailPage",
            "ShopUiOnlyPurchaseUiIT#configuredGuestCanCompletePurchaseWithUiEvidenceOnly",
            "ShopSingleFlowUiIT#configuredGuestCompletesOneUiOnlyFlow");
    private EvidencePolicy() { }

    static List<String> inspect(String identity, List<String> published, JsonNode audit, List<String> sourceFindings) {
        boolean known = BundleReview.METHODS.stream().anyMatch(method -> method.endsWith('.' + identity));
        boolean uiOnly = UI_ONLY.contains(identity), hasApi = false, compared = false, invalidShape = false;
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
