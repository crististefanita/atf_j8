package com.atf.governance.publication;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.ReportCatalogRules;
import com.atf.governance.review.contract.ReviewContract;
import java.io.IOException;
import java.nio.file.Files;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ArtifactReleaseTest {
    @Test public void retainsTwoIndependentRunsWithTheSameShopContract() throws Exception {
        var root = RunConfiguration.findRoot();
        var artifacts = root.resolve(ReportCatalogRules.DIRECTORY);
        ReportCatalogRules.compare(root, artifacts.resolve("before"), artifacts.resolve("after"));
        Assertions.assertEquals(6, ReviewContract.load(root).scenarios().size(),
                "Preserve the existing Shop qualification contract when rotating the report evidence.");
    }

    @Test public void retainedHtmlKeepsNamedPassedScenariosAndReadableAuthoredComparisons() throws Exception {
        var root = RunConfiguration.findRoot();
        for (String stage : ReportCatalogRules.STAGES) {
            var html = root.resolve(ReportCatalogRules.DIRECTORY).resolve(ReportCatalogRules.reportLink(stage));
            var report = Jsoup.parse(Files.readString(html));
            var view = report.selectFirst("#test-view");
            Assertions.assertNotNull(view, "Retain the original Tests view in " + stage);
            var headers = view.select("h5.test-status.text-pass");
            Assertions.assertEquals(1, headers.size(), "Retain the passed original purchase in " + stage);
            Assertions.assertEquals("ShopPurchaseUiIT", headers.getFirst().text());
            var rows = view.select("table.helm-validation-table > tbody > tr");
            Assertions.assertFalse(rows.isEmpty(), "Retain the authored comparisons in " + stage);
            for (var row : rows) {
                var cells = row.children();
                Assertions.assertEquals(4, cells.size(), "Retain the criterion, expected, actual and verdict");
                Assertions.assertEquals("\u2705", cells.getLast().text(), "Retain each original passing verdict");
            }
        }
    }

    @Test public void oneAdmittedRunCannotBeUsedAsBothSidesOfARefactoring() throws Exception {
        var root = RunConfiguration.findRoot();
        var before = root.resolve(ReportCatalogRules.DIRECTORY).resolve("before");
        var refusal = Assertions.assertThrows(IOException.class, () -> ReportCatalogRules.compare(root, before, before));
        Assertions.assertTrue(refusal.getMessage().contains("two independent executions"), refusal::getMessage);
    }
}
