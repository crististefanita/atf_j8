package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.xml.xpath.XPathFactory;

/** Binds the public technology summary to selected project and published dependency models. */
public final class TechnologyRules {
    private TechnologyRules() { }

    public static Map<String,String> selected(Path root) throws Exception {
        var project = MavenRules.model(Files.readString(root.resolve("pom.xml")));
        var xpath = XPathFactory.newInstance().newXPath();
        var values = new LinkedHashMap<String,String>();
        values.put("Java", xpath.evaluate("/project/properties/maven.compiler.release", project));
        values.put("Maven", "reactor");
        for (var dependency : Map.of("JUnit", "junit-jupiter", "Playwright", "playwright", "Selenium", "selenium-java").entrySet())
            values.put(dependency.getKey(), xpath.evaluate("/project/dependencyManagement/dependencies/dependency[artifactId='" + dependency.getValue() + "']/version", project));
        values.computeIfPresent("JUnit", (key, value) -> value.equals("${junit.version}")
                ? project.getElementsByTagName("junit.version").item(0).getTextContent() : value);
        String reporting = xpath.evaluate("/project/properties/atf.reporting.version", project);
        var publication = MavenRules.model(Files.readString(root.resolve("lib/atf-reporting-" + reporting + ".pom")));
        if (!reporting.equals(xpath.evaluate("/project/version", publication)))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: align the selected Reporting coordinate with its physical POM.");
        values.put("Reporting", reporting);
        values.put("ExtentReports", xpath.evaluate("/project/dependencies/dependency[artifactId='extentreports']/version", publication));
        values.put("Mermaid", "Markdown");
        if (values.values().stream().anyMatch(String::isBlank))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: restore an explicit selected dependency or Java release before updating the summary.");
        return Map.copyOf(values);
    }

    public static List<BoundaryRules.Finding> inspect(String markdown, Map<String,String> selected) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        String anchor = "<a id=\"technology-stack\"></a>";
        int start = markdown.indexOf(anchor);
        if (start < 0) return List.of(new BoundaryRules.Finding("DOC-TECHNOLOGY", "README.md", "Missing technology section",
                "Add the technology-stack section with the selected Java, build, runner, browser, renderer and documentation technologies."));
        String section = markdown.substring(start + anchor.length());
        int next = section.indexOf("\n## ", section.indexOf("\n## ") + 1);
        if (next >= 0) section = section.substring(0, next);
        var rows = new LinkedHashMap<String,String>();
        var owners = owners(selected);
        for (String line : section.lines().toList()) {
            if (!line.startsWith("|")) continue;
            String[] cells = line.split("\\|", -1);
            if (cells.length != 6) continue;
            String name = cells[1].replace("`", "").strip();
            if (!selected.containsKey(name)) {
                if (!name.isEmpty() && !name.matches("[-: ]+") && !List.of("Technology", "Tehnologie").contains(name))
                    add(findings, "No selected source for " + name, "Add an explicit source binding before advertising another technology in the public stack.");
                continue;
            }
            if (rows.put(name, cells[2].replace("`", "").strip()) != null)
                add(findings, name + " occurs more than once", "Keep one concise, source-backed row per selected technology.");
            if (cells[3].isBlank() || !cells[4].matches(".*\\[[^\\]]+\\]\\([^)]+\\).*"))
                add(findings, name + " has no role or owner", "Explain why the technology is used and link to the responsible project source.");
            else if (!cells[4].contains("](" + owners.get(name) + ")"))
                add(findings, name + " points to another owner", "Link this technology to " + owners.get(name) + "; a valid but unrelated link does not establish ownership.");
        }
        selected.forEach((name, version) -> {
            if (!version.equals(rows.get(name))) add(findings, name + ": expected " + version + ", found " + rows.get(name),
                    "Read the selected POM value; update both language editions together. Do not describe the published renderer as a copied implementation.");
        });
        if (section.toLowerCase(java.util.Locale.ROOT).contains("allure"))
            add(findings, "An unselected reporter is advertised", "Describe the selected Reporting/ExtentReports stack and its actual owner.");
        return List.copyOf(findings);
    }

    static Map<String,String> owners(Map<String,String> selected) {
        return Map.of("Java", "atf-core/README.md", "Maven", "pom.xml", "JUnit", "atf-junit/README.md",
                "Playwright", "atf-playwright/README.md", "Selenium", "atf-selenium/README.md",
                "Reporting", "atf-reporting/README.md", "ExtentReports", "lib/atf-reporting-" + selected.get("Reporting") + ".pom",
                "Mermaid", "docs/Architecture.md");
    }

    private static void add(List<BoundaryRules.Finding> findings, String observed, String hint) {
        findings.add(new BoundaryRules.Finding("DOC-TECHNOLOGY", "README.md", observed, hint));
    }
}
