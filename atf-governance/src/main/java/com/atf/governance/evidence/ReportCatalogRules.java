package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.atf.governance.BoundaryRules;
import com.atf.governance.review.contract.ReviewContract;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Stable Extent originals and the explicitly admitted Shop proof. */
public final class ReportCatalogRules {
    public static final List<String> ENGINES = List.of("playwright", "selenium");
    public static final Path DIRECTORY = Path.of("artifacts", "reports");
    private static final String QUALIFIED = "reports/shop-pliers-20261209";
    public static final Path QUALIFIED_DIRECTORY = Path.of("artifacts").resolve(QUALIFIED);
    private static final Set<String> PROOF = Set.of("TEST-junit-jupiter.xml", "audit.json", "extent-report.html",
            "lifecycle.json", "qualification-inputs.json");

    private ReportCatalogRules() { }

    public static String reportLink(String engine) {
        return engine + "/extent-report.html";
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var expected = new HashSet<>(Set.of("README.md", "reports/README.md"));
        for (String engine : ENGINES) expected.add("reports/" + reportLink(engine));
        Path artifacts = root.resolve("artifacts");
        Path qualified = artifacts.resolve(QUALIFIED);
        boolean hasQualification = Files.exists(qualified, java.nio.file.LinkOption.NOFOLLOW_LINKS);
        if (hasQualification) {
            expected.add(QUALIFIED + "/manifest.json");
            expected.add(QUALIFIED + "/.gitattributes");
            for (String engine : ENGINES) for (String file : PROOF) expected.add(QUALIFIED + "/" + engine + "/" + file);
        }
        for (var entry : CanonicalFiles.inspectTree(artifacts, expected)) {
            String code = switch (entry.kind()) {
                case ESCAPE -> "REPORT-PATH";
                case EXTRA_DIRECTORY -> "REPORT-FOLDER";
                case EXTRA_FILE -> "REPORT-CONTENT";
                case MISSING_FILE -> "REPORT-MISSING";
            };
            add(findings, code, "artifacts/" + entry.path(), entry.kind().name());
        }
        if (hasQualification && findings.isEmpty()) findings.addAll(inspectPublishedCapture(root, qualified));
        return List.copyOf(findings);
    }

    public static List<BoundaryRules.Finding> inspectPublishedCapture(Path root, Path directory) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var expected = new HashSet<>(Set.of("manifest.json", ".gitattributes"));
        for (String engine : ENGINES) for (String file : PROOF) expected.add(engine + "/" + file);
        for (var entry : CanonicalFiles.inspectTree(directory, expected)) {
            add(findings, "REPORT-QUALIFICATION", entry.path(), entry.kind().name());
        }
        if (findings.isEmpty()) {
            Set<String> methods = ReviewContract.load(root).scenarios().keySet().stream()
                    .map(identity -> identity.substring(identity.indexOf('#') + 1)).collect(Collectors.toSet());
            inspectQualification(directory, methods, findings);
        }
        return List.copyOf(findings);
    }

    private static void inspectQualification(Path directory, Set<String> expectedMethods, List<BoundaryRules.Finding> findings) {
        String scope = "artifacts/" + QUALIFIED;
        try {
            var manifest = JsonEvidence.read(Files.readString(directory.resolve("manifest.json")));
            var engines = manifest.path("engines");
            String revision = manifest.path("sourceRevision").asText();
            if (!manifest.path("schemaVersion").isIntegralNumber() || !manifest.path("schemaVersion").asText().equals("1")
                    || !revision.matches("[a-f0-9]{40}") || !engines.isArray() || engines.size() != ENGINES.size()) {
                add(findings, "REPORT-QUALIFICATION", scope, "Invalid cohort schema, source revision or engine inventory");
                return;
            }
            var remaining = new HashSet<>(ENGINES);
            for (var row : engines) {
                String engine = row.path("name").asText();
                var methods = row.path("caseMethods");
                var identities = new HashSet<String>();
                methods.forEach(method -> { if (method.isTextual() && !method.asText().isBlank()) identities.add(method.asText()); });
                var files = row.path("files");
                if (!remaining.remove(engine) || !row.path("passed").isIntegralNumber()
                        || !row.path("passed").asText().equals(Integer.toString(expectedMethods.size()))
                        || !methods.isArray() || methods.size() != expectedMethods.size() || !identities.equals(expectedMethods)
                        || !files.isObject() || files.size() != PROOF.size()) {
                    add(findings, "REPORT-QUALIFICATION", scope, "Invalid engine, scenario count or original file inventory");
                    continue;
                }
                for (String file : PROOF) {
                    if (!files.path(file).asText().equals(CanonicalFiles.digest(directory.resolve(engine).resolve(file))))
                        add(findings, "REPORT-QUALIFICATION", scope + "/" + engine + "/" + file, "Original SHA-256 differs");
                }
                var inputs = JsonEvidence.read(Files.readString(directory.resolve(engine).resolve("qualification-inputs.json")));
                if (!revision.equals(inputs.path("sourceRevision").asText()) || !engine.equals(inputs.path("engine").asText()))
                    add(findings, "REPORT-QUALIFICATION", scope + "/" + engine, "Input receipt belongs to a different source or engine");
            }
        } catch (IOException | RuntimeException malformed) {
            add(findings, "REPORT-QUALIFICATION", scope, "Missing or malformed cohort evidence: " + malformed.getMessage());
        }
    }

    private static void add(List<BoundaryRules.Finding> findings, String rule, String path, String observed) {
        findings.add(new BoundaryRules.Finding(rule, path, observed,
                "Restore the stable report pair and the admitted Shop cohort with its original receipts. "
                + "Owner: atf-governance. Recheck: mvn -pl atf-governance -am verify."));
    }
}
