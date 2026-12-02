package com.atf.governance.review;

import java.util.List;

/** Planning is read-only: an operator retains validated bundles before removing obsolete outputs. */
public final class ReleasePolicy {
    public record Release(String id, String capturedAt, boolean verified) { }
    private ReleasePolicy() { }

    public static List<String> retain(List<Release> releases) {
        if (releases.isEmpty()) throw new IllegalArgumentException("RAG-RETENTION: Repair hint: qualify a nonempty candidate population before selecting the final cohort.");
        try {
            return atf.governance.evidence.CohortRules.retain(releases.stream().map(release ->
                    new atf.governance.evidence.CohortRules.Capture(release.id(), release.capturedAt(), release.verified())).toList(),
                    1, java.util.regex.Pattern.compile("[a-z0-9][a-z0-9-]{2,79}"));
        } catch (IllegalArgumentException invalid) {
            throw new IllegalArgumentException("RAG-RETENTION: Repair hint: verify unique immutable candidates before planning rotation; preserve failed runs separately.", invalid);
        }
    }
}