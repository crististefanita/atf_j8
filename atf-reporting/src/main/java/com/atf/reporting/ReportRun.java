package com.atf.reporting;

import com.atf.core.Closeables;
import com.atf.core.RunConfiguration;
import atf.reporting.artifact.ReportArtifactInspector;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.configuration.ReportEnvironmentField;
import atf.reporting.configuration.ReportEnvironmentSnapshot;
import atf.reporting.console.AtfConsoleSink;
import atf.reporting.evidence.ReportScreenshotPolicy;
import atf.reporting.evidence.profile.ReportEvidenceProfile;
import atf.reporting.ui.UiExtentReportOptions;
import atf.reporting.ui.UiExtentReportSession;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Consumer composition only: the published Reporting library owns every renderer and asset. */
public final class ReportRun implements AutoCloseable {
    /** Stable consumer contract; the published renderer remains the implementation owner. */
    public static final String REPORT_FILE_NAME = "extent-report.html";
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd-HHmmssSSS").withZone(ZoneOffset.UTC);
    private final RunConfiguration configuration;
    private final UiExtentReportSession session;
    private final List<ReportCase> cases = new ArrayList<>();
    private final Instant started = Instant.now();
    private ReportingOrigin reportingOrigin;
    private boolean closed;

    public ReportRun(RunConfiguration configuration, String suiteName) {
        this.configuration = configuration;
        Path directory = configuration.reportDirectory().resolve(configuration.engine().id() + '-'
                + STAMP.format(started) + '-' + UUID.randomUUID().toString().substring(0,8));
        var profile = ReportEvidenceProfile.forScreenshotPolicy(ReportScreenshotPolicy.EACH_CHECKPOINT);
        var environment = ReportEnvironmentSnapshot.builder()
                .put(ReportEnvironmentField.ENVIRONMENT, "Configured web target")
                .put(ReportEnvironmentField.SUITE, suiteName)
                .put(ReportEnvironmentField.UI_HOST, configuration.baseUrl().toString())
                .put(ReportEnvironmentField.CLIENT, configuration.engine().id())
                .put(ReportEnvironmentField.HEADLESS, Boolean.toString(configuration.headless()))
                .put(ReportEnvironmentField.VIEWPORT, configuration.width() + " x " + configuration.height())
                .put(ReportEnvironmentField.UI_TIMEOUT, configuration.timeout().toString())
                .put(ReportEnvironmentField.REPORTING, "Extent HTML").build();
        session = UiExtentReportSession.openConfigured(UiExtentReportOptions.builder(directory)
                .fileName(REPORT_FILE_NAME).timestampEnabled(false).console(AtfConsoleSink.noOp())
                .evidenceProfile(profile).environment(environment).build());
    }

    public RunConfiguration configuration() { return configuration; }

    public Path path() { return session.reportPath(); }

    public String runId() { return path().getParent().getFileName().toString(); }

    /** Retains the Reporting JAR observed in the JVM of a captured invocation. */
    public void printNativeRun() {
        System.out.println("ATF_REPORT_RUN " + runId());
        var execution = System.getProperty("atf.evidence.executionId");
        if (execution == null) return;
        if (reportingOrigin == null) reportingOrigin = observeOrigin(execution);
        System.out.println(reportingOrigin.nativeLine());
    }

    private ReportingOrigin observeOrigin(String execution) {
        try {
            var codeSource = UiExtentReportSession.class.getProtectionDomain().getCodeSource();
            if (codeSource == null) throw new IllegalStateException("Reporting has no observed code source");
            var jar = Path.of(codeSource.getLocation().toURI()).toRealPath();
            if (!Files.isRegularFile(jar)) throw new IllegalStateException("Reporting code source must be a JAR");
            return new ReportingOrigin(UiExtentReportSession.class.getName(), jar.getFileName().toString(),
                    sha256(jar), execution, runId());
        } catch (Exception failure) {
            throw new IllegalStateException("Cannot observe the Reporting JAR in the report-producing JVM", failure);
        }
    }

