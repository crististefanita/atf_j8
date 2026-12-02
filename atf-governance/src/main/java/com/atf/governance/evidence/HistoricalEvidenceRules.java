package com.atf.governance.evidence;

import atf.governance.evidence.GitPinnedFiles;
import com.atf.governance.BoundaryRules;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Historical Git proof permits moved live paths without establishing current acceptance. */
public final class HistoricalEvidenceRules {
    private HistoricalEvidenceRules() { }

    public static List<BoundaryRules.Finding> inspect(Path root, String commit, Map<String,String> observed) throws Exception {
        return GitPinnedFiles.verify(root, commit, observed,
                new GitPinnedFiles.Policy(GitPinnedFiles.Mode.HISTORICAL, 512, 32 * 1024 * 1024, Duration.ofSeconds(30))).stream()
                .map(finding -> new BoundaryRules.Finding("REPORT-HISTORICAL-BASELINE", finding.path(), finding.kind().name(),
                        "Restore the original qualified manifest and its pinned Git objects. Moved live paths do not alter captured evidence; this check proves declared bytes, not fresh execution or complete supply-chain coverage. Owner: artifacts/releases. Recheck: mvn -pl atf-governance -am verify."))
                .toList();
    }
}
