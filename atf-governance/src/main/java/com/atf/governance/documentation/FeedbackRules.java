package com.atf.governance.documentation;

import com.atf.governance.BoundaryRules;
import com.atf.governance.MarkdownStructureRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** The feedback index contains active local work, never ratings or an execution archive. */
public final class FeedbackRules {
    private FeedbackRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String markdown) {
        String text = visible(markdown);
        var findings = new ArrayList<BoundaryRules.Finding>(); var seen = new HashSet<String>();
        if (Pattern.compile("https?://|ATF[-_ ]?J\\d+|ATF[_-]AI|Whist|main_mcp", Pattern.CASE_INSENSITIVE).matcher(markdown).find())
            add(findings, "FEEDBACK-LOCAL", path, "External project or remote reference",
                    "Keep only local owner links. Comparative research belongs outside the project, not in the active backlog.");
        if (Pattern.compile("(?im)^\\s*#{1,6}\\s+.*\\b(?:comparativ\\p{L}*|review|history|istoric\\p{L}*|completed|results|rezultate|accepted)\\b"
                + "|scorecard|1\\s*[–-]\\s*100|/\\s*100").matcher(text).find()
                || Pattern.compile("(?m)^\\s*(?:\\x60{3,}|~{3,})").matcher(markdown).find() || markdown.contains("<!--"))
            add(findings, "FEEDBACK-CONTENT", path, "Assessment, history or executable detail in the backlog",
                    "Remove ratings, comparisons, completed-work summaries and recipes. Stable rules belong in their owner guide.");
        int previous = 0, line = 0;
        for (String row : text.lines().toList()) {
            line++;
            if (!row.startsWith("|")) continue;
            if (row.matches("^\\|[\\s:|\\-]+$")) continue;
            if (row.matches("^\\|\\s*ID\\s*\\|\\s*(?:Priority|Prioritate)\\s*\\|\\s*(?:Owner|Responsabil)\\s*\\|.*")) continue;
            String[] cells = row.split("\\|", -1);
            if (cells.length != 6 || !cells[1].strip().matches("F-\\d{3}")) {
                add(findings, "FEEDBACK-SCHEMA", path, "Unexpected table row at line " + line,
                        "Use one active ToDo table: ID, P1/P2/P3 priority, linked local owner, and an observable closure criterion."); continue;
            }
            String id = cells[1].strip();
            if (!seen.add(id)) add(findings, "FEEDBACK-ID", path, id, "Keep each active identity once.");
            for (String cell : cells) if (Set.of("CLOSED", "DONE", "VERIFIED", "COMPLETED", "ÎNCHIS", "REZOLVAT", "FINALIZAT")
                    .contains(cell.strip().toUpperCase(java.util.Locale.ROOT)))
                add(findings, "FEEDBACK-ACTIVE", path, id, "Delete accepted work from the active index; Git already preserves history.");
            String priority = cells[2].strip();
            if (!priority.matches("P[123]")) add(findings, "FEEDBACK-PRIORITY", path, id, "Use categorical priority P1, P2 or P3, not a quality score.");
            else {
                int current = priority.charAt(1) - '0';
                if (current < previous) add(findings, "FEEDBACK-PRIORITY", path, id, "Order P1 before P2 before P3.");
                previous = current;
            }
            if (!cells[3].matches(".*\\[[^]]+\\]\\((?![A-Za-z][A-Za-z0-9+.-]*:|[/\\\\])[^)]+\\).*"))
                add(findings, "FEEDBACK-OWNER", path, id, "Link the module or local contract responsible for closing this ToDo.");
            if (cells[4].strip().length() < 25 || cells[4].strip().matches("(?i)^(?:done|closed|completed|implemented|verified|rezolvat|închis|finalizat)\\b.*"))
                add(findings, "FEEDBACK-ACCEPTANCE", path, id, "State pending work and the observable condition that removes this row.");
        }
        boolean empty = text.contains("No active findings.") || text.contains("Nu există constatări active.");
        if (seen.isEmpty() != empty) add(findings, "FEEDBACK-INDEX", path, "Missing or contradictory active state",
                "Keep pending ToDos, or a reviewed empty-state sentence when none remain; do not retain closed rows.");
        return List.copyOf(findings);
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
