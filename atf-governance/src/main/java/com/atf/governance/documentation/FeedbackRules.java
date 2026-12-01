package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import com.atf.governance.MarkdownStructureRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Checks record integrity and rating provenance, not whether a human rating is deserved. */
public final class FeedbackRules {
    private FeedbackRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String markdown) {
        String text = visible(markdown);
        var findings = new ArrayList<BoundaryRules.Finding>(); var seen = new HashSet<String>();
        int line = 0;
        for (String row : text.lines().toList()) {
            line++;
            if (!row.matches("^\\|\\s*F-\\d{3}\\s*\\|.*")) continue;
            String[] cells = row.split("\\|", -1); String id = cells[1].strip();
            if (!seen.add(id)) add(findings, "FEEDBACK-ID", path, id + " repeats at line " + line,
                    "Keep each finding once; link its accepted history rather than duplicating an active identity.");
            if (cells.length != 6 || cells[2].isBlank() || cells[4].isBlank()) {
                add(findings, "FEEDBACK-SCHEMA", path, id, "Keep four columns: ID, finding, state and observable acceptance."); continue;
            }
            String state = cells[3].strip().toUpperCase(java.util.Locale.ROOT);
            boolean closed = Set.of("CLOSED", "ÎNCHIS").contains(state);
            if (!closed && !Set.of("IN PROGRESS", "ÎN LUCRU", "OPEN", "DESCHIS", "OPEN — PRODUCER", "DESCHIS — PRODUCĂTOR").contains(state))
                add(findings, "FEEDBACK-STATE", path, id + ": " + state, "Use an explicit current state; close only after observable acceptance.");
            if (!closed && !Pattern.compile("\\[[^]]+\\]\\([^)]+\\)").matcher(cells[4]).find())
                add(findings, "FEEDBACK-OWNER", path, id, "Link the active acceptance to its responsible module or producer contract; an unowned TODO is not actionable.");
        }
        if (seen.isEmpty() && !text.contains("No active findings.") && !text.contains("Nu există constatări active."))
            add(findings, "FEEDBACK-INDEX", path, "No finding register or reviewed empty state",
                    "Retain actionable records or explicitly state that review found no active findings.");
        scores(path, text, findings);
        return List.copyOf(findings);
    }

    private static void scores(String path, String text, List<BoundaryRules.Finding> findings) {
        String anchor = "<a id=\"comparison-scorecard\"></a>";
        int start = text.indexOf(anchor); if (start < 0) return;
        String section = text.substring(start + anchor.length());
        int end = section.indexOf("\n## "); if (end >= 0) section = section.substring(0, end);
        int rows = 0; var axes = new HashSet<String>();
        for (String row : section.lines().filter(line -> line.startsWith("|")).toList()) {
            String[] cells = row.split("\\|", -1);
            if (cells.length > 1 && (cells[1].strip().matches("[-: ]+") || Set.of("Axis", "Axă").contains(cells[1].strip()))) continue;
            rows++;
            boolean valid = cells.length == 7 && axes.add(cells[1].strip());
            for (int index = 2; valid && index < 6; index++) {
                String value = cells[index].strip();
                valid = value.matches("[0-9]{1,3}") && Integer.parseInt(value) >= 1 && Integer.parseInt(value) <= 100;
            }
            if (!valid) add(findings, "FEEDBACK-SCORE", path, row, "Keep one axis and four integer ratings of 1–100; separate missing evidence from a score.");
        }
        if (rows == 0) add(findings, "FEEDBACK-SCORE", path, "Empty comparative scorecard", "Retain the assessed axes or remove the retired comparison as a whole.");
        String baselineAnchor = "<a id=\"comparison-baselines\"></a>";
        int baselines = text.indexOf(baselineAnchor);
        String sources = baselines < 0 || baselines > start ? "" : text.substring(baselines, start);
        var references = Pattern.compile("(https://github\\.com/[^/\\s]+/[^/\\s]+)/(?:blob|tree)/[a-f0-9]{40}(?:/|[)])").matcher(sources);
        var pinned = new HashSet<String>(); while (references.find()) pinned.add(references.group(1));
        if (pinned.size() < 3) add(findings, "FEEDBACK-BASELINE", path, "Comparative references are not pinned",
                "Link the three inspected reference revisions with full commit IDs; disclose dirty worktrees and static-review limits.");
    }

    private static String visible(String markdown) {
        var reader = new MarkdownStructureRules(); var result = new StringBuilder(); String fence = null;
        for (String raw : markdown.lines().toList()) {
            String line = fence == null ? reader.visible(raw) : raw;
            if (fence != null) {
                if (line.strip().matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) fence = null;
            } else {
                var marker = Pattern.compile("^ {0,3}(`{3,}|~{3,}).*$").matcher(line);
                if (marker.matches()) fence = marker.group(1); else result.append(line).append('\n');
            }
        }
        return result.toString();
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(rule, path, observed, hint));
    }
}
