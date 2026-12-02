package com.atf.governance.evidence;

import atf.governance.evidence.CanonicalFiles.RequiredDirectory;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** Required execution owners are project policy; canonical and nonempty admission is shared. */
public final class SourceOwnerProfile {
    public static final List<String> APPLICATION_MODULES = List.of("atf-core", "atf-api", "atf-ui", "atf-playwright",
            "atf-selenium", "atf-reporting", "atf-junit", "atf-shop");
    private SourceOwnerProfile() { }

    public static List<RequiredDirectory> currentApplication() {
        var roots = main(APPLICATION_MODULES);
        roots.add(java("atf-shop/src/test/java"));
        for (String provider : List.of("playwright", "selenium")) roots.add(services("atf-" + provider));
        return List.copyOf(roots);
    }

    public static List<RequiredDirectory> selectedEvidence(String scope) {
        var modules = new ArrayList<>(List.of("atf-core", "atf-reporting"));
        if (!scope.equals("reporting-component")) modules.addAll(List.of("atf-api", "atf-ui", "atf-junit", "atf-shop", "atf-" + scope));
        var roots = main(modules);
        roots.add(java((scope.equals("reporting-component") ? "atf-reporting" : "atf-shop") + "/src/test/java"));
        if (!scope.equals("reporting-component")) roots.add(services("atf-" + scope));
        return List.copyOf(roots);
    }

    private static ArrayList<RequiredDirectory> main(List<String> modules) {
        return new ArrayList<>(modules.stream().map(module -> java(module + "/src/main/java")).toList());
    }

    private static RequiredDirectory java(String path) { return new RequiredDirectory(path, Set.of(".java")); }

    private static RequiredDirectory services(String module) { return new RequiredDirectory(module + "/src/main/resources/META-INF/services", Set.of()); }
}
