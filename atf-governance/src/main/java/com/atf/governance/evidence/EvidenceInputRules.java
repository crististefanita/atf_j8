package com.atf.governance.evidence;

import com.atf.governance.BoundaryRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Declared owner closure, not a claim that every bound class executed. */
public final class EvidenceInputRules {
    public static final String POLICY = "selected-owner-inputs-v2";
    private EvidenceInputRules() { }

    public static Set<String> required(Path root, String scope, String version) throws Exception {
        if (!Set.of("playwright", "selenium", "reporting-component").contains(scope)
                || !version.matches("[A-Za-z0-9][A-Za-z0-9_.-]*"))
            throw new IllegalArgumentException("REPORT-SOURCE-SCOPE: Select an owned evidence scope and a published version.");
        try { atf.governance.evidence.CanonicalFiles.requireDirectories(root, SourceOwnerProfile.selectedEvidence(scope)); }
        catch (java.io.IOException invalid) {
            throw new IllegalArgumentException("REPORT-SOURCE-SCOPE: Restore every declared nonempty source owner before capturing a new selected receipt: " + invalid.getMessage(), invalid);
        }
        var paths = new TreeSet<>(List.of("pom.xml", "config/atf.yaml", "config/atf.properties", "lib/library-provenance.json",
                "lib/atf-reporting-" + version + ".jar", "lib/atf-reporting-" + version + ".pom"));
        var modules = new ArrayList<>(List.of("atf-core", "atf-reporting"));
        if (!scope.equals("reporting-component")) modules.addAll(List.of("atf-api", "atf-ui", "atf-junit", "atf-shop", "atf-" + scope));
        for (String module : modules) {
            paths.add(module + "/pom.xml");
            collect(root, root.resolve(module + "/src/main"), paths);
        }
        collect(root, root.resolve((scope.equals("reporting-component") ? "atf-reporting" : "atf-shop") + "/src/test"), paths);
        paths.add(scope.equals("reporting-component") ? "atf-reporting/src/test/java/com/atf/reporting/ReportAdapterTest.java"
                : "atf-shop/src/test/java/com/atf/shop/ui/CatalogUiIT.java");
        return Set.copyOf(paths);
    }

    private static void collect(Path root, Path source, Set<String> paths) throws Exception {
        for (var entry : atf.governance.evidence.CanonicalFiles.inventory(source, Set.of())) {
            if (entry.escaped()) throw new IllegalArgumentException("REPORT-SOURCE-SCOPE: an owned source root cannot escape the project");
            String relative = root.relativize(entry.path()).toString().replace('\\', '/');
            if (!entry.directory() && (relative.endsWith(".java") || relative.contains("/resources/"))) paths.add(relative);
        }
    }

    public static List<BoundaryRules.Finding> inspect(Path root, Set<String> required, Map<String,String> observed) throws Exception {
        return atf.governance.evidence.CanonicalFiles.inspect(root, required, observed).stream().map(finding -> {
            String code = switch (finding.kind()) {
                case EMPTY_REQUIRED, OUTSIDE_SCOPE -> "REPORT-SOURCE-SCOPE";
                case MISSING -> "REPORT-SOURCE-MISSING";
                case STALE -> "REPORT-STALE";
            };
            return new BoundaryRules.Finding(code, finding.path(), finding.kind().name(),
                    "Bind the complete selected owner closure using canonical paths and exact source digests. Preserve old evidence and qualify replacements; unrelated providers and governance sources cannot expand this proof boundary.");
        }).toList();
    }

    public static String digest(Path file) throws Exception { return atf.governance.evidence.CanonicalFiles.digest(file); }
}
