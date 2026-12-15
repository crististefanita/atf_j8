package com.atf.reporting;

import atf.reporting.configuration.ReportingSettings;
import atf.reporting.markup.ExtentReportNodeSupport;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.regex.Pattern;
import org.jsoup.nodes.Element;

/** Checks original Tests-view values and checkpoint ownership, including nested browser API evidence. */
public final class ReportEvidenceReview {
    private static final String COMPARISONS = ".atf-ui-assertions[data-atf-evidence-owner=ui], .atf-ui-assertions[data-atf-evidence-owner=api]";
    private static final String SIGNATURES = ".network-signature-list";
    private static final Pattern HTTP_STATUS = Pattern.compile("\\b[1-5][0-9]{2}\\b");

    private ReportEvidenceReview() { }

    public static List<String> publishedContract(Path html) {
        var inspection = atf.reporting.artifact.ReportArtifactInspector.inspect(html);
        return inspection.isCompliant() ? List.of() : inspection.violations();
    }

    public static List<String> inspect(Path html, JsonNode audit) throws Exception {
        var view = org.jsoup.Jsoup.parse(Files.readString(html)).selectFirst("#test-view");
        if (view == null) return List.of("REPORT-OWNER: Repair hint: restore the original Tests view.");
        var findings = new ArrayList<String>();
        var rendered = new java.util.HashMap<String,java.util.ArrayDeque<Element>>();
        int ownedGroups = 0;
        int ownedImages = 0;
        int ownedSignatures = 0;
        // The original artifact stores each class here; the browser clones its test-contents into test-content-detail.
        for (var item : view.select(".test-list > .test-list-wrapper > .test-list-item > .test-item")) {
            var name = item.selectFirst("> .test-detail > .name");
            var contents = item.selectFirst("> .test-contents");
            var heading = contents == null ? null : contents.selectFirst("> .detail-head .info > h5");
            if (name == null || heading == null || name.text().isBlank() || !name.text().equals(heading.text())) {
                findings.add("REPORT-CASE: Repair hint: preserve the matching rendered class list and detail heading.");
                continue;
            }
            var scenarios = contents.select("> .mt-4 > .accordion > .card");
            if (scenarios.isEmpty()) findings.add("REPORT-CASE: Repair hint: preserve every original rendered scenario under its class.");
            for (var scenario : scenarios) {
                var title = scenario.selectFirst("> .card-header .card-title > a.node > span");
                if (title == null || title.text().isBlank()) {
                    findings.add("REPORT-CASE: Repair hint: preserve the original scenario title under its rendered class.");
                    continue;
                }
                rendered.computeIfAbsent(caseKey(name.text(), title.text()), key -> new java.util.ArrayDeque<>()).add(scenario);
                ownedGroups += scenario.select(COMPARISONS).size();
                ownedImages += scenario.select("a[data-atf-screenshot=base64]").size();
                ownedSignatures += scenario.select(SIGNATURES).size();
            }
        }
        if (!audit.path("cases").isArray() || audit.path("cases").isEmpty())
            findings.add("REPORT-CASE: Repair hint: retain the original source-authored scenario inventory.");
        for (var test : audit.path("cases")) {
            if (!test.path("testClass").isTextual() || !test.path("title").isTextual()) {
                findings.add("REPORT-CASE: Repair hint: retain the source-authored class and scenario title.");
                continue;
            }
            String key = caseKey(test.path("testClass").asText(), test.path("title").asText());
            var matches = rendered.get(key);
            if (matches == null || matches.isEmpty()) {
                findings.add("REPORT-CASE: Repair hint: restore the rendered scenario for " + test.path("testClass").asText() + " / " + test.path("title").asText() + '.');
                continue;
            }
            for (String finding : inspectCase(matches.removeFirst(), test))
                findings.add(finding + " Case: " + test.path("testClass").asText() + " / " + test.path("title").asText() + '.');
        }
        if (rendered.values().stream().anyMatch(matches -> !matches.isEmpty()))
            findings.add("REPORT-CASE: Repair hint: retain exactly the original rendered scenarios, including repeated invocations.");
        if (ownedGroups != view.select(COMPARISONS).size()
                || ownedImages != view.select("a[data-atf-screenshot=base64]").size()
                || ownedSignatures != view.select(SIGNATURES).size()) {
            findings.add("REPORT-CASE: Repair hint: keep comparisons, screenshots and network summaries inside their original scenario.");
        }
        return List.copyOf(findings);
    }

