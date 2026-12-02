package com.atf.governance;

import atf.governance.markdown.MarkdownSource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import com.atf.governance.documentation.EditionParityRules;

/** Audits paired document structure without treating heuristics as complete translation proof. */
public final class TranslationRules {
    private TranslationRules() { }

    public static void main(String[] roots) throws Exception {
        if (roots.length != 2) throw new IllegalArgumentException("Use TranslationRules <English project root> <Romanian project root>");
        var enRoot = java.nio.file.Path.of(roots[0]).toAbsolutePath().normalize();
        var roRoot = java.nio.file.Path.of(roots[1]).toAbsolutePath().normalize();
        var english = documents(enRoot); var romanian = documents(roRoot);
        var findings = new ArrayList<>(inspect(english, romanian));
        english.forEach((path, text) -> findings.addAll(DocumentationRules.inspect(enRoot, path, text)));
        romanian.forEach((path, text) -> findings.addAll(DocumentationRules.inspect(roRoot, path, text)));
        findings.addAll(TechnologyRules.inspect(english.getOrDefault("README.md", ""), TechnologyRules.selected(enRoot)));
        findings.addAll(TechnologyRules.inspect(romanian.getOrDefault("README.md", ""), TechnologyRules.selected(roRoot)));
        if (!findings.isEmpty()) throw new IllegalStateException(findings.toString());
        System.out.println("PASSED: paired paths, Romanian narrative, commands, links, diagrams and reading structure");
    }

    private static Map<String,String> documents(java.nio.file.Path input) throws Exception {
        var root = input.toAbsolutePath().normalize(); var values = new java.util.TreeMap<String,String>();
        try (var files = java.nio.file.Files.walk(root)) {
            for (var file : files.filter(java.nio.file.Files::isRegularFile).filter(path -> path.toString().endsWith(".md")).toList()) {
                var relative = root.relativize(file);
                if (java.util.stream.StreamSupport.stream(relative.spliterator(), false)
                        .anyMatch(part -> List.of(".git", "target", "current", "runs").contains(part.toString()))) continue;
                values.put(relative.toString().replace('\\', '/'), java.nio.file.Files.readString(file));
            }
        }
        return values;
    }

    public static List<BoundaryRules.Finding> inspect(Map<String,String> english, Map<String,String> romanian) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        if (!english.keySet().equals(romanian.keySet())) findings.add(new BoundaryRules.Finding("DOC-PAIR", "documents", "Different path inventories",
                "Translate every maintained Markdown document at the same relative path; keep generated evidence separate."));
        for (var entry : english.entrySet()) {
            String path = entry.getKey(), en = entry.getValue(), ro = romanian.get(path);
            if (ro == null) continue;
            findings.addAll(EditionParityRules.inspect(path, en, ro));
            String narrative = String.join("\n", MarkdownSource.parse(ro).visibleLines());
            if (en.equals(ro) || !Pattern.compile("[ăâîșțĂÂÎȘȚ]").matcher(narrative).find())
                findings.add(new BoundaryRules.Finding("DOC-TRANSLATION", path, "Missing Romanian narrative",
                        "Translate the prose, not commands or public identifiers. Review the full meaning against live source; character detection alone is bounded."));
            for (String paragraph : String.join("\n", MarkdownSource.parse(en).visibleLines()).split("\\R\\s*\\R")) {
                String plain = paragraph.strip();
                if (plain.length() < 120 || plain.startsWith("#") || plain.startsWith("|") || plain.startsWith("<") || plain.startsWith("mvn ")) continue;
                String normalized = plain.replaceAll("\\s+", " ");
                if (narrative.replaceAll("\\s+", " ").contains(normalized))
                    findings.add(new BoundaryRules.Finding("DOC-TRANSLATION", path, "An English prose block remains unchanged",
                            "Translate the complete explanation, including paragraphs inside operational disclosures. Preserve only public identifiers and executable material verbatim."));
            }
            for (String expression : List.of("(?m)^```[^\\n]*", "(?m)^mvn .+", "\\]\\(([^)]+)\\)")) {
                if (!matches(en, expression).equals(matches(ro, expression))) findings.add(new BoundaryRules.Finding("DOC-PAIR", path,
                        "Commands, fence languages or relative targets differ", "Preserve executable commands and link targets 1:1 while translating their explanation."));
            }
        }
        return List.copyOf(findings);
    }

    private static List<String> matches(String text, String expression) {
        var matcher = Pattern.compile(expression).matcher(text); var values = new ArrayList<String>();
        while (matcher.find()) values.add(matcher.groupCount() == 0 ? matcher.group() : matcher.group(1));
        return values;
    }
}
