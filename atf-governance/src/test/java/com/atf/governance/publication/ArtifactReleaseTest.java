package com.atf.governance.publication;

import com.atf.core.RunConfiguration;
import com.atf.governance.evidence.ReportCatalogRules;
import com.atf.governance.review.contract.ReviewContract;
import java.io.IOException;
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
}
