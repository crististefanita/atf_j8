package com.atf.reporting;

import com.atf.core.NetworkValidation;
import atf.reporting.api.ReportAuthMethod;
import atf.reporting.api.ReportAuthObservation;
import atf.reporting.api.ReportAuthSource;
import atf.reporting.api.ReportRequest;
import atf.reporting.api.ReportResponse;
import atf.reporting.api.ReportTransportProvenance;
import atf.reporting.api.evidence.ReportBodyAvailability;
import atf.reporting.api.request.ReportRequestHeaders;
import atf.reporting.contract.AtfAssertion;
import atf.reporting.contract.AtfReportStatus;
import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Projects observed traffic into the published renderer, without manufacturing headers or replay. */
final class ReportApiMapper {
    private ReportApiMapper() { }

    static UiApiValidationEvidence map(List<NetworkValidation> validations) {
        return new UiApiValidationEvidence(List.of(), validations.stream().map(ReportApiMapper::exchange).toList());
    }

    private static UiApiValidationEvidence.Exchange exchange(NetworkValidation validation) {
        var observed = validation.exchange();
        var request = ReportRequest.builder(observed.method(), observed.url().getRawPath())
                .headers(ReportRequestHeaders.observed(Map.of()))
                .authProfile("browser-observation")
                .authentication(new ReportAuthObservation(ReportAuthMethod.OTHER_UNKNOWN, ReportAuthSource.NONE))
                .body(observed.requestJson(), availability(observed.requestJson(), observed.requestCaptured())).build();
        var duration = Duration.ofNanos(observed.elapsedNanos());
        var response = new ReportResponse(observed.status(), observed.responseJson(), Map.of("content-type", observed.contentType()),
                duration, observed.url().toString(), availability(observed.responseJson(), observed.responseCaptured()));
        var execution = new ReportExecutionEvidence(response, 1, duration, List.of(), List.of(), request, ReportTransportProvenance.LIVE_HTTP);
        return new UiApiValidationEvidence.Exchange(execution, validation.comparisons().stream()
                .map(row -> new AtfAssertion(row.name(), row.expected(), row.actual(), row.passed())).toList(),
                validation.passed() ? AtfReportStatus.PASS : AtfReportStatus.FAIL);
    }

    private static ReportBodyAvailability availability(String body, boolean captured) {
        if (body.isBlank()) {
            return ReportBodyAvailability.ABSENT;
        }
        return captured ? ReportBodyAvailability.AVAILABLE : ReportBodyAvailability.NOT_CAPTURED;
    }
}
