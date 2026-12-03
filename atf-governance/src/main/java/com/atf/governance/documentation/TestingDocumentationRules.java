package com.atf.governance.documentation;

import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.profiled.TechnologyOverviewRules;
import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import com.atf.governance.ConsumerGovernancePolicy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    public static List<String> uiOperationProof(Path project, String strategy, Set<String> required) {
        Path root = project.toAbsolutePath().normalize();
        Path guide = root.resolve("docs/testing/README.md");
        var findings = new ArrayList<String>();
        var covered = new HashSet<String>();
        for (var table : MarkdownSource.parse(strategy).tables()) for (var row : table.rows()) {
            if (row.size() != 4) continue;
            String subject = row.getFirst();
            var operations = MarkdownCodeSpans.ranges(subject).stream()
                    .map(span -> subject.substring(span.contentStart(), span.contentEnd())).filter(required::contains).toList();
            for (String operation : operations) if (!covered.add(operation)) findings.add("Remove the duplicate proof row for " + operation);
            if (!operations.isEmpty() && (!sourceLink(row.get(1), root, guide, ConsumerGovernancePolicy.MODULES)
                    || !sourceLink(row.get(2), root, guide, List.of("atf-shop")) || row.getLast().isBlank()))
                findings.add("Link the component and existing E2E source and name the owner for " + operations);
        }
        required.stream().filter(operation -> !covered.contains(operation)).sorted()
                .forEach(operation -> findings.add("Document " + operation + " in the UI proof matrix"));
        return findings.stream().map(finding -> "DOC-UI-PROOF: Repair hint: " + finding
                + ". Owner: docs/testing/README.md. Recheck: mvn -pl atf-governance -am verify.").toList();
    }

    private static boolean sourceLink(String cell, Path root, Path guide, List<String> owners) {
        for (var link : DocumentationLocalLinks.destinations(List.of(cell), true)) {
            try {
                var target = DocumentationLinkTargets.resolve(root, guide, link.destination());
                if (target.isEmpty()) continue;
                Path relative = root.relativize(target.get().file());
                if (relative.getNameCount() > 4 && owners.contains(relative.getName(0).toString())
                        && relative.subpath(1, 4).equals(Path.of("src", "test", "java"))
                        && relative.getFileName().toString().endsWith(".java")) return true;
            } catch (IllegalArgumentException invalid) {
                // The shared document scan reports malformed destinations separately.
            }
        }
        return false;
    }
}
