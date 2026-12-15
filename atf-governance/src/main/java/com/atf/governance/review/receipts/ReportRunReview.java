package com.atf.governance.review.receipts;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.reports.NativeTestDocument.Property;
import atf.governance.reports.NativeTestReports;
import atf.governance.reports.NativeXmlReports;
import com.atf.api.JsonEvidence;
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

    public static Map<String, String> inspect(Path bundle) throws Exception {
        require(CanonicalFiles.inspectTree(bundle, INVENTORY).isEmpty(),
                "Keep one execution receipt, original Surefire XML, Extent HTML and audit JSON.");
        var receipt = JsonEvidence.read(Files.readString(CanonicalFiles.resolve(bundle, RECEIPT)));
        String kind = receipt.path("kind").asText();
        String engine = receipt.path("engine").asText();
        Selection selection = switch (kind) {
            case "component" -> COMPONENT;
            case "e2e" -> E2E;
            default -> throw new IOException("RAG-RUN: Use the component or e2e selection.");
        };
        String revision = receipt.path("sourceRevision").asText();
        String execution = receipt.path("executionId").asText();
        require("1".equals(receipt.path("schemaVersion").asText()) && revision.matches("[a-f0-9]{40}")
                        && execution.matches("[a-f0-9]{32}") && selection.nativeIdentity().equals(receipt.path("selector").asText())
                        && (kind.equals("component") ? engine.equals("playwright") : List.of("playwright", "selenium").contains(engine)),
                "Match the declared source, execution, selector and engine to the owned route.");
        var originals = receipt.path("originals");
        require(originals.isObject() && originals.size() == ORIGINALS.size(), "Name exactly three originals in the receipt.");
        for (String file : ORIGINALS) {
            require(CanonicalFiles.digest(CanonicalFiles.resolve(bundle, file)).equals(originals.path(file).asText()),
                    "Original bytes differ for " + file + ".");
        }
        Path nativeXml = CanonicalFiles.resolve(bundle, NATIVE);
        var nativeSuite = NativeTestReports.selected(nativeXml, Set.of(selection.nativeIdentity()));
        require(nativeSuite.tests() == 1 && nativeSuite.passed(), "The exact native selection must pass once.");
        requireProperty(nativeSuite.allProperties(), new Property("atf.evidence.sourceRevision", revision));
        requireProperty(nativeSuite.allProperties(), new Property("atf.evidence.executionId", execution));
        if (kind.equals("e2e")) requireProperty(nativeSuite.allProperties(), new Property("ui.engine", engine));

        var audit = JsonEvidence.read(Files.readString(CanonicalFiles.resolve(bundle, AUDIT)));
        String runId = audit.path("runId").asText();
        require("2".equals(audit.path("schemaVersion").asText()) && engine.equals(audit.path("engine").asText())
                        && runId.matches(engine + "-[0-9]{8}-[0-9]{9}-[0-9a-f]{8}")
                        && hasRunStamp(nativeXml, runId)
                        && originals.path(REPORT).equals(audit.path("htmlSha256")),
                "Bind the report and audit to the run identity printed by Surefire.");
        var cases = audit.path("cases");
        var observed = cases.path(0);
        require(cases.isArray() && cases.size() == 1 && selection.reportClass().equals(observed.path("testClass").asText())
                        && selection.reportMethod().equals(observed.path("method").asText())
                        && selection.reportOutcome().equals(observed.path("outcome").asText()),
                "Match the expected report case and its verdict to this selection.");
        var findings = ReportEvidenceReview.inspect(CanonicalFiles.resolve(bundle, REPORT), audit);
        require(findings.isEmpty(), "Reconcile the Extent content with the original audit: " + findings);
        return Map.of("kind", kind, "engine", engine, "sourceRevision", revision, "selector", selection.nativeIdentity(),
                "nativeOutcome", "PASS", "reportOutcome", selection.reportOutcome());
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
