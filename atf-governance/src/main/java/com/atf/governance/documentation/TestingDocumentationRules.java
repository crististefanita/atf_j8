package com.atf.governance.documentation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Testing has one strategy owner and a separate interpretation guide, rather than a run-count ledger. */
public final class TestingDocumentationRules {
    private TestingDocumentationRules() { }

    public static List<String> inspect(Map<String,String> documents) {
        var findings = new ArrayList<String>();
        for (String required : List.of("docs/testing/README.md", "docs/testing/Results.md"))
            if (!documents.containsKey(required)) findings.add("Restore " + required);
        if (documents.containsKey("docs/Testing.md")) findings.add("Remove the competing top-level strategy owner");
        for (String route : List.of("README.md", "docs/README.md")) {
            String target = route.equals("README.md") ? "docs/testing/README.md" : "testing/README.md";
            if (!documents.getOrDefault(route, "").contains("](" + target + ")")) findings.add("Route " + route + " to " + target);
        }
        String strategy = documents.getOrDefault("docs/testing/README.md", "");
        if (!strategy.contains("](Results.md)")) findings.add("Route strategy to result interpretation");
        for (String required : List.of("Playwright", "Selenium", "UI_ONLY", "UI_API"))
            if (!strategy.contains(required)) findings.add("Explain the proof boundary of " + required);
        String results = documents.getOrDefault("docs/testing/Results.md", "");
        for (String required : List.of("PASS", "FAIL", "SKIP", "Extent", "GIVEN", "WHEN", "THEN", "RESULT"))
            if (!results.contains(required)) findings.add("Explain outcome or report stage " + required);
        for (var entry : documents.entrySet()) if (entry.getKey().startsWith("docs/testing/")
                && entry.getValue().matches("(?s).*\\b[0-9]+ (?:tests|de teste)\\b.*"))
            findings.add("Keep changing run counts in qualified evidence, not in " + entry.getKey());
        return findings.stream().map(finding -> "DOC-TESTING-OWNER: Repair hint: " + finding
                + ". Keep strategy, evidence limits and result interpretation under docs/testing; commands remain collapsed. Owner: docs/testing/README.md. Recheck: mvn -pl atf-governance -am verify.").toList();
    }
}
