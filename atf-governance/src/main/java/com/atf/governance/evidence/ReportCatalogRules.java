package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import com.atf.governance.BoundaryRules;
import com.atf.governance.review.contract.ReviewContract;
import com.atf.governance.review.receipts.ReportRunReview;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;

/** Owns the retained before-and-after evidence and keeps local runtime output outside the catalog. */
public final class ReportCatalogRules {
    public static final List<String> STAGES = List.of("before", "after");
    public static final Path DIRECTORY = Path.of("artifacts");
    private static final String RUNS = "runs";

    private ReportCatalogRules() { }

    public static String reportLink(String stage) {
        return stage + "/extent-report.html";
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws IOException {
        var findings = new ArrayList<>(inspectInventory(root));
        if (findings.isEmpty()) {
            Path artifacts = root.resolve(DIRECTORY);
            try {
                compare(root, artifacts.resolve("before"), artifacts.resolve("after"));
            } catch (Exception invalid) {
                findings.add(finding("REPORT-COMPARISON", DIRECTORY.toString(), invalid.getMessage()));
            }
        }
        return List.copyOf(findings);
    }

    public static List<BoundaryRules.Finding> inspectInventory(Path root) throws IOException {
        Path artifacts = root.resolve(DIRECTORY);
        var expected = new HashSet<>(List.of("README.md"));
        for (String stage : STAGES) {
            for (String member : ReportRunReview.bundleFiles()) expected.add(stage + "/" + member);
        }
        var findings = new ArrayList<BoundaryRules.Finding>();
        for (var entry : CanonicalFiles.inspectTree(artifacts, expected)) {
            if (isLocalRun(artifacts, entry)) continue;
            String code = switch (entry.kind()) {
                case ESCAPE -> "REPORT-PATH";
                case EXTRA_DIRECTORY -> "REPORT-FOLDER";
                case EXTRA_FILE -> "REPORT-CONTENT";
                case MISSING_FILE -> "REPORT-MISSING";
            };
            findings.add(finding(code, "artifacts/" + entry.path(), entry.kind().name()));
        }
        return List.copyOf(findings);
    }

    public static Map<String, Object> compare(Path root, Path before, Path after) throws Exception {
        return ReportRunReview.compare(before, after, ReviewContract.load(root).parity());
    }

    private static boolean isLocalRun(Path artifacts, CanonicalFiles.TreeFinding entry) {
        return entry.kind() != CanonicalFiles.TreeKind.ESCAPE
                && Files.isDirectory(artifacts.resolve(RUNS), LinkOption.NOFOLLOW_LINKS)
                && (entry.path().equals(RUNS) || entry.path().startsWith(RUNS + "/"));
    }

    private static BoundaryRules.Finding finding(String code, String path, String detail) {
        return new BoundaryRules.Finding(code, path, detail == null ? "Invalid report evidence" : detail,
                "Restore the original before/after pair. Owner: atf-governance. Recheck: mvn -pl atf-governance -Dtest=ArtifactReleaseTest test.");
    }
}
