package com.atf.governance.publication;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.ReportCatalogRules;
import com.atf.governance.review.contract.ReviewContract;
import java.nio.file.Files;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ArtifactReleaseTest {
    @Test public void thePublishedCatalogKeepsSelectedExtentOriginalsAndTheQualifiedShopCohort() throws Exception {
        var root = RunConfiguration.findRoot();
        Assertions.assertTrue(Files.isRegularFile(root.resolve(ReportCatalogRules.QUALIFIED_DIRECTORY).resolve("manifest.json")),
                "REPORT-QUALIFICATION: restore the retained Shop cohort and its manifest.");
        Set<String> scenarios = ReviewContract.load(root).scenarios().keySet().stream()
                .map(identity -> identity.substring(0, identity.indexOf('#')))
                .map(type -> type.substring(type.lastIndexOf('.') + 1)).collect(Collectors.toSet());
        var findings = ReportCatalogRules.inspect(root);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        Assertions.assertEquals(6, scenarios.size(), "REPORT-SELECTION: preserve the existing cohort; do not add application scenarios during ownership changes.");
    }

    @Test public void retainedHtmlKeepsNamedPassedScenariosAndReadableAuthoredComparisons() throws Exception {
        var root = RunConfiguration.findRoot(); var contract = ReviewContract.load(root);
        for (String engine : ReportCatalogRules.ENGINES) {
            var html = root.resolve(ReportCatalogRules.DIRECTORY).resolve(ReportCatalogRules.reportLink(engine));
            var report = org.jsoup.Jsoup.parse(Files.readString(html));
            var view = report.selectFirst("#test-view");
            Assertions.assertNotNull(view, "REPORT-VIEW: Repair hint: preserve the original Tests view: " + html);
            var headers = view.select("h5.test-status.text-pass");
            Assertions.assertEquals(contract.scenarios().size(), headers.size(), "REPORT-SELECTION: Repair hint: preserve each selected scenario exactly once in the original engine report.");
            for (String identity : contract.scenarios().keySet()) {
                String type = identity.substring(0, identity.indexOf('#'));
                String simple = type.substring(type.lastIndexOf('.') + 1);
                Assertions.assertTrue(view.select("h5.test-status.text-pass").stream().anyMatch(node -> node.text().equals(simple)),
                        "REPORT-IDENTITY: Repair hint: retain the selected original scenario header: " + html);
            }
            var rows = view.select("table.helm-validation-table > tbody > tr");
            Assertions.assertFalse(rows.isEmpty(), "REPORT-COMPARISONS: Repair hint: preserve authored expected/actual comparisons: " + html);
            for (var row : rows) {
                var cells = row.children();
                Assertions.assertEquals(4, cells.size(), "REPORT-CELLS: Repair hint: keep criterion, expected, actual and verdict: " + html);
                Assertions.assertEquals("\u2705", cells.getLast().text(), "REPORT-VERDICT: Repair hint: keep rejected runs outside the accepted Extent catalog: " + html);
            }
        }
    }
}
