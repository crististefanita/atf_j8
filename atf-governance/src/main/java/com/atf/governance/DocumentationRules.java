package com.atf.governance;

import atf.governance.documentation.DocumentationGovernanceSupport;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.profiled.DiagramSupportRules;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownSource;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Native adapter: shared mechanics execute against explicitly owned local documentation policy. */
public final class DocumentationRules {
    private static final Pattern PRESENTATION = Pattern.compile("(?i)<(?:font|style|div|span|h[1-6])\\b|<[^>]*\\bstyle\\s*=");
    private static final Pattern MAVEN = Pattern.compile(
            "^\\s*(?:(?:PS[^>]*>|\\$|>)\\s*)?(?:&\\s*)?(?:\\.?(?:/|\\\\))?mvnw?(?:\\.cmd|\\.bat)?(?:\\s|$)", Pattern.CASE_INSENSITIVE);
    private DocumentationRules() { }

    public static List<CanonicalFiles.Entry> maintainedInventory(Path root) throws IOException {
        return CanonicalFiles.inventory(root, GovernanceProfiles.DOCUMENT_EXCLUSIONS).stream()
                .filter(entry -> entry.escaped() || !entry.directory() && entry.relative().endsWith(".md"))
                .toList();
    }

    public static List<BoundaryRules.Finding> inspect(Path root, String relative, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var document = MarkdownSource.parse(text);
        append(findings, relative, MarkdownChecks.typedFences(document));
        append(findings, relative, MarkdownChecks.disclosures(document));
        append(findings, relative, MarkdownChecks.tables(document));
        append(findings, relative, MarkdownChecks.presentation(document, PRESENTATION));
        append(findings, relative, MarkdownChecks.prose(document, ConsumerGovernancePolicy.PROSE_CHARACTERS));
        append(findings, relative, MarkdownChecks.collapsedCommands(document, MAVEN,
                Set.of("mermaid", "java", "javascript", "json", "xml")));
        var links = new ArrayList<DocumentationGovernanceSupport.Violation>();
        DocumentationLocalLinks.validate(root.resolve(relative), root, document.visibleLines(), GovernanceProfiles.DOCUMENT_LINKS, links);
        for (var link : links) findings.add(new BoundaryRules.Finding(
                link.code().equals("DOC-README-ANCHOR") ? "DOC-ANCHOR" : "DOC-LINK", relative,
                "line " + link.line() + ": " + link.finding(), link.fix()));
        append(findings, relative, DiagramSupportRules.inspect(document, GovernanceProfiles.FLOW, GovernanceProfiles.SUPPORT));
        return List.copyOf(findings);
    }

    private static void append(List<BoundaryRules.Finding> findings, String path, List<MarkdownChecks.Check> checks) {
        for (var check : checks) findings.add(new BoundaryRules.Finding(check.code(), path,
                "line " + check.line() + ": " + check.observed(), check.hint()
                        + " Owner: " + path + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + "."));
    }

}
