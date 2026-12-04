package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Published artifacts are readable Extent originals; auxiliary proof has a separate owner. */
public final class ReportCatalogRules {
    public static final List<String> ENGINES = List.of("playwright", "selenium");
    public static final Path DIRECTORY = Path.of("artifacts", "reports");

    private ReportCatalogRules() { }

    public static String reportLink(String engine) {
        return engine + "/extent-report.html";
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var expected = new java.util.HashSet<>(Set.of("README.md", "reports/README.md"));
        for (String engine : ENGINES) expected.add("reports/" + reportLink(engine));
        for (var entry : atf.governance.evidence.CanonicalFiles.inspectTree(root.resolve("artifacts"), expected)) {
            String code = switch (entry.kind()) {
                case ESCAPE -> "REPORT-PATH";
                case EXTRA_DIRECTORY -> "REPORT-FOLDER";
                case EXTRA_FILE -> "REPORT-CONTENT";
                case MISSING_FILE -> "REPORT-MISSING";
            };
            add(findings, code, "artifacts/" + entry.path(), entry.kind().name());
        }
        return List.copyOf(findings);
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed) {
        findings.add(new BoundaryRules.Finding(rule, path, observed,
                "Restore the stable reports/<engine>/extent-report.html pair and its README navigation. Archive older cohorts and auxiliary proof outside the project. "
                + "Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
    }
}
