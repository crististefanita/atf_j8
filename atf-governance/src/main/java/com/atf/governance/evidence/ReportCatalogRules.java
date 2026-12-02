package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Published artifacts are readable Extent originals; auxiliary proof has a separate owner. */
public final class ReportCatalogRules {
    private ReportCatalogRules() { }

    public static List<String> releases(Path root) throws Exception {
        return atf.governance.evidence.CanonicalFiles.inventory(root.resolve("artifacts/releases"), Set.of()).stream()
                .filter(entry -> entry.directory() && !entry.relative().contains("/")).map(atf.governance.evidence.CanonicalFiles.Entry::relative).sorted().toList();
    }

    public static String current(Path root) throws Exception {
        var releases = releases(root);
        if (releases.isEmpty()) throw new IllegalArgumentException("REPORT-CATALOG: Restore the retained Extent catalog.");
        return releases.getLast();
    }

    public static List<BoundaryRules.Finding> inspect(Path root, Set<String> scenarios) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var releases = releases(root); var expected = new HashSet<String>();
        expected.add("README.md"); expected.add("releases/README.md");
        if (releases.size() != 1)
            add(findings, "REPORT-RETENTION", "artifacts/releases", "Publish exactly one accepted final report cohort");
        for (String release : releases) {
            if (!validIdentifier(release)) add(findings, "REPORT-RELEASE-NAME", release, "Invalid dated identifier");
            expected.add("releases/" + release + "/README.md");
            for (String engine : List.of("playwright", "selenium")) for (String scenario : scenarios)
                expected.add("releases/" + release + '/' + engine + '/' + scenario + "/extent-report.html");
        }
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

    private static boolean validIdentifier(String release) {
        return atf.governance.evidence.CohortRules.validDatedIdentifier(release,
                java.util.regex.Pattern.compile("[0-9]{8}-[0-9]{6}-[a-z][a-z0-9-]+"),
                java.time.format.DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss").withResolverStyle(java.time.format.ResolverStyle.STRICT), 15);
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed) {
        findings.add(new BoundaryRules.Finding(rule, path, observed,
                "Keep only selected original extent-report.html files and README.md navigation under artifacts; preserve JSON, XML, captures and EN/RO or governance receipts outside the project. "
                + "Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
    }
}
