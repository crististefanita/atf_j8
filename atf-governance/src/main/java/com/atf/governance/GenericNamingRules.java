package com.atf.governance;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Keeps reusable source identities independent of a numbered project checkout. */
public final class GenericNamingRules {
    private static final Pattern NUMBERED = Pattern.compile("(?i)(?<![\\w.-])(?:atf[._/\\\\ -]+)?j\\d+(?![a-z0-9])");
    private GenericNamingRules() { }

    public static List<BoundaryRules.Finding> inspect(String path, String text) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        String identityText = path.endsWith(".md") ? text.replaceAll("https?://[^\\s)]+", "") : text;
        for (String subject : List.of(path, identityText)) {
            var match = NUMBERED.matcher(subject);
            if (match.find()) findings.add(new BoundaryRules.Finding("GENERIC-IDENTITY", path, match.group(),
                    "Use com.atf.<owner>, com.atf Maven coordinates and generic document titles. Keep checkout identity outside reusable sources; preserve third-party publication provenance."));
        }
        return List.copyOf(findings);
    }
}
