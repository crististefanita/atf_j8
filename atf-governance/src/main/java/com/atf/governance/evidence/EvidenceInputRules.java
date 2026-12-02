package com.atf.governance.evidence;

import atf.governance.ProjectScope;
import com.atf.governance.BoundaryRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HexFormat;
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
        if (Files.isDirectory(source)) try (var files = Files.walk(source)) {
            for (Path file : files.filter(Files::isRegularFile).toList()) {
                String relative = root.relativize(file).toString().replace('\\', '/');
                if (relative.endsWith(".java") || relative.contains("/resources/")) paths.add(relative);
            }
        }
    }

    public static List<BoundaryRules.Finding> inspect(Path inputRoot, Set<String> required, Map<String,String> observed) throws Exception {
        Path root = inputRoot.toAbsolutePath().normalize();
        var findings = new ArrayList<BoundaryRules.Finding>();
        if (required.isEmpty()) add(findings, "REPORT-SOURCE-SCOPE", "inputs", "Empty required evidence inventory",
                "Declare the selected owner closure before checking its receipt; no inputs cannot establish evidence.");
        for (String path : new TreeSet<>(required)) if (!observed.containsKey(path))
            add(findings, "REPORT-SOURCE-MISSING", path, "Unbound selected-owner input",
                    "Bind every owned runtime source, service descriptor, selected model and library pair; a test-file digest alone is insufficient.");
        for (var entry : new java.util.TreeMap<>(observed).entrySet()) {
            String path = entry.getKey(); Path file = null;
            if (required.contains(path)) {
                try { file = ProjectScope.required(root, List.of(path)).files().getFirst(); }
                catch (java.io.IOException | java.nio.file.InvalidPathException invalid) { file = null; }
            }
            if (file == null) {
                add(findings, "REPORT-SOURCE-SCOPE", path, "Unowned or missing evidence input",
                        "Keep project-relative canonical paths inside the selected owner closure; do not bind unrelated providers or governance sources.");
            } else if (entry.getValue() == null || !entry.getValue().matches("[a-f0-9]{64}") || !digest(file).equals(entry.getValue()))
                add(findings, "REPORT-STALE", path, "Input bytes differ from the retained receipt",
                        "Preserve the old evidence and qualify its replacement; update hashes only after proving the reviewed source identity.");
        }
        return List.copyOf(findings);
    }

    public static String digest(Path file) throws Exception {
        var digest = MessageDigest.getInstance("SHA-256");
        try (var input = Files.newInputStream(file)) {
            byte[] buffer = new byte[8192]; int length;
            while ((length = input.read(buffer)) != -1) digest.update(buffer, 0, length);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed, String hint) {
        findings.add(new BoundaryRules.Finding(rule, path, observed, hint));
    }
}
