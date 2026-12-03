package com.atf.governance.documentation;

import atf.governance.markdown.MarkdownSource;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

/** Testing has one strategy owner and a separate interpretation guide, rather than a run-count ledger. */
public final class TestingDocumentationRules {
    private static final Pattern CODE_NAME = Pattern.compile("`([A-Za-z][A-Za-z0-9]*)`");

    private TestingDocumentationRules() { }

    public static List<String> inspect(Map<String,String> documents) {
        var findings = new ArrayList<String>();
        for (String required : List.of("docs/testing/README.md", "docs/testing/Results.md"))
            if (!documents.containsKey(required)) findings.add("Restore " + required);
        if (documents.containsKey("docs/Testing.md")) findings.add("Remove the competing top-level strategy owner");
        for (String route : List.of("README.md", "docs/README.md")) {
            String target = route.equals("README.md") ? "docs/testing/README.md" : "testing/README.md";
            route(findings, documents, route, target);
        }
        String strategy = documents.getOrDefault("docs/testing/README.md", "");
        route(findings, documents, "docs/testing/README.md", "Results.md");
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

    private static void route(List<String> findings, Map<String,String> documents, String owner, String target) {
        var policy = new TechnologyOverviewRules.Route(target, null, "DOC-TESTING-OWNER", "Route " + owner + " to " + target,
                "Restore a visible local route outside examples, comments and disclosures.");
        TechnologyOverviewRules.routes(MarkdownSource.parse(documents.getOrDefault(owner, "")), List.of(policy))
                .forEach(check -> findings.add(check.observed()));
    }

    public static List<String> uiOperationProof(String strategy, Set<String> required) {
        var findings = new ArrayList<String>();
        var covered = new HashSet<String>();
        for (var table : MarkdownSource.parse(strategy).tables()) for (var row : table.rows()) {
            if (row.size() != 4) continue;
            var operations = CODE_NAME.matcher(row.getFirst()).results().map(match -> match.group(1)).filter(required::contains).toList();
            for (String operation : operations) if (!covered.add(operation)) findings.add("Remove the duplicate proof row for " + operation);
            if (!operations.isEmpty() && (!row.get(1).contains("/src/test/") || !row.get(2).contains("/atf-shop/src/test/")
                    || row.getLast().isBlank())) findings.add("Link the component and existing E2E source and name the owner for " + operations);
        }
        required.stream().filter(operation -> !covered.contains(operation)).sorted()
                .forEach(operation -> findings.add("Document " + operation + " in the UI proof matrix"));
        return findings.stream().map(finding -> "DOC-UI-PROOF: Repair hint: " + finding
                + ". Owner: docs/testing/README.md. Recheck: mvn -pl atf-governance -am verify.").toList();
    }
}
