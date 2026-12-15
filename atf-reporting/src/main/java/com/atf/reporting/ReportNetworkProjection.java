package com.atf.reporting;

import atf.reporting.model.ReportExecutionEvidence;
import atf.reporting.ui.UiExtentReportSession;
import atf.reporting.ui.network.ReportNetworkInspector;
import atf.reporting.ui.validation.UiApiValidationEvidence;
import com.atf.core.audit.UiAuditEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;

/** Indexes the observations already owned by the phase's validation checkpoints. */
final class ReportNetworkProjection {
    static final String TITLE = "Network Inspector";
    private final TreeMap<Long, ReportExecutionEvidence> observations = new TreeMap<>();
    private final List<ReportNetworkInspector.Step> steps = new ArrayList<>();

    void record(UiAuditEvent event, UiApiValidationEvidence api, int uiAssertions, boolean passed) {
        if (api.exchanges().isEmpty()) {
            return;
        }
        var checkpoint = new ArrayList<ReportExecutionEvidence>();
        int assertions = uiAssertions;
        for (int index = 0; index < api.exchanges().size(); index++) {
            var exchange = api.exchanges().get(index);
            long sequence = event.exchanges().get(index).exchange().sequence();
            observations.putIfAbsent(sequence, exchange.evidence());
            checkpoint.add(exchange.evidence());
            assertions += exchange.assertions().size();
        }
        steps.add(new ReportNetworkInspector.Step("THEN", event.title(), assertions, passed, checkpoint));
    }

    boolean hasObservations() {
        return !observations.isEmpty();
    }

    Summary publish(UiExtentReportSession.UiPhase phase) {
        var exchanges = List.copyOf(observations.values());
        phase.networkInspector(TITLE, exchanges, steps);
        var index = ReportNetworkInspector.aggregate(exchanges, steps);
        var signatures = index.signatures().stream()
                .map(item -> new Signature(item.method(), item.route(), item.count(), item.statuses())).toList();
        return new Summary(index.observations(), signatures);
    }

    record Summary(int exchanges, List<Signature> signatures) { }

    record Signature(String method, String route, int count, List<Integer> statuses) { }
}
