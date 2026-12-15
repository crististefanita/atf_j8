package com.atf.governance.review.receipts;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.reports.NativeTestDocument.Property;
import atf.governance.reports.NativeTestReports;
import atf.governance.reports.NativeXmlReports;
import com.atf.api.JsonEvidence;
import com.atf.governance.review.contract.EngineParity;
import com.atf.governance.review.contract.ParityPolicy;
import com.fasterxml.jackson.databind.JsonNode;
import com.atf.reporting.ReportEvidenceReview;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Admits one existing selection by reconciling its original receipt, Surefire result and Extent report. */
public final class ReportRunReview {
    private static final String NATIVE = "junit.xml";
    private static final String AUDIT = "audit.json";
    private static final String REPORT = "extent-report.html";
    private static final String RECEIPT = "execution.json";
    private static final Set<String> ORIGINALS = Set.of(NATIVE, AUDIT, REPORT);
    private static final Set<String> INVENTORY = Set.of(RECEIPT, NATIVE, AUDIT, REPORT);
    private static final Selection COMPONENT = new Selection(
            "com.atf.reporting.BrowserApiReportTest#failedCheckpointRetainsItsCapturedApiAndFinalNetworkInspector",
            "InterruptedCheckpoint", "failAfterLogin", "FAIL");
    private static final Selection E2E = new Selection(
            "com.atf.shop.ui.ShopPurchaseUiIT#configuredGuestCanCompletePurchase",
            "ShopPurchaseUiIT", "configuredGuestCanCompletePurchase", "PASS");

    private record Selection(String nativeIdentity, String reportClass, String reportMethod, String reportOutcome) { }

    private ReportRunReview() { }

    private record Receipt(String kind, String engine, String revision, String execution, Selection selection,
                           JsonNode originals) {
        Map<String, String> summary() {
            return Map.of("kind", kind, "engine", engine, "sourceRevision", revision,
                    "selector", selection.nativeIdentity(), "nativeOutcome", "PASS", "reportOutcome", selection.reportOutcome());
        }
    }

    private record Capture(Receipt receipt, JsonNode audit) { }

    public static Set<String> bundleFiles() {
        return INVENTORY;
    }

    public static Map<String, String> inspect(Path bundle) throws Exception {
        return admit(bundle).receipt().summary();
    }

    public static Map<String, Object> compare(Path before, Path after, ParityPolicy policy) throws Exception {
        var baseline = admit(before);
        var candidate = admit(after);
        var first = baseline.receipt();
        var second = candidate.receipt();
        require(first.kind().equals(second.kind()) && first.selection().equals(second.selection())
                        && first.engine().equals(second.engine()),
                "Compare the same selector and browser on both sides.");
        require(!first.revision().equals(second.revision()) && !first.execution().equals(second.execution()),
                "Keep two independent executions from distinct source revisions.");
        require(EngineParity.signature(baseline.audit(), policy).equals(EngineParity.signature(candidate.audit(), policy)),
                "Preserve the ordered checkpoints, routes and comparison expectations.");
        require(trafficStatuses(baseline.audit()).equals(trafficStatuses(candidate.audit())),
                "Preserve observed HTTP statuses in checkpoint order.");
        return Map.of("before", first.summary(), "after", second.summary(), "checks",
                List.of("originals", "native selection", "checkpoint and comparison parity", "HTTP statuses"));
    }

    private static Capture admit(Path bundle) throws Exception {
        require(CanonicalFiles.inspectTree(bundle, INVENTORY).isEmpty(),
                "Keep one execution receipt, original Surefire XML, Extent HTML and audit JSON.");
        var receipt = readReceipt(bundle);
        verifyOriginals(bundle, receipt.originals());
        Path nativeXml = CanonicalFiles.resolve(bundle, NATIVE);
        verifyNative(nativeXml, receipt);
        var audit = JsonEvidence.read(Files.readString(CanonicalFiles.resolve(bundle, AUDIT)));
        verifyAudit(nativeXml, audit, receipt);
        var findings = ReportEvidenceReview.inspect(CanonicalFiles.resolve(bundle, REPORT), audit);
        require(findings.isEmpty(), "Reconcile the Extent content with the original audit: " + findings);
        return new Capture(receipt, audit);
    }

