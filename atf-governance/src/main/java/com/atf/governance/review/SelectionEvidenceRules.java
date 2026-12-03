package com.atf.governance.review;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** An engine report must retain the exact named selection, including its lifecycle measurements. */
public final class SelectionEvidenceRules {
    private SelectionEvidenceRules() { }

    public static List<String> inspect(JsonNode audit, JsonNode timings, Set<String> identities) {
        var findings = new ArrayList<String>();
        var expected = new HashSet<String>();
        for (String identity : identities) expected.add(localIdentity(identity));
        var observed = new HashSet<String>();
        var originalOrder = new ArrayList<String>();
        for (var test : audit.path("cases")) {
            String identity = localIdentity(test.path("testClass").asText() + '#' + test.path("method").asText());
            originalOrder.add(identity);
            if (!observed.add(identity))
                findings.add("Duplicate audit identity");
        }
        if (!observed.equals(expected) || observed.size() != identities.size()) findings.add("Audit selection differs from native contract");
        var measured = new HashSet<String>();
        var measuredOrder = new ArrayList<String>();
        if (!timings.path("engine").equals(audit.path("engine")) || !timings.path("clock").asText().equals("System.nanoTime"))
            findings.add("Lifecycle engine or monotonic clock is missing");
        int schema = schemaVersion(timings);
        if (schema != 1 && schema != 2) findings.add("Unsupported lifecycle schema");
        for (var invocation : timings.path("invocations")) {
            String identity = invocation.path("identity").asText();
            if (!measured.add(identity)) findings.add("Duplicate lifecycle identity");
            measuredOrder.add(localIdentity(identity));
            // Measured prepared-cache acquisition reached 74.097 s cold and 44.545 s warm on the qualified host.
            // These scoped ceilings provide observed headroom, not universal host speed guarantees.
            bounded(invocation, "acquireMillis", measuredOrder.size() == 1 ? 90_000 : 60_000, findings);
            // Preparation can contain multiple application operations; it is measured separately from startup.
            bounded(invocation, "prepareMillis", Double.MAX_VALUE, findings);
            bounded(invocation, "releaseMillis", 90_000, findings);
            if ((schema == 2 || invocation.has("releaseStatus")) && !invocation.path("releaseStatus").asText().equals("RELEASED"))
                findings.add("releaseStatus must establish owned browser release for " + identity);
        }
        if (!measured.equals(identities)) findings.add("Lifecycle selection differs from native contract");
        if (!measuredOrder.equals(originalOrder)) findings.add("Lifecycle order differs from original audit case order");
        bounded(timings, "reportOpenMillis", 30_000, findings);
        bounded(timings, "reportCloseMillis", 60_000, findings);
        return findings.stream().map(finding -> "RAG-SELECTION-LIFECYCLE: Repair hint: " + finding
                + "; preserve the exact engine report, every invocation and original measured phase. Investigate host/SDK costs before changing a budget. Owner: atf-junit. Recheck: mvn -pl atf-governance -am verify.").toList();
    }

    static int schemaVersion(JsonNode timings) {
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
