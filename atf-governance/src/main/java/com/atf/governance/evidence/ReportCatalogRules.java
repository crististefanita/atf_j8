package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.atf.governance.BoundaryRules;
import com.atf.governance.review.EvidenceFiles;
import com.atf.governance.review.contract.ReviewContract;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Stable Extent originals and the explicitly admitted Shop proof. */
public final class ReportCatalogRules {
    public static final List<String> ENGINES = List.of("playwright", "selenium");
    public static final Path DIRECTORY = Path.of("artifacts", "e2e");
    private static final Set<String> PROOF = Set.of("TEST-junit-jupiter.xml", "audit.json", "extent-report.html",
            "lifecycle.json", "qualification-inputs.json");
    private static final Set<String> PARITY_PROOF = Set.of("TEST-junit-jupiter.xml", "audit.json", "extent-report.html",
            "lifecycle.json", "qualification-inputs.json", "source-receipt.json");
    private static final Cohort REFERENCE = new Cohort("e2e/shop-pliers-20261209", PROOF, Set.of());
    private static final Cohort PARITY = new Cohort("e2e/shop-pliers-flow-parity", PARITY_PROOF,
            Set.of("source-before-build.json", "runtime-before-run.json"));
    private static final String REPORTING_RELEASE = "j34";
    private static final String REPORTING_DOSSIER = "component/reporting-" + REPORTING_RELEASE;
    private static final String REPORTING_RECEIPT = REPORTING_DOSSIER + "/verification.json";
    public static final Path QUALIFIED_DIRECTORY = Path.of("artifacts").resolve(REFERENCE.directory());

    private record Cohort(String directory, Set<String> proof, Set<String> buildEvidence) {
        Set<String> inventory() {
            var paths = new HashSet<>(Set.of("manifest.json", ".gitattributes"));
            paths.addAll(buildEvidence);
            for (String engine : ENGINES) for (String file : proof) paths.add(engine + "/" + file);
            return paths;
        }
    }

    private ReportCatalogRules() { }

    public static String reportLink(String engine) {
        return engine + "/extent-report.html";
    }

