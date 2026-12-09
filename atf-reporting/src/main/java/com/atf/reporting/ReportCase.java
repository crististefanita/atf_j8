package com.atf.reporting;

import com.atf.core.Outcome;
import com.atf.core.audit.UiAuditEvent;
import com.atf.core.audit.UiAuditSink;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfGherkinKeyword;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.artifact.ReportArtifactProfile;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.model.AtfUiActionRecord;
import atf.reporting.ui.timing.UiPhaseExecution;
import java.util.Base64;
import java.util.ArrayList;
import java.util.List;

/** Audits mechanics and comparisons without changing the caller's expectation. */
public final class ReportCase implements UiAuditSink, AutoCloseable {
    private final UiExtentReportSession.UiScenario scenario;
    private final String testClass;
    private final String title;
    private final String method;
    private final List<java.util.Map<String,Object>> audit = new ArrayList<>();
    private final List<ReportArtifactProfile.Phase> phases = new ArrayList<>();
    private final List<AtfUiActionRecord> pendingActions = new ArrayList<>();
    private List<ReportArtifactProfile.Evidence> evidence;
    private String phaseName;
    private UiExtentReportSession.UiPhase phase;
    private UiPhaseExecution timing;
    private boolean rejected;
    private boolean phaseRejected;
    private boolean closed;
    private int comparisons;
    private int sequence;
    private Outcome finalOutcome;
    private boolean api;
    private boolean missingApiBody;
    private Throwable reportedFailure;

    ReportCase(UiExtentReportSession.UiScenario scenario, String testClass, String title, String method) {
        this.scenario = scenario; this.testClass = testClass; this.title = title; this.method = method; startPhase("SETUP");
    }

    public void ready(String browser) {
        beginSetup(browser); ready();
    }

    public void beginSetup(String browser) {
        recordStep("GIVEN Acquire configured browser", List.of(), AtfReportStatus.INFO);
        phase.step(AtfGherkinKeyword.GIVEN, "Acquire configured browser", browser, "", AtfReportStatus.INFO);
    }

    public void ready() {
        endPhase(AtfReportStatus.PASS);
        startPhase("TEST BODY");
    }

    @Override public void accept(UiAuditEvent event) {
        if (closed) throw new IllegalStateException("Report case is closed");
        var observation = AuditProjection.event(event); observation.put("phase", phaseName); audit.add(observation);
        api |= !event.exchanges().isEmpty();
        missingApiBody |= event.exchanges().stream().anyMatch(row -> row.exchange().responseJson().contains("\"capture\":\"unavailable\""));
        publish(event);
    }

    @Override public byte[] capture(java.util.function.Supplier<byte[]> observation) { return timing.capture(observation); }

    private void publish(UiAuditEvent event) {
        String png = event.screenshot().length == 0 ? "" : Base64.getEncoder().encodeToString(event.screenshot());
        var assertions = event.comparisons().stream()
                .map(row -> new AtfAssertion(row.name(), row.expected(), row.actual(), row.passed())).toList();
        if (event.kind() == UiAuditEvent.Kind.VALIDATION)
            comparisons += assertions.size() + event.exchanges().stream().mapToInt(row -> row.comparisons().size()).sum();
        boolean failed = event.failure() != null || event.comparisons().stream().anyMatch(row -> !row.passed())
                || event.exchanges().stream().anyMatch(row -> !row.passed());
        rejected |= failed;
        phaseRejected |= failed;
        if (event.kind() == UiAuditEvent.Kind.VALIDATION) {
            var validations = new ArrayList<ReportArtifactProfile.Assertions>();
            validations.add(new ReportArtifactProfile.Assertions("UI validation",
                    event.comparisons().stream().map(row -> new ReportArtifactProfile.Comparison(row.name(), row.passed())).toList(),
                    event.comparisons().stream().anyMatch(row -> !row.passed()) ? AtfReportStatus.FAIL : AtfReportStatus.PASS));
            if (!event.exchanges().isEmpty()) validations.add(new ReportArtifactProfile.Assertions("API validation",
                    event.exchanges().stream().flatMap(exchange -> exchange.comparisons().stream())
                            .map(row -> new ReportArtifactProfile.Comparison(row.name(), row.passed())).toList(),
                    event.exchanges().stream().allMatch(row -> row.passed()) ? AtfReportStatus.PASS : AtfReportStatus.FAIL));
            recordStep("THEN " + event.title(), validations, failed ? AtfReportStatus.FAIL : AtfReportStatus.PASS);
            phase.uiValidation(event.title(), event.target(), png, assertions, List.copyOf(pendingActions),
                    ReportApiMapper.map(event.exchanges()), atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.CHECKPOINT,
                    event.comparisons().stream().anyMatch(row -> !row.passed()) ? AtfReportStatus.FAIL : AtfReportStatus.PASS);
            pendingActions.clear();
        } else if (event.kind() == UiAuditEvent.Kind.FAILURE) {
            if (assertions.isEmpty()) {
                recordFailure(event.title());
                phase.failureEvidence(event.title(), event.target(), List.copyOf(pendingActions), event.failure(), png);
            } else {
                var diagnostics = new ArrayList<>(assertions);
                diagnostics.add(new AtfAssertion("Failure cause", "no failure", event.failure().getClass().getName(), false));
                var rows = new ArrayList<ReportArtifactProfile.Comparison>();
                event.comparisons().forEach(row -> rows.add(new ReportArtifactProfile.Comparison(row.name(), row.passed())));
                rows.add(new ReportArtifactProfile.Comparison("Failure cause", false));
                recordStep("THEN " + event.title(), List.of(new ReportArtifactProfile.Assertions("UI validation", rows,
                        AtfReportStatus.FAIL)), AtfReportStatus.FAIL);
                phase.uiValidation(event.title(), event.target(), png, diagnostics, List.copyOf(pendingActions),
                        atf.reporting.evidence.ReportScreenshotPolicy.CapturePoint.CHECKPOINT, AtfReportStatus.FAIL);
            }
            reportedFailure = event.failure();
            pendingActions.clear();
        } else {
            recordStep("WHEN " + event.title(), List.of(), AtfReportStatus.INFO);
            var action = new AtfUiActionRecord(++sequence, event.title(), event.target(), "operation completes",
                    "completed", event.elapsedNanos()/1_000_000, AtfReportStatus.PASS);
            pendingActions.add(action);
            phase.step(AtfGherkinKeyword.WHEN, event.title(), event.target(), "", List.of(), List.of(action), AtfReportStatus.INFO);
        }
    }

