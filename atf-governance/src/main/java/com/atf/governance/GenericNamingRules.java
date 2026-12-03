package com.atf.governance;

import java.util.List;
import java.util.regex.Pattern;

/** Keeps reusable source identities independent of a numbered project checkout. */
public final class GenericNamingRules {
    private static final Pattern NUMBERED = Pattern.compile("(?i)(?<![\\w.-])(?:atf[._/\\\\ -]+)?j\\d+(?![a-z0-9])");
    private GenericNamingRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String text) {
        return atf.governance.documentation.profiled.TextIdentityRules.inspect(path, text, NUMBERED, path.endsWith(".md")).stream()
                .map(identity -> new BoundaryRules.Finding("GENERIC-IDENTITY", path, identity,
                        "Use com.atf.<owner>, com.atf Maven coordinates and generic document titles. Keep checkout identity outside reusable sources; preserve third-party publication provenance.")).toList();
    }
}
