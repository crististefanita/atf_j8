package com.atf.governance;

import atf.governance.markdown.MarkdownSource;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Binds the public technology summary to selected project and published dependency models. */
public final class TechnologyRules {
    private TechnologyRules() { }

    public static Map<String,String> selected(Path root) throws Exception {
        var project = atf.governance.maven.MavenProject.read(root.resolve("pom.xml"));
        var values = new LinkedHashMap<String,String>();
        values.put("Java", project.properties().getOrDefault("maven.compiler.release", ""));
        values.put("Maven", "reactor");
        for (var dependency : Map.of("JUnit", "junit-jupiter", "Playwright", "playwright", "Selenium", "selenium-java").entrySet())
            values.put(dependency.getKey(), atf.governance.maven.MavenDependencyRules.selectedVersion(project, atf.governance.maven.MavenProject.DependencyRegion.MANAGED, "*", dependency.getValue()));
        String reporting = project.properties().getOrDefault("atf.reporting.version", "");
        var publication = atf.governance.maven.MavenProject.read(root.resolve("lib/atf-reporting-" + reporting + ".pom"));
        if (!reporting.equals(publication.version()))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: align the selected Reporting coordinate with its physical POM.");
        values.put("Reporting", reporting);
        for (var dependency : Map.of("ExtentReports", "extentreports", "Jackson", "jackson-dataformat-yaml",
                "FreeMarker", "freemarker", "Jsoup", "jsoup").entrySet())
            values.put(dependency.getKey(), atf.governance.maven.MavenDependencyRules.selectedVersion(publication, atf.governance.maven.MavenProject.DependencyRegion.DIRECT, "*", dependency.getValue()));
        values.put("Mermaid", "Markdown");
        if (values.values().stream().anyMatch(String::isBlank))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: restore an explicit selected dependency or Java release before updating the summary.");
        return Map.copyOf(values);
    }

    public static List<BoundaryRules.Finding> inspect(String markdown, Map<String,String> selected) {
        return adapt("README.md", atf.governance.documentation.profiled.TechnologyOverviewRules.inspect(
                MarkdownSource.parse(markdown), selected, owners(selected), GovernanceProfiles.TECHNOLOGY));
    }

    static Map<String,String> owners(Map<String,String> selected) {
        var owners = new LinkedHashMap<String,String>();
        owners.put("Java", "pom.xml"); owners.put("Maven", "pom.xml");
        for (String module : List.of("JUnit", "Playwright", "Selenium", "Reporting"))
            owners.put(module, "atf-" + module.toLowerCase(java.util.Locale.ROOT) + "/pom.xml");
        for (String technology : List.of("ExtentReports", "Jackson", "FreeMarker", "Jsoup"))
            owners.put(technology, "lib/atf-reporting-" + selected.get("Reporting") + ".pom");
        owners.put("Mermaid", "docs/architecture/BestPractices.md");
        return Map.copyOf(owners);
    }

    public static List<BoundaryRules.Finding> orientation(String markdown) {
        var source = MarkdownSource.parse(markdown);
        var checks = new ArrayList<>(atf.governance.documentation.profiled.TechnologyOverviewRules.orientation(source, GovernanceProfiles.ORIENTATION));
        checks.addAll(atf.governance.documentation.profiled.TechnologyOverviewRules.routes(source, List.of(
                new atf.governance.documentation.profiled.TechnologyOverviewRules.Route("docs/feedback/README.md", "active feedback|feedback-ul activ",
                        "DOC-FEEDBACK-ROUTE", "Missing active-work navigation", "Label the local feedback link as active work; completed deliveries and ratings do not belong in that register."),
                route("docs/architecture/BestPractices.md", "DOC-PRACTICES-ROUTE", "Missing authoring standard", "Link the local documentation and testing practices."))));
        return adapt("README.md", checks);
    }

    public static List<BoundaryRules.Finding> readingRoutes(String root, String index, List<String> guides) {
        var findings = new ArrayList<>(adapt("README.md", atf.governance.documentation.profiled.TechnologyOverviewRules.routes(
                MarkdownSource.parse(root), List.of(route("docs/README.md", "DOC-DOCS-ROUTE", "Missing visible documentation map",
                        "Link docs/README.md from visible reader routes; comments, examples and closed details cannot supply navigation.")))));
        var routes = guides.stream().map(guide -> route(guide, "DOC-GUIDE-ROUTE", "Missing visible route to " + guide,
                "Route every maintained top-level guide to its owner in the documentation map.")).toList();
        findings.addAll(adapt("docs/README.md", atf.governance.documentation.profiled.TechnologyOverviewRules.routes(MarkdownSource.parse(index), routes)));
        return List.copyOf(findings);
    }

    public static List<BoundaryRules.Finding> currentEvidenceRoute(String markdown, String current) {
        if (current == null || !current.matches("[A-Za-z0-9][A-Za-z0-9_.-]{0,95}"))
            return List.of(new BoundaryRules.Finding("DOC-CURRENT-EVIDENCE", "artifacts/releases/README.md", "Invalid selected qualification",
                    "Select the newest retained dated release before checking its visible route."));
        return adapt("artifacts/releases/README.md", atf.governance.documentation.profiled.TechnologyOverviewRules.routes(MarkdownSource.parse(markdown),
                List.of(route(current + "/README.md", "DOC-CURRENT-EVIDENCE", "Missing visible route to the selected qualification",
                        "Route the catalog to the newest retained dated release; preserve historical capture guides."))));
    }

    private static atf.governance.documentation.profiled.TechnologyOverviewRules.Route route(String target, String code, String observed, String hint) {
        return new atf.governance.documentation.profiled.TechnologyOverviewRules.Route(target, null, code, observed, hint);
    }

    private static List<BoundaryRules.Finding> adapt(String path, List<atf.governance.markdown.MarkdownChecks.Check> checks) {
        return checks.stream().map(check -> new BoundaryRules.Finding(check.code(), path, check.observed(), check.hint()
                + " Owner: " + path + ". Recheck: " + ConsumerGovernancePolicy.RECHECK + ".")).toList();
    }
}
