package com.atf.governance.publication;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.ReportCatalogRules;
import com.atf.governance.review.contract.ReviewContract;
import java.io.IOException;
import java.nio.file.Files;
import java.util.List;
import org.jsoup.Jsoup;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ArtifactReleaseTest {
    @Test public void retainsTwoIndependentRunsWithTheSameShopContract() throws Exception {
        var root = RunConfiguration.findRoot();
        var findings = ReportCatalogRules.inspect(root);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
        Assertions.assertEquals(6, ReviewContract.load(root).scenarios().size(),
                "Preserve the existing Shop qualification contract when rotating the report evidence.");
    }

    @Test public void oneAdmittedRunCannotBeUsedAsBothSidesOfARefactoring() throws Exception {
        var root = RunConfiguration.findRoot();
        var before = root.resolve(ReportCatalogRules.DIRECTORY).resolve("before");
        var refusal = Assertions.assertThrows(IOException.class, () -> ReportCatalogRules.compare(root, before, before));
        Assertions.assertTrue(refusal.getMessage().contains("two independent executions"), refusal::getMessage);
    }

    @Test public void retainedHtmlKeepsNamedPassedScenariosAndReadableAuthoredComparisons() throws Exception {
        var catalog = RunConfiguration.findRoot().resolve(ReportCatalogRules.DIRECTORY);
        for (String stage : ReportCatalogRules.STAGES) {
            var html = catalog.resolve(ReportCatalogRules.reportLink(stage));
            var report = Jsoup.parse(Files.readString(html));
            var view = report.selectFirst("#test-view");
            Assertions.assertNotNull(view, () -> "Restore the original Tests view in " + html);
            Assertions.assertEquals(List.of("ShopPurchaseUiIT"), view.select("h5.test-status.text-pass").eachText(), html.toString());
            var rows = view.select("table.helm-validation-table > tbody > tr");
            Assertions.assertFalse(rows.isEmpty(), () -> "Preserve the authored comparisons in " + html);
            for (var row : rows) {
                var cells = row.children();
                Assertions.assertEquals(4, cells.size(), () -> "Keep criterion, expected, actual and verdict in " + html);
                Assertions.assertEquals("\u2705", cells.getLast().text(), () -> "Keep accepted comparisons in " + html);
            }
        }
    }
}