    public boolean hasReportedFailure(Throwable cause) { return cause != null && cause == reportedFailure; }

    public void failure(String title, Throwable cause, byte[] screenshot) {
        failure(title, cause, screenshot, 0);
    }

    public void failure(String title, Throwable cause, byte[] screenshot, long elapsedNanos) {
        var observed = AuditProjection.event(new UiAuditEvent(UiAuditEvent.Kind.FAILURE, title, "test lifecycle", List.of(), screenshot, elapsedNanos, cause));
        observed.put("phase", phaseName); audit.add(observed);
        rejected = true;
        phaseRejected = true;
        String png = screenshot == null || screenshot.length == 0 ? "" : Base64.getEncoder().encodeToString(screenshot);
        recordFailure(title);
        phase.failureEvidence(title, "test lifecycle", List.of(), cause, png);
    }

    public void beginCleanup(Outcome bodyOutcome) { endPhase(rejected ? AtfReportStatus.FAIL : AtfReportStatus.valueOf(bodyOutcome.name())); startPhase("TEARDOWN"); }

    public void released(String browser) {
        if (closed || !"TEARDOWN".equals(phaseName))
            throw new IllegalStateException("Cleanup evidence requires an active teardown phase");
        recordStep("AND Release configured browser", List.of(), AtfReportStatus.INFO);
        phase.step(AtfGherkinKeyword.AND, "Release configured browser", browser, "", AtfReportStatus.INFO);
    }

    public void skipped(String reason) {
        recordStep("BUT Invocation skipped", List.of(), AtfReportStatus.SKIP);
        phase.outcome(AtfGherkinKeyword.BUT, "Invocation skipped", reason, AtfReportStatus.SKIP);
    }

    public Outcome finish(Outcome requested) {
        if (closed) return finalOutcome;
        if (requested == Outcome.PASS && comparisons == 0) {
            failure("Missing auditable validation", new AssertionError("A UI test requires at least one reported business comparison"), null);
        }
        finalOutcome = rejected ? Outcome.FAIL : requested;
        AtfReportStatus status = AtfReportStatus.valueOf(finalOutcome.name());
        endPhase(phaseRejected ? AtfReportStatus.FAIL : AtfReportStatus.PASS);
        scenario.complete(status);
        scenario.close();
        closed = true;
        return finalOutcome;
    }

    private void recordStep(String label, List<ReportArtifactProfile.Assertions> validations, AtfReportStatus status) {
        // The published renderer represents a UI step as a request-shaped card, with no HTTP requirement.
        evidence.add(new ReportArtifactProfile.HttpExchange(label, false, false, List.of(), validations, status));
    }

    private void recordFailure(String label) {
        recordStep("THEN " + label, List.of(new ReportArtifactProfile.Assertions("Failure evidence",
                List.of(new ReportArtifactProfile.Comparison("Failure cause", false)), AtfReportStatus.FAIL)), AtfReportStatus.FAIL);
    }

    ReportArtifactProfile.Scenario inventory() {
        if (!closed) throw new IllegalStateException("An unfinished invocation has no terminal inventory");
        return new ReportArtifactProfile.Scenario(testClass, title, AtfReportStatus.valueOf(finalOutcome.name()), phases);
    }

    java.util.Map<String,Object> audit() {
        return java.util.Map.of("testClass", testClass, "method", method, "title", title,
                "outcome", finalOutcome == null ? "INCOMPLETE" : finalOutcome.name(), "events", List.copyOf(audit));
    }

    boolean hasApi() { return api; }

    boolean rejectedCaptureGap() { return rejected && missingApiBody; }

    private void startPhase(String title) {
        phaseName = title; evidence = new ArrayList<>(); phaseRejected = false; pendingActions.clear();
        phase = scenario.startPhase(title); timing = phase.measureExecution();
    }

    private void endPhase(AtfReportStatus status) {
        phases.add(new ReportArtifactProfile.Phase(phaseName, status, evidence));
        phase.complete(status); phase.close();
    }

    @Override public void close() {
        if (!closed) {
            failure("Invocation was not completed", new IllegalStateException("A report case must receive its terminal outcome"), null);
            finish(Outcome.FAIL);
        }
    }
}
