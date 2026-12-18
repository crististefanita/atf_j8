package com.atf.reporting;

import atf.reporting.configuration.ReportingSettings;
import atf.reporting.markup.ExtentReportNodeSupport;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import org.jsoup.nodes.Element;

/** Checks original Tests-view values and checkpoint ownership, including nested browser API evidence. */
public final class ReportEvidenceReview {
    private static final String COMPARISONS = ".atf-ui-assertions[data-atf-evidence-owner=ui], .atf-ui-assertions[data-atf-evidence-owner=api]";
    private static final String SIGNATURES = ".network-signature-list";
    private static final String SCREENSHOTS = "a[data-atf-screenshot=base64]";
    private static final String INLINE_PNG = "data:image/png;base64,";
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
        var indexed = indexScenarios(view, findings);
        var owned = indexed.values().stream().flatMap(java.util.Collection::stream).toList();
        reviewScenarios(audit.path("cases"), indexed, findings);
        if (!ownsAllEvidence(view, owned)) {
            findings.add("REPORT-CASE: Repair hint: keep comparisons, screenshots and network summaries inside their original scenario.");
        }
        return List.copyOf(findings);
    }

    private record ScenarioKey(String testClass, String title) {
        ScenarioKey {
            testClass = normalized(testClass);
            title = normalized(title);
        }
    }

    private static Map<ScenarioKey, ArrayDeque<Element>> indexScenarios(Element view, List<String> findings) {
        var indexed = new HashMap<ScenarioKey, ArrayDeque<Element>>();
        // The browser clones an original test-contents node into the visible detail pane.
        for (var item : view.select(".test-list > .test-list-wrapper > .test-list-item > .test-item")) {
            var name = item.selectFirst("> .test-detail > .name");
            var contents = item.selectFirst("> .test-contents");
            var heading = contents == null ? null : contents.selectFirst("> .detail-head .info > h5");
            if (name == null || heading == null || name.text().isBlank() || !name.text().equals(heading.text())) {
                findings.add("REPORT-CASE: Repair hint: preserve the matching rendered class list and detail heading.");
                continue;
            }
            indexClass(indexed, name.text(), contents, findings);
        }
        return indexed;
    }

    private static void indexClass(Map<ScenarioKey, ArrayDeque<Element>> indexed, String testClass,
                                   Element contents, List<String> findings) {
        var scenarios = contents.select("> .mt-4 > .accordion > .card");
        if (scenarios.isEmpty()) findings.add("REPORT-CASE: Repair hint: preserve every original rendered scenario under its class.");
        for (var scenario : scenarios) {
            var title = scenario.selectFirst("> .card-header .card-title > a.node > span");
            if (title == null || title.text().isBlank()) {
                findings.add("REPORT-CASE: Repair hint: preserve the original scenario title under its rendered class.");
                continue;
            }
            var key = new ScenarioKey(testClass, title.text());
            indexed.computeIfAbsent(key, ignored -> new ArrayDeque<>()).add(scenario);
        }
    }

    private static void reviewScenarios(JsonNode cases, Map<ScenarioKey, ArrayDeque<Element>> indexed,
                                        List<String> findings) throws Exception {
        if (!cases.isArray() || cases.isEmpty()) {
            findings.add("REPORT-CASE: Repair hint: retain the original source-authored scenario inventory.");
        }
        var ownedDigests = new HashSet<String>();
        for (var test : cases) {
            if (!test.path("testClass").isTextual() || !test.path("title").isTextual()) {
                findings.add("REPORT-CASE: Repair hint: retain the source-authored class and scenario title.");
                continue;
            }
            String testClass = test.path("testClass").asText();
            String title = test.path("title").asText();
            var matches = indexed.get(new ScenarioKey(testClass, title));
            if (matches == null || matches.isEmpty()) {
                findings.add("REPORT-CASE: Repair hint: restore the rendered scenario for " + testClass + " / " + title + '.');
                continue;
            }
            for (String finding : inspectCase(matches.removeFirst(), test, ownedDigests)) {
                findings.add(finding + " Case: " + testClass + " / " + title + '.');
            }
        }
        if (indexed.values().stream().anyMatch(matches -> !matches.isEmpty())) {
            findings.add("REPORT-CASE: Repair hint: retain exactly the original rendered scenarios, including repeated invocations.");
        }
    }

    private static boolean ownsAllEvidence(Element view, List<Element> scenarios) {
        for (String selector : List.of(COMPARISONS, SCREENSHOTS, SIGNATURES)) {
            int owned = scenarios.stream().mapToInt(scenario -> scenario.select(selector).size()).sum();
            if (owned != view.select(selector).size()) return false;
        }
        return true;
    }

    private static List<String> inspectCase(Element scenario, JsonNode test, Set<String> ownedDigests) throws Exception {
        var findings = new ArrayList<String>();
        var groups = scenario.select(COMPARISONS);
        boolean hasNetworkProjection = test.has("networkInspectors");
        int used = inspectCheckpoints(test.path("events"), groups, hasNetworkProjection, findings);
        if (hasNetworkProjection) inspectNetwork(scenario, test, findings);
        if (used != groups.size()) {
            findings.add("REPORT-EXTRA: Repair hint: preserve exact source-to-HTML comparison cardinality.");
        }
        inspectScreenshots(scenario, test.path("events"), ownedDigests, findings);
        return List.copyOf(findings);
    }

    private static int inspectCheckpoints(JsonNode events, List<Element> groups, boolean hasNetworkProjection,
                                          List<String> findings) {
        int index = 0;
        for (var event : events) {
            String kind = event.path("kind").asText();
            if (kind.equals("FAILURE")) {
                index = inspectFailure(groups, index, event, hasNetworkProjection, findings);
            } else if (kind.equals("VALIDATION")) {
                if (index >= groups.size()) {
                    findings.add("REPORT-ROWS: Repair hint: restore every original UI/API comparison group.");
                    break;
                }
                compare(groups.get(index++), event.path("comparisons"), "ui", event.path("title").asText(), findings);
                index = compareExchanges(groups, index, event, findings);
            }
        }
        return index;
    }

    private static int inspectFailure(List<Element> groups, int index, JsonNode event,
                                      boolean hasNetworkProjection, List<String> findings) {
        if (index >= groups.size()) {
            findings.add("REPORT-FAILURE: Repair hint: preserve the original diagnostic group.");
            return index;
        }
        var group = groups.get(index++);
        String type = event.path("failureType").asText();
        String title = event.path("title").asText();
        boolean correlated = hasNetworkProjection && !event.path("exchanges").isEmpty();
        if (event.path("comparisons") instanceof ArrayNode rows && (!rows.isEmpty() || correlated)) {
            var diagnostics = rows.deepCopy();
            diagnostics.addObject().put("name", "Failure cause").put("expected", "no failure").put("actual", type).put("passed", false);
            compare(group, diagnostics, "ui", title, findings);
            return correlated ? compareExchanges(groups, index, event, findings) : index;
        }
        var cells = group.select("table.helm-validation-table > tbody > tr > td");
        String shortType = type.substring(type.lastIndexOf('.') + 1);
        if (!checkpointOwns(group, "THEN " + title) || cells.size() != 4
                || !cells.get(0).text().equals("Failure cause") || !cells.get(1).text().equals("no failure")
                || !cells.get(2).text().contains(shortType) || !cells.get(3).text().equals("❌")) {
            findings.add("REPORT-FAILURE: Repair hint: preserve cause ownership and the rejected verdict.");
        }
        return index;
    }

    private static void inspectScreenshots(Element scenario, JsonNode events, Set<String> ownedDigests,
                                           List<String> findings)
            throws java.security.NoSuchAlgorithmException {
        var expectedImages = new ArrayList<String>();
        // Extent attaches each PNG at its first authored checkpoint in the run.
        for (var event : events) {
            String image = event.path("screenshotSha256").asText();
            if (!image.isBlank() && ownedDigests.add(image)) expectedImages.add(image);
        }
        var images = new ArrayList<String>();
        for (var image : scenario.select(SCREENSHOTS)) {
            String href = image.attr("href");
            if (!href.startsWith(INLINE_PNG)) {
                findings.add("REPORT-PNG: Repair hint: retain the original inline PNG.");
                continue;
            }
            byte[] png = Base64.getDecoder().decode(href.substring(INLINE_PNG.length()));
            images.add(java.util.HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(png)));
        }
        if (!images.equals(expectedImages)) findings.add("REPORT-PNG: Repair hint: match checkpoint screenshots in authored order, without borrowing another capture.");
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