    public static List<BoundaryRules.Finding> inspect(Path root) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        var expected = new HashSet<>(Set.of("README.md", "e2e/README.md", "component/README.md"));
        for (String engine : ENGINES) expected.add("e2e/" + reportLink(engine));
        Path artifacts = root.resolve("artifacts");
        if (Files.exists(artifacts.resolve(REPORTING_DOSSIER), LinkOption.NOFOLLOW_LINKS)) {
            expected.add(REPORTING_DOSSIER + "/README.md");
            expected.add(REPORTING_RECEIPT);
            inspectReportingReceipt(root, findings);
        }
        var admitted = List.of(REFERENCE, PARITY).stream()
                .filter(cohort -> Files.exists(artifacts.resolve(cohort.directory()), LinkOption.NOFOLLOW_LINKS))
                .toList();
        for (var cohort : admitted) {
            for (String path : cohort.inventory()) expected.add(cohort.directory() + "/" + path);
        }
        for (var entry : CanonicalFiles.inspectTree(artifacts, expected)) {
            if (isLocalRun(artifacts, entry)) continue;
            String code = switch (entry.kind()) {
                case ESCAPE -> "REPORT-PATH";
                case EXTRA_DIRECTORY -> "REPORT-FOLDER";
                case EXTRA_FILE -> "REPORT-CONTENT";
                case MISSING_FILE -> "REPORT-MISSING";
            };
            add(findings, code, "artifacts/" + entry.path(), entry.kind().name());
        }
        if (findings.isEmpty()) for (var cohort : admitted) {
            findings.addAll(inspectPublishedCapture(root, artifacts.resolve(cohort.directory()), cohort));
        }
        return List.copyOf(findings);
    }

    private static boolean isLocalRun(Path artifacts, CanonicalFiles.TreeFinding entry) {
        if (entry.kind() == CanonicalFiles.TreeKind.ESCAPE) return false;
        return List.of("component/runs", "e2e/runs", "runs").stream().anyMatch(directory ->
                Files.isDirectory(artifacts.resolve(directory), LinkOption.NOFOLLOW_LINKS)
                        && (entry.path().equals(directory) || entry.path().startsWith(directory + "/")));
    }

    private static void inspectReportingReceipt(Path root, List<BoundaryRules.Finding> findings) {
        String scope = "artifacts/" + REPORTING_RECEIPT;
        try {
            Path original = CanonicalFiles.resolve(root, scope);
            if (!Files.isRegularFile(original, LinkOption.NOFOLLOW_LINKS)) {
                throw new IOException("Expected a regular Reporting receipt");
            }
            var proof = JsonEvidence.read(Files.readString(original)).path("package");
            var provenance = EvidenceFiles.readLibraryProvenance(root);
            for (var entry : provenance.path("libraries")) {
                if (("atf.api:atf-reporting:1.0.0-" + REPORTING_RELEASE).equals(entry.path("coordinate").asText())
                        && Set.of("coordinate", "jar", "jarSha256", "pom", "pomSha256").stream()
                                .allMatch(key -> entry.path(key).isTextual() && !entry.path(key).asText().isBlank()
                                        && entry.path(key).equals(proof.path(key)))) {
                    return;
                }
            }
            add(findings, "REPORT-LIBRARY", scope, "Reporting receipt differs from the declared Maven pair");
        } catch (IOException | RuntimeException invalid) {
            add(findings, "REPORT-LIBRARY", scope, "Missing or malformed Reporting receipt or library provenance");
        }
    }

    public static List<BoundaryRules.Finding> inspectPublishedCapture(Path root, Path directory) throws Exception {
        var cohort = directory.getFileName().toString().equals(Path.of(PARITY.directory()).getFileName().toString())
                ? PARITY : REFERENCE;
        return inspectPublishedCapture(root, directory, cohort);
    }

    private static List<BoundaryRules.Finding> inspectPublishedCapture(Path root, Path directory, Cohort cohort) throws Exception {
        var findings = new ArrayList<BoundaryRules.Finding>();
        for (var entry : CanonicalFiles.inspectTree(directory, cohort.inventory())) {
            add(findings, "REPORT-QUALIFICATION", entry.path(), entry.kind().name());
        }
        if (findings.isEmpty()) {
            Set<String> methods = ReviewContract.load(root).scenarios().keySet().stream()
                    .map(identity -> identity.substring(identity.indexOf('#') + 1)).collect(Collectors.toSet());
            inspectQualification(directory, methods, cohort, findings);
        }
        return List.copyOf(findings);
    }

    private static void inspectQualification(Path directory, Set<String> expectedMethods, Cohort cohort,
                                             List<BoundaryRules.Finding> findings) {
        String scope = "artifacts/" + cohort.directory();
        try {
            var manifest = JsonEvidence.read(Files.readString(directory.resolve("manifest.json")));
            var engines = manifest.path("engines");
            String revision = manifest.path("sourceRevision").asText();
            if (!manifest.path("schemaVersion").isIntegralNumber() || !manifest.path("schemaVersion").asText().equals("1")
                    || !revision.matches("[a-f0-9]{40}") || !engines.isArray() || engines.size() != ENGINES.size()) {
                add(findings, "REPORT-QUALIFICATION", scope, "Invalid cohort schema, source revision or engine inventory");
                return;
            }
            var builds = manifest.path("buildEvidence");
            if (!cohort.buildEvidence().isEmpty()) {
                if (!builds.isObject() || builds.size() != cohort.buildEvidence().size()) {
                    add(findings, "REPORT-QUALIFICATION", scope, "Missing current-source input inventory");
                }
                for (String file : cohort.buildEvidence()) {
                    if (!builds.path(file).asText().equals(CanonicalFiles.digest(directory.resolve(file))))
                        add(findings, "REPORT-QUALIFICATION", scope + "/" + file, "Build evidence differs");
                }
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
                        || !files.isObject() || files.size() != cohort.proof().size()) {
                    add(findings, "REPORT-QUALIFICATION", scope, "Invalid engine, scenario count or original file inventory");
                    continue;
                }
                for (String file : cohort.proof()) {
                    if (!files.path(file).asText().equals(CanonicalFiles.digest(directory.resolve(engine).resolve(file))))
                        add(findings, "REPORT-QUALIFICATION", scope + "/" + engine + "/" + file, "Original SHA-256 differs");
                }
                var inputs = JsonEvidence.read(Files.readString(directory.resolve(engine).resolve("qualification-inputs.json")));
                if (!revision.equals(inputs.path("sourceRevision").asText()) || !engine.equals(inputs.path("engine").asText()))
                    add(findings, "REPORT-QUALIFICATION", scope + "/" + engine, "Input receipt belongs to a different source or engine");
                if (!cohort.buildEvidence().isEmpty()) {
                    var receipt = JsonEvidence.read(Files.readString(directory.resolve(engine).resolve("source-receipt.json")));
                    if (!revision.equals(receipt.path("sourceRevision").asText())
                            || !engine.equals(receipt.path("engine").asText())
                            || !"PASSED".equals(receipt.path("currentSource").asText())
                            || !builds.path("source-before-build.json").asText().equals(receipt.path("buildInputsSha256").asText())
                            || !builds.path("runtime-before-run.json").asText().equals(receipt.path("runtimeSha256").asText())
                            || !files.path("TEST-junit-jupiter.xml").asText().equals(receipt.path("nativeSha256").asText())
                            || !files.path("extent-report.html").asText().equals(receipt.path("reportSha256").asText())) {
                        add(findings, "REPORT-QUALIFICATION", scope + "/" + engine, "Current-source receipt differs from the original run");
                    }
                }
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
