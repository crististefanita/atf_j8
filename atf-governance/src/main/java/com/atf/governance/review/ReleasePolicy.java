package com.atf.governance.review;

import java.util.Comparator;
import java.util.List;

/** Planning is read-only: an operator retains validated bundles before removing obsolete outputs. */
public final class ReleasePolicy {
    public record Release(String id, String capturedAt, boolean verified) { }
    private ReleasePolicy() { }

    public static List<String> retain(List<Release> releases) {
        if (releases.isEmpty() || releases.stream().anyMatch(release -> !release.verified() || !release.id().matches("[a-z0-9][a-z0-9-]{2,79}")))
            throw new IllegalArgumentException("RAG-RETENTION: Repair hint: verify every candidate before planning rotation; preserve failed runs separately.");
        if (releases.stream().map(Release::id).distinct().count() != releases.size())
            throw new IllegalArgumentException("RAG-RETENTION: Repair hint: retain unique immutable release identifiers.");
        releases.forEach(release -> java.time.Instant.parse(release.capturedAt()));
        return releases.stream().sorted(Comparator.comparing((Release release) -> java.time.Instant.parse(release.capturedAt())).reversed()
                .thenComparing(Release::id)).limit(1).map(Release::id).toList();
    }
}
