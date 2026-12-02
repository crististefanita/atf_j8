package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Published artifacts are readable Extent originals; auxiliary proof has a separate owner. */
public final class ReportCatalogRules {
    private ReportCatalogRules() { }

    public static List<String> releases(Path root) throws Exception {
        try (var files = Files.list(root.resolve("artifacts/releases"))) {
            return files.filter(Files::isDirectory).map(path -> path.getFileName().toString()).sorted().toList();
        }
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
        if (releases.isEmpty() || releases.size() > 2)
            add(findings, "REPORT-RETENTION", "artifacts/releases", "Expected one or two accepted report cohorts");
        for (String release : releases) {
            if (!validIdentifier(release)) add(findings, "REPORT-RELEASE-NAME", release, "Invalid dated identifier");
            expected.add("releases/" + release + "/README.md");
            for (String engine : List.of("playwright", "selenium")) for (String scenario : scenarios)
                expected.add("releases/" + release + '/' + engine + '/' + scenario + "/extent-report.html");
        }
        Path artifacts = root.resolve("artifacts"); var observed = new HashSet<String>();
        try (var paths = Files.walk(artifacts)) {
            for (Path path : paths.toList()) {
                if (path.equals(artifacts)) continue;
                String relative = artifacts.relativize(path).toString().replace('\\', '/');
                if (!path.toRealPath().startsWith(artifacts.toRealPath())) {
                    add(findings, "REPORT-PATH", "artifacts/" + relative, "File or directory escapes its catalog owner"); continue;
                }
                if (Files.isDirectory(path)) {
                    if (expected.stream().noneMatch(name -> name.startsWith(relative + '/')))
                        add(findings, "REPORT-FOLDER", "artifacts/" + relative, "Unowned or obsolete artifact folder");
                } else {
                    observed.add(relative);
                    if (!expected.contains(relative)) add(findings, "REPORT-CONTENT", "artifacts/" + relative, "Auxiliary proof or unselected HTML in the public catalog");
                }
            }
        }
        for (String missing : expected) if (!observed.contains(missing))
            add(findings, "REPORT-MISSING", "artifacts/" + missing, "Missing report or reading guide");
        return List.copyOf(findings);
    }

    private static boolean validIdentifier(String release) {
        if (!release.matches("[0-9]{8}-[0-9]{6}-[a-z][a-z0-9-]+")) return false;
        try {
            var format = java.time.format.DateTimeFormatter.ofPattern("uuuuMMdd-HHmmss")
                    .withResolverStyle(java.time.format.ResolverStyle.STRICT);
            java.time.LocalDateTime.parse(release.substring(0, 15), format); return true;
        } catch (java.time.format.DateTimeParseException invalid) { return false; }
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed) {
        findings.add(new BoundaryRules.Finding(rule, path, observed,
                "Keep only selected original extent-report.html files and README.md navigation under artifacts; preserve JSON, XML, captures and EN/RO or governance receipts outside the project. "
                + "Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
    }
}