    private static String caseKey(String testClass, String title) {
        return testClass.replaceAll("\\s+", " ").strip() + '\0' + title.replaceAll("\\s+", " ").strip();
    }

    private static List<String> inspectCase(Element scenario, JsonNode test) throws Exception {
        var findings = new ArrayList<String>();
        var groups = scenario.select(COMPARISONS);
        boolean hasNetworkProjection = test.has("networkInspectors");
        int index = 0;
        var expectedImages = new ArrayList<String>();
        for (var event : test.path("events")) {
            String image = event.path("screenshotSha256").asText(); if (!image.isBlank()) expectedImages.add(image);
            if (event.path("kind").asText().equals("FAILURE")) {
                if (index >= groups.size()) { findings.add("REPORT-FAILURE: Repair hint: preserve the original diagnostic group."); continue; }
                var group = groups.get(index++);
                String type = event.path("failureType").asText();
                boolean correlatedFailure = hasNetworkProjection && !event.path("exchanges").isEmpty();
                if (event.path("comparisons") instanceof com.fasterxml.jackson.databind.node.ArrayNode rows
                        && (!rows.isEmpty() || correlatedFailure)) {
                    var diagnostics = rows.deepCopy();
                    diagnostics.addObject().put("name", "Failure cause").put("expected", "no failure").put("actual", type).put("passed", false);
                    compare(group, diagnostics, "ui", event.path("title").asText(), findings);
                    if (correlatedFailure) {
                        index = compareExchanges(groups, index, event, findings);
                    }
                    continue;
                }
                var cells = group.select("table.helm-validation-table > tbody > tr > td");
                type = type.substring(type.lastIndexOf('.') + 1);
                if (!checkpointOwns(group, "THEN " + event.path("title").asText()) || cells.size() != 4
                        || !cells.get(0).text().equals("Failure cause") || !cells.get(1).text().equals("no failure")
                        || !cells.get(2).text().contains(type) || !cells.get(3).text().equals("❌"))
                    findings.add("REPORT-FAILURE: Repair hint: preserve cause ownership and the rejected verdict.");
                continue;
            }
            if (!event.path("kind").asText().equals("VALIDATION")) continue;
            if (index >= groups.size()) { findings.add("REPORT-ROWS: Repair hint: restore every original UI/API comparison group."); break; }
            compare(groups.get(index++), event.path("comparisons"), "ui", event.path("title").asText(), findings);
            index = compareExchanges(groups, index, event, findings);
        }
        if (hasNetworkProjection) {
            inspectNetwork(scenario, test, findings);
        }
        if (index != groups.size()) findings.add("REPORT-EXTRA: Repair hint: preserve exact source-to-HTML comparison cardinality.");
        var images = new ArrayList<String>();
        for (var image : scenario.select("a[data-atf-screenshot=base64]")) {
            String href = image.attr("href");
            if (!href.startsWith("data:image/png;base64,")) { findings.add("REPORT-PNG: Repair hint: retain the original inline PNG."); continue; }
            byte[] png = Base64.getDecoder().decode(href.substring("data:image/png;base64,".length()));
            images.add(java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(png)));
        }
        if (!images.equals(expectedImages)) findings.add("REPORT-PNG: Repair hint: match checkpoint screenshots in authored order, without borrowing another capture.");
        return List.copyOf(findings);
    }

    private static int compareExchanges(List<Element> groups, int index, JsonNode event, List<String> findings) {
        for (var exchange : event.path("exchanges")) {
            if (index >= groups.size()) {
                findings.add("REPORT-API: Repair hint: restore the original API validation group.");
                break;
            }
            compare(groups.get(index++), exchange.path("comparisons"), "api", event.path("title").asText(), findings);
        }
        return index;
    }

    private static void inspectNetwork(Element scenario, JsonNode test, List<String> findings) {
        var observed = new LinkedHashMap<String, LinkedHashSet<Long>>();
        for (var event : test.path("events")) {
            for (var exchange : event.path("exchanges")) {
                observed.computeIfAbsent(event.path("phase").asText(), ignored -> new LinkedHashSet<>())
                        .add(exchange.path("exchange").path("sequence").asLong());
            }
        }
        var sizes = observed.values().stream().map(LinkedHashSet::size).toList();
        var declared = test.path("networkInspectors");
        var rendered = scenario.select(SIGNATURES);
        if (!declared.isArray() || declared.size() != sizes.size() || rendered.size() != sizes.size()) {
            findings.add("REPORT-NETWORK: Repair hint: retain one network summary per phase with observed exchanges.");
            return;
        }
        for (int index = 0; index < declared.size(); index++) {
            var summary = declared.path(index);
            var group = rendered.get(index);
            var cards = group.select(".network-signature-card");
            var signatures = summary.path("signatures");
            if (summary.path("exchanges").asInt() != sizes.get(index) || !signatures.isArray()
                    || !checkpointOwns(group, ReportNetworkProjection.TITLE)
                    || !checkpointOwns(group, "Network aggregate · " + sizes.get(index) + " exchanges")
                    || cards.size() != signatures.size() || !matchSignatures(cards, signatures)) {
                findings.add("REPORT-NETWORK: Repair hint: reconcile unique request signatures with the observed exchanges.");
            }
        }
    }

    private static boolean matchSignatures(List<Element> cards, JsonNode signatures) {
        for (int index = 0; index < cards.size(); index++) {
            var card = cards.get(index);
            var signature = signatures.path(index);
            var statuses = new ArrayList<Integer>();
            signature.path("statuses").forEach(status -> statuses.add(status.asInt()));
            var renderedStatuses = HTTP_STATUS.matcher(card.select(".network-signature-status").text()).results()
                    .map(result -> Integer.valueOf(result.group())).toList();
            if (!card.select(".network-signature-method").text().equals(signature.path("method").asText())
                    || !card.select(".network-signature-route").text().equals(signature.path("route").asText())
                    || !card.select(".network-signature-count").text().equals("Count " + signature.path("count").asInt())
                    || !renderedStatuses.equals(statuses)) {
                return false;
            }
        }
        return true;
    }

    private static void compare(Element group, JsonNode expected, String owner, String title, List<String> findings) {
        if (!group.attr("data-atf-evidence-owner").equals(owner) || !checkpointOwns(group, "THEN " + title))
            findings.add("REPORT-OWNER: Repair hint: keep " + owner + " evidence under its authored checkpoint: " + title);
        var rows = group.select("table.helm-validation-table > tbody > tr");
        if (rows.size() != expected.size()) findings.add("REPORT-ROWS: Repair hint: preserve every authored comparison under " + title);
        boolean fullValues = owner.equals("ui");
        for (int index = 0; index < Math.min(rows.size(), expected.size()); index++) {
            var cells = rows.get(index).children();
            var source = expected.path(index);
            String verdict = source.path("passed").asBoolean() ? "✅" : "❌";
            if (cells.size() != 4 || !cells.get(0).text().equals(normalized(source.path("name").asText()))
                    || !matchesValue(cells.get(1), source.path("expected").asText(), fullValues)
                    || !matchesValue(cells.get(2), source.path("actual").asText(), fullValues)
                    || !cells.get(3).text().equals(verdict)) {
                findings.add("REPORT-VALUES: Repair hint: restore source-authored expected/actual/verdict cells at "
                        + title + " row " + index);
            }
        }
    }

    private static boolean matchesValue(Element cell, String source, boolean fullValue) {
        String preview = ExtentReportNodeSupport.display(source, ReportingSettings.defaults());
        var disclosure = cell.selectFirst("> details.atf-ui-value");
        if (!fullValue || source.equals(preview)) return disclosure == null && cell.text().equals(normalized(preview));
        if (disclosure == null || disclosure.hasAttr("open") || cell.childrenSize() != 1) return false;
        var summary = disclosure.selectFirst("> summary");
        var body = disclosure.selectFirst("> .body > pre.atf-observation-body");
        return summary != null && body != null && summary.text().equals(normalized(preview)) && body.wholeText().equals(source);
    }

    private static boolean checkpointOwns(Element element, String title) {
        for (Element parent = element; parent != null; parent = parent.parent()) {
            if (!parent.hasClass("card")) continue;
            var header = parent.selectFirst("> .card-header .card-title > a.node > span");
            if (header != null && header.text().equals(title)) return true;
        }
        return false;
    }

    private static String normalized(String text) { return text.replaceAll("\\s+", " ").strip(); }
}
