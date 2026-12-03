package com.atf.governance;

import atf.governance.documentation.profiled.EditionLanguageRules;
import atf.governance.evidence.CanonicalFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Project document scope and native diagnostics adapt the shared edition engines. */
public final class TranslationRules {
    private TranslationRules() { }

    public static void main(String[] roots) throws Exception {
        if (roots.length != 2) throw new IllegalArgumentException("Use TranslationRules <English project root> <Romanian project root>");
        var enRoot = Path.of(roots[0]).toAbsolutePath().normalize(); var roRoot = Path.of(roots[1]).toAbsolutePath().normalize();
        var english = documents(enRoot); var romanian = documents(roRoot);
        var findings = new ArrayList<>(inspect(english, romanian));
        english.forEach((path, text) -> findings.addAll(DocumentationRules.inspect(enRoot, path, text)));
        romanian.forEach((path, text) -> findings.addAll(DocumentationRules.inspect(roRoot, path, text)));
        findings.addAll(TechnologyRules.inspect(english.getOrDefault("README.md", ""), TechnologyRules.selected(enRoot)));
        findings.addAll(TechnologyRules.inspect(romanian.getOrDefault("README.md", ""), TechnologyRules.selected(roRoot)));
        if (!findings.isEmpty()) throw new IllegalStateException(findings.toString());
        System.out.println("PASSED: paired paths, Romanian narrative, commands, links, diagrams and reading structure");
    }

    private static Map<String,String> documents(Path root) throws Exception {
        var documents = new java.util.TreeMap<String,String>();
        for (var entry : CanonicalFiles.inventory(root, GovernanceProfiles.DOCUMENT_EXCLUSIONS)) {
            if (entry.escaped()) throw new IllegalArgumentException("DOC-SCOPE: maintained documents cannot escape their project owner");
            if (!entry.directory() && entry.relative().endsWith(".md")) documents.put(entry.relative(), Files.readString(entry.path()));
        }
        if (documents.isEmpty()) throw new IllegalArgumentException("DOC-INVENTORY-EMPTY: declare maintained edition documents");
        return Map.copyOf(documents);
    }

    public static List<BoundaryRules.Finding> inspect(Map<String,String> english, Map<String,String> romanian) {
        return EditionLanguageRules.inspect(english, romanian, GovernanceProfiles.LANGUAGE).stream().map(finding ->
                new BoundaryRules.Finding(finding.check().code(), finding.path(),
                        finding.check().observed().equals("Source-language prose remains unchanged")
                                ? "An English prose block remains unchanged" : finding.check().observed(),
                        finding.check().hint())).toList();
    }
}