    private static Receipt readReceipt(Path bundle) throws Exception {
        var value = JsonEvidence.read(Files.readString(CanonicalFiles.resolve(bundle, RECEIPT)));
        String kind = value.path("kind").asText();
        String engine = value.path("engine").asText();
        Selection selection = switch (kind) {
            case "component" -> COMPONENT;
            case "e2e" -> E2E;
            default -> throw new IOException("RAG-RUN: Use the component or e2e selection.");
        };
        String revision = value.path("sourceRevision").asText();
        String execution = value.path("executionId").asText();
        require(value.path("schemaVersion").isIntegralNumber() && "1".equals(value.path("schemaVersion").asText())
                        && revision.matches("[a-f0-9]{40}") && execution.matches("[a-f0-9]{32}")
                        && selection.nativeIdentity().equals(value.path("selector").asText())
                        && (kind.equals("component") ? engine.equals("playwright") : List.of("playwright", "selenium").contains(engine)),
                "Match the declared source, execution, selector and engine to the owned route.");
        return new Receipt(kind, engine, revision, execution, selection, value.path("originals"));
    }

    private static void verifyOriginals(Path bundle, JsonNode originals) throws Exception {
        require(originals.isObject() && originals.size() == ORIGINALS.size(), "Name exactly three originals in the receipt.");
        for (String file : ORIGINALS) {
            require(CanonicalFiles.digest(CanonicalFiles.resolve(bundle, file)).equals(originals.path(file).asText()),
                    "Original bytes differ for " + file + ".");
        }
    }

    private static void verifyNative(Path file, Receipt receipt) throws Exception {
        var suite = NativeTestReports.selected(file, Set.of(receipt.selection().nativeIdentity()));
        require(suite.tests() == 1 && suite.passed(), "The exact native selection must pass once.");
        requireProperty(suite.allProperties(), new Property("atf.evidence.sourceRevision", receipt.revision()));
        requireProperty(suite.allProperties(), new Property("atf.evidence.executionId", receipt.execution()));
        if (receipt.kind().equals("e2e")) requireProperty(suite.allProperties(), new Property("ui.engine", receipt.engine()));
    }

    private static void verifyAudit(Path nativeXml, JsonNode audit, Receipt receipt) throws Exception {
        String runId = audit.path("runId").asText();
        require("2".equals(audit.path("schemaVersion").asText()) && receipt.engine().equals(audit.path("engine").asText())
                        && runId.matches(receipt.engine() + "-[0-9]{8}-[0-9]{9}-[0-9a-f]{8}")
                        && hasRunStamp(nativeXml, runId)
                        && receipt.originals().path(REPORT).equals(audit.path("htmlSha256")),
                "Bind the report and audit to the run identity printed by Surefire.");
        var cases = audit.path("cases");
        var observed = cases.path(0);
        var selection = receipt.selection();
        require(cases.isArray() && cases.size() == 1 && selection.reportClass().equals(observed.path("testClass").asText())
                        && selection.reportMethod().equals(observed.path("method").asText())
                        && selection.reportOutcome().equals(observed.path("outcome").asText()),
                "Match the expected report case and its verdict to this selection.");
    }

    private static List<Integer> trafficStatuses(JsonNode audit) {
        var statuses = new java.util.ArrayList<Integer>();
        for (var event : audit.path("cases").path(0).path("events")) {
            for (var network : event.path("exchanges")) {
                statuses.add(network.path("exchange").path("status").asInt());
            }
        }
        return List.copyOf(statuses);
    }

    public static boolean hasRunStamp(Path file, String runId) throws Exception {
        var suite = NativeXmlReports.root(file, "testsuite");
        var cases = NativeXmlReports.children(suite, "testcase");
        if (cases.size() != 1) return false;
        var output = NativeXmlReports.children(cases.getFirst(), "system-out");
        return output.size() == 1 && output.getFirst().getTextContent().lines().map(String::strip)
                .filter(line -> line.startsWith("ATF_REPORT_RUN"))
                .toList().equals(List.of("ATF_REPORT_RUN " + runId));
    }

    private static void requireProperty(List<Property> properties, Property expected) throws IOException {
        require(properties.stream().filter(property -> property.name().equals(expected.name())).toList().equals(List.of(expected)),
                "Match the original Surefire property " + expected.name() + ".");
    }

    private static void require(boolean valid, String hint) throws IOException {
        if (!valid) throw new IOException("RAG-RUN: " + hint);
    }
}
