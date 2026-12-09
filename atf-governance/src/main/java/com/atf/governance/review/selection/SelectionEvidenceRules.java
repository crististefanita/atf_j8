package com.atf.governance.review.selection;

import atf.governance.evidence.OrderedExecutionEvidence;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** An engine report must retain the exact named selection, including its lifecycle measurements. */
public final class SelectionEvidenceRules {
    private SelectionEvidenceRules() { }

    public static List<String> inspect(JsonNode audit, JsonNode timings, Set<String> identities) {
        var findings = new ArrayList<String>();
        var auditOrder = new ArrayList<String>();
        for (var test : audit.path("cases")) auditOrder.add(test.path("testClass").asText() + '#' + test.path("method").asText());
        var invocationOrder = new ArrayList<String>();
        if (!timings.path("engine").equals(audit.path("engine")) || !timings.path("clock").asText().equals("System.nanoTime"))
            findings.add("Lifecycle engine or monotonic clock is missing");
        int schema = schemaVersion(timings);
        if (schema != 1 && schema != 2) findings.add("Unsupported lifecycle schema");
        for (var invocation : timings.path("invocations")) {
            String identity = invocation.path("identity").asText();
            invocationOrder.add(identity);
            // Measured prepared-cache acquisition reached 74.097 s cold and 44.545 s warm on the qualified host.
            // These scoped ceilings provide observed headroom, not universal host speed guarantees.
            bounded(invocation, "acquireMillis", invocationOrder.size() == 1 ? 90_000 : 60_000, findings);
            // Preparation can contain multiple application operations; it is measured separately from startup.
            bounded(invocation, "prepareMillis", Double.MAX_VALUE, findings);
            bounded(invocation, "releaseMillis", 90_000, findings);
            if ((schema == 2 || invocation.has("releaseStatus")) && !invocation.path("releaseStatus").asText().equals("RELEASED"))
                findings.add("releaseStatus must establish owned browser release for " + identity);
        }
        for (var finding : OrderedExecutionEvidence.inspect(identities, auditOrder, invocationOrder, SelectionEvidenceRules::localIdentity))
            findings.add(selectionDiagnostic(finding));
        bounded(timings, "reportOpenMillis", 30_000, findings);
        bounded(timings, "reportCloseMillis", 60_000, findings);
        return findings.stream().map(finding -> "RAG-SELECTION-LIFECYCLE: Repair hint: " + finding
                + "; preserve the exact engine report, every invocation and original measured phase. Investigate host/SDK costs before changing a budget. Owner: atf-junit. Recheck: mvn -pl atf-governance -am verify.").toList();
    }

    private static String selectionDiagnostic(OrderedExecutionEvidence.Finding finding) {
        return switch (finding) {
            case DUPLICATE_AUDIT -> "Duplicate audit identity";
            case AUDIT_SELECTION -> "Audit selection differs from native contract";
            case DUPLICATE_INVOCATION -> "Duplicate lifecycle identity";
            case INVOCATION_SELECTION -> "Lifecycle selection differs from native contract";
            case INVOCATION_ORDER -> "Lifecycle order differs from original audit case order";
        };
    }

    public static int schemaVersion(JsonNode timings) {
        var version = timings.path("schemaVersion");
        if (version.isMissingNode()) return 1;
        return version.isIntegralNumber() && version.canConvertToInt() ? version.intValue() : 0;
    }

    private static String localIdentity(String identity) {
        int method = identity.indexOf('#');
        return identity.substring(identity.lastIndexOf('.', method < 0 ? identity.length() : method) + 1);
    }

    private static void bounded(JsonNode object, String field, double maximum, List<String> findings) {
        var value = object.path(field); double number = value.asDouble(Double.NaN);
        if (!value.isNumber() || !Double.isFinite(number) || number < 0 || number > maximum)
            findings.add(field + (maximum == Double.MAX_VALUE ? " must be a finite nonnegative measured duration" : " must be a finite measured duration in 0.." + (long)maximum + " ms"));
    }
}