    public record ReportingOrigin(String className, String jarName, String jarSha256, String executionId, String runId) {
        public static final String NATIVE_MARKER = "ATF_REPORTING_ORIGIN";

        public ReportingOrigin {
            if (!UiExtentReportSession.class.getName().equals(className) || !jarName.matches("[A-Za-z0-9][A-Za-z0-9._-]*\\.jar")
                    || !jarSha256.matches("[a-f0-9]{64}") || !executionId.matches("[a-f0-9]{32}")
                    || !runId.matches("(?:playwright|selenium)-[0-9]{8}-[0-9]{9}-[a-f0-9]{8}")) {
                throw new IllegalArgumentException("Expected an observed Reporting JAR and both run identifiers");
            }
        }

        public String nativeLine() {
            return String.join(" ", NATIVE_MARKER, className, jarName, jarSha256, executionId, runId);
        }
    }

    public ReportCase openCase(String testClass, String testPackage, String title) {
        return openCase(testClass, testPackage, title, "");
    }

    public ReportCase openCase(String testClass, String testPackage, String title, String method) {
        if (closed) throw new IllegalStateException("Report run is closed");
        var scenario = session.startScenario(testClass, testPackage, title,
                List.of("UI", "JUnit", configuration.engine().id()));
        var report = new ReportCase(scenario, testClass, title, method);
        cases.add(report);
        return report;
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        var resources = new ArrayList<AutoCloseable>(cases);
        resources.add(session);
        Closeables.closeAll(resources.toArray(AutoCloseable[]::new));
        verifyOriginalHtml();
        retainAndVerifyAudit();
    }

    private void verifyOriginalHtml() {
        var profile = new ReportArtifactProfile(ReportArtifactProfile.Renderer.EXTENT,
                cases.stream().map(ReportCase::inventory).toList());
        boolean nestedApi = cases.stream().anyMatch(ReportCase::hasApi);
        var inspection = nestedApi ? ReportArtifactInspector.inspectFresh(path(), started)
                : ReportArtifactInspector.inspectFresh(path(), started, profile).artifact();
        boolean gapsAreRejected = nestedApi && cases.stream().filter(ReportCase::hasApi).allMatch(ReportCase::rejectedCaptureGap);
        var violations = inspection.violations().stream()
                .filter(rule -> !gapsAreRejected || !rule.equals("request response evidence split")).toList();
        if (!violations.isEmpty()) throw new IllegalStateException("Published report contract failed: " + violations
                + "; Repair hint: compare the source-authored UI inventory with the original HTML. Check phase, step and comparison ownership, then verify the pinned library pair.");
    }

    private void retainAndVerifyAudit() {
        try {
            var audit = new LinkedHashMap<String, Object>(java.util.Map.of("schemaVersion", 2,
                    "engine", configuration.engine().id(), "runId", runId(), "htmlSha256", sha256(path()),
                    "viewportWidth", configuration.width(), "viewportHeight", configuration.height(),
                    "cases", cases.stream().map(ReportCase::audit).toList()));
            if (reportingOrigin != null) audit.put("reportingOrigin", reportingOrigin);
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            java.nio.file.Files.writeString(path().resolveSibling("audit.json"), mapper.writeValueAsString(audit) + "\n");
            var findings = ReportEvidenceReview.inspect(path(), mapper.valueToTree(audit));
            if (!findings.isEmpty()) throw new IllegalStateException(findings.toString());
        } catch (java.io.IOException failed) {
            throw new IllegalStateException("Cannot retain source-authored report audit", failed);
        } catch (Exception failed) {
            throw new IllegalStateException("Source-to-HTML evidence audit failed", failed);
        }
    }

    private static String sha256(Path file) throws java.io.IOException, java.security.NoSuchAlgorithmException {
        var digest = java.security.MessageDigest.getInstance("SHA-256");
        try (var input = new java.security.DigestInputStream(Files.newInputStream(file), digest)) {
            input.transferTo(java.io.OutputStream.nullOutputStream());
        }
        return java.util.HexFormat.of().formatHex(digest.digest());
    }
}
