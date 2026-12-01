package com.atf.reporting;

import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import org.jsoup.nodes.Element;

/** Checks original Tests-view values and checkpoint ownership, including nested browser API evidence. */
public final class ReportEvidenceReview {
    private ReportEvidenceReview() { }

    public static List<String> publishedContract(Path html) {
        var inspection = atf.reporting.artifact.ReportArtifactInspector.inspect(html);
        return inspection.isCompliant() ? List.of() : inspection.violations();
    }

    public static List<String> inspect(Path html, JsonNode audit) throws Exception {
        var view = org.jsoup.Jsoup.parse(Files.readString(html)).selectFirst("#test-view");
        if (view == null) return List.of("REPORT-OWNER: Repair hint: restore the original Tests view.");
        var findings = new ArrayList<String>();
        var groups = view.select(".atf-ui-assertions[data-atf-evidence-owner=ui], .atf-ui-assertions[data-atf-evidence-owner=api]");
        int index = 0;
        var expectedImages = new ArrayList<String>();
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            String image = event.path("screenshotSha256").asText(); if (!image.isBlank()) expectedImages.add(image);
            if (event.path("kind").asText().equals("FAILURE")) {
                if (index >= groups.size()) { findings.add("REPORT-FAILURE: Repair hint: preserve the original diagnostic group."); continue; }
                var group = groups.get(index++); var cells = group.select("table.helm-validation-table > tbody > tr > td");
                String type = event.path("failureType").asText(); type = type.substring(type.lastIndexOf('.') + 1);
                if (!checkpointOwns(group, "THEN " + event.path("title").asText()) || cells.size() != 4
                        || !cells.get(0).text().equals("Failure cause") || !cells.get(1).text().equals("no failure")
                        || !cells.get(2).text().contains(type) || !cells.get(3).text().equals("❌"))
                    findings.add("REPORT-FAILURE: Repair hint: preserve cause ownership and the rejected verdict.");
                continue;
            }
            if (!event.path("kind").asText().equals("VALIDATION")) continue;
            if (index >= groups.size()) { findings.add("REPORT-ROWS: Repair hint: restore every original UI/API comparison group."); break; }
            compare(groups.get(index++), event.path("comparisons"), "ui", event.path("title").asText(), findings);
            for (var exchange : event.path("exchanges")) {
                if (index >= groups.size()) { findings.add("REPORT-API: Repair hint: restore the original API validation group."); break; }
                compare(groups.get(index++), exchange.path("comparisons"), "api", event.path("title").asText(), findings);
            }
        }
        if (index != groups.size()) findings.add("REPORT-EXTRA: Repair hint: preserve exact source-to-HTML comparison cardinality.");
        var images = new ArrayList<String>();
        for (var image : view.select("a[data-atf-screenshot=base64]")) {
            String href = image.attr("href");
            if (!href.startsWith("data:image/png;base64,")) { findings.add("REPORT-PNG: Repair hint: retain the original inline PNG."); continue; }
            byte[] png = Base64.getDecoder().decode(href.substring("data:image/png;base64,".length()));
            images.add(java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(png)));
        }
        if (!images.equals(expectedImages)) findings.add("REPORT-PNG: Repair hint: match checkpoint screenshots in authored order, without borrowing another capture.");
        return List.copyOf(findings);
    }

    private static void compare(Element group, JsonNode expected, String owner, String title, List<String> findings) {
        if (!group.attr("data-atf-evidence-owner").equals(owner) || !checkpointOwns(group, "THEN " + title))
            findings.add("REPORT-OWNER: Repair hint: keep " + owner + " evidence under its authored checkpoint: " + title);
        var rows = group.select("table.helm-validation-table > tbody > tr");
        if (rows.size() != expected.size()) findings.add("REPORT-ROWS: Repair hint: preserve every authored comparison under " + title);
        for (int index = 0; index < Math.min(rows.size(), expected.size()); index++) {
            var cells = rows.get(index).select("td"); var source = expected.path(index);
            var wanted = List.of(preview(source.path("name").asText()), preview(source.path("expected").asText()),
                    preview(source.path("actual").asText()), source.path("passed").asBoolean() ? "✅" : "❌");
            if (!cells.stream().map(Element::text).toList().equals(wanted)) findings.add("REPORT-VALUES: Repair hint: restore source-authored expected/actual/verdict cells at " + title + " row " + index);
        }
    }

    private static boolean checkpointOwns(Element element, String title) {
        for (Element parent = element; parent != null; parent = parent.parent()) {
            if (!parent.hasClass("card")) continue;
            var header = parent.selectFirst("> .card-header .card-title > a.node > span");
            if (header != null && header.text().equals(title)) return true;
        }
        return false;
    }

    private static String preview(String text) {
        String normalized = text.replaceAll("\\s+", " ").strip();
        return normalized.length() > 240 ? normalized.substring(0, 239) + '…' : normalized;
    }
}
