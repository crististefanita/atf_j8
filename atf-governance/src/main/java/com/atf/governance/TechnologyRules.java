package com.atf.governance;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import org.w3c.dom.Document;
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
            values.put(dependency.getKey(), version(project, "/project/dependencyManagement", dependency.getValue()));
        String reporting = xpath.evaluate("/project/properties/atf.reporting.version", project);
        var publication = MavenRules.model(Files.readString(root.resolve("lib/atf-reporting-" + reporting + ".pom")));
        if (!reporting.equals(xpath.evaluate("/project/version", publication)))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: align the selected Reporting coordinate with its physical POM.");
        values.put("Reporting", reporting);
        for (var dependency : Map.of("ExtentReports", "extentreports", "Jackson", "jackson-dataformat-yaml",
                "FreeMarker", "freemarker", "Jsoup", "jsoup").entrySet())
            values.put(dependency.getKey(), version(publication, "/project", dependency.getValue()));
        values.put("Mermaid", "Markdown");
        if (values.values().stream().anyMatch(String::isBlank))
            throw new IllegalStateException("TECH-SOURCE: Repair hint: restore an explicit selected dependency or Java release before updating the summary.");
        return Map.copyOf(values);
    }

    public static List<BoundaryRules.Finding> inspect(String markdown, Map<String,String> selected) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        List<Line> lines = operative(markdown);
        List<Line> anchors = lines.stream().filter(line -> line.depth() == 0
                && line.text().equals("<a id=\"technology-stack\"></a>")).toList();
        if (anchors.size() != 1) {
            add(findings, "Missing or repeated visible technology section", "Keep one technology-stack anchor outside examples, comments and disclosures.");
            return List.copyOf(findings);
        }
        int start = lines.indexOf(anchors.getFirst()) + 1, end = start;
        while (start < lines.size() && lines.get(start).text().isBlank()) start++;
        if (start >= lines.size() || lines.get(start).depth() != 0 || !List.of("## Technology stack", "## Tehnologii folosite").contains(lines.get(start).text())) {
            add(findings, "Technology anchor has no owning heading", "Follow the visible anchor with the localized Technology stack heading.");
            return List.copyOf(findings);
        }
        end = start + 1;
        while (end < lines.size() && !(lines.get(end).depth() == 0 && lines.get(end).text().startsWith("## "))) end++;
        List<Line> section = lines.subList(start + 1, end);
        List<Line> openings = section.stream().filter(line -> line.depth() == 0 && line.text().equals("<details>")).toList();
        List<Line> closings = section.stream().filter(line -> line.depth() == 1 && line.text().equals("</details>")).toList();
        if (openings.size() != 1 || closings.size() != 1 || section.stream().anyMatch(line -> line.depth() > 1)) {
            add(findings, "Technology table is not one closed disclosure", "Keep one unnested, default-closed technology disclosure within its own section.");
            return List.copyOf(findings);
        }
        Line opening = openings.getFirst(), closing = closings.getFirst();
        List<Line> body = section.stream().filter(line -> line.number() > opening.number() && line.number() < closing.number()).toList();
        if (body.stream().filter(line -> List.of("<summary>Technology stack — runtime, reporting and verification</summary>",
                "<summary>Tehnologii folosite — execuție, raportare și verificare</summary>").contains(line.text())).count() != 1)
            add(findings, "Missing technology disclosure label", "Label the disclosure with runtime, reporting and verification so readers can choose the detail.");
        var rows = new LinkedHashMap<String,String>();
        var owners = owners(selected);
        for (Line line : section) {
            if (!line.text().startsWith("|")) continue;
            if (!body.contains(line)) add(findings, "Table outside the technology disclosure at line " + line.number(), "Move the secondary table into its labeled disclosure.");
            String[] cells = line.text().split("\\|", -1);
            if (cells.length != 6) { add(findings, "Malformed technology row at line " + line.number(), "Keep four concise columns: technology, selection, role and declaration."); continue; }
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
        if (section.stream().anyMatch(line -> line.text().toLowerCase(java.util.Locale.ROOT).contains("allure")))
            add(findings, "An unselected reporter is advertised", "Describe the selected Reporting/ExtentReports stack and its actual owner.");
        return List.copyOf(findings);
    }

    static Map<String,String> owners(Map<String,String> selected) {
        var owners = new LinkedHashMap<String,String>();
        owners.put("Java", "pom.xml"); owners.put("Maven", "pom.xml");
        for (String module : List.of("JUnit", "Playwright", "Selenium", "Reporting"))
            owners.put(module, "atf-" + module.toLowerCase(java.util.Locale.ROOT) + "/pom.xml");
        for (String technology : List.of("ExtentReports", "Jackson", "FreeMarker", "Jsoup"))
            owners.put(technology, "lib/atf-reporting-" + selected.get("Reporting") + ".pom");
        owners.put("Mermaid", "docs/BestPractices.md");
        return Map.copyOf(owners);
    }

    public static List<BoundaryRules.Finding> orientation(String markdown) {
        List<Line> lines = operative(markdown);
        var findings = new ArrayList<BoundaryRules.Finding>();
        List<Line> headings = lines.stream().filter(line -> line.depth() == 0 && line.text().startsWith("## ")).toList();
        long titles = lines.stream().filter(line -> line.depth() == 0 && line.text().startsWith("# ")).count();
        if (titles != 1 || headings.isEmpty() || !List.of("## At a glance", "## Privire de ansamblu").contains(headings.getFirst().text())) {
            findings.add(new BoundaryRules.Finding("DOC-ORIENTATION", "README.md", "Missing first visible overview or unique title",
                    "Keep one title and an At a glance overview before the detailed sections; comments, examples and collapsed material cannot supply orientation."));
        } else {
            int begin = headings.getFirst().number(), end = headings.size() < 2 ? Integer.MAX_VALUE : headings.get(1).number();
            String overview = lines.stream().filter(line -> line.depth() == 0 && line.number() > begin && line.number() < end)
                    .map(Line::text).collect(java.util.stream.Collectors.joining(" "));
            if (List.of("JUnit", "Playwright", "Selenium", "Extent").stream().anyMatch(term -> !overview.contains(term)))
                findings.add(new BoundaryRules.Finding("DOC-ORIENTATION", "README.md", "Overview omits an execution or evidence owner",
                        "Explain the common test, both selectable browser providers and auditable Extent evidence in the visible overview."));
        }
        String visible = lines.stream().filter(line -> line.depth() == 0).map(Line::text)
                .collect(java.util.stream.Collectors.joining("\n"));
        if (!Pattern.compile("\\[(?:active feedback|feedback-ul activ)\\]\\(docs/feedback/README\\.md\\)", Pattern.CASE_INSENSITIVE).matcher(visible).find())
            findings.add(new BoundaryRules.Finding("DOC-FEEDBACK-ROUTE", "README.md", "Missing active-work navigation",
                    "Label the local feedback link as active work. Completed deliveries and ratings do not belong in that register."));
        if (!visible.contains("](docs/BestPractices.md)"))
            findings.add(new BoundaryRules.Finding("DOC-PRACTICES-ROUTE", "README.md", "Missing authoring standard",
                    "Link the local documentation and testing practices so authors can find the governing contracts from the root."));
        return List.copyOf(findings);
    }

    private static String version(Document model, String base, String artifact) throws Exception {
        var xpath = XPathFactory.newInstance().newXPath();
        String version = xpath.evaluate(base + "/dependencies/dependency[artifactId='" + artifact + "']/version", model);
        if (version.matches("\\$\\{[A-Za-z0-9_.-]+}"))
            version = xpath.evaluate("/project/properties/" + version.substring(2, version.length() - 1), model);
        return version;
    }

    private record Line(int number, String text, int depth) { }

    public static List<BoundaryRules.Finding> readingRoutes(String root, String index, List<String> guides) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        String rootLinks = routingText(root), indexLinks = routingText(index);
        if (!rootLinks.contains("](docs/README.md)"))
            findings.add(new BoundaryRules.Finding("DOC-DOCS-ROUTE", "README.md", "Missing visible documentation map",
                    "Link docs/README.md from the visible reader routes. Comments, examples and closed details cannot supply navigation. Recheck: mvn -pl atf-governance -am verify."));
        for (String guide : guides) if (!indexLinks.contains("](" + guide + ")"))
            findings.add(new BoundaryRules.Finding("DOC-GUIDE-ROUTE", "docs/README.md", "Missing visible route to " + guide,
                    "Route every maintained top-level guide to its owner in the documentation map; avoid duplicating its content. Recheck: mvn -pl atf-governance -am verify."));
        return List.copyOf(findings);
    }

    public static List<BoundaryRules.Finding> currentEvidenceRoute(String markdown, String current) {
        String path = "artifacts/reports/verification/README.md";
        String target = "../../releases/" + current + "/README.md";
        if (current != null && current.matches("[A-Za-z0-9][A-Za-z0-9_.-]{0,95}")
                && routingText(markdown).contains("](" + target + ")")) return List.of();
        return List.of(new BoundaryRules.Finding("DOC-CURRENT-EVIDENCE", path, "Missing visible route to the selected qualification",
                "Route current verification to the release selected by index.json; comments, examples and closed details cannot supply navigation. Preserve historical capture guides. Owner: "
                        + path + ". Recheck: mvn -pl atf-governance -am verify."));
    }

    private static String routingText(String markdown) {
        return operative(markdown).stream().filter(line -> line.depth() == 0).map(Line::text)
                .map(line -> line.replaceAll("`+[^`]*`+", "")).collect(java.util.stream.Collectors.joining("\n"));
    }

    private static List<Line> operative(String markdown) {
        var result = new ArrayList<Line>(); var reader = new MarkdownStructureRules();
        String fence = null; int depth = 0, number = 0;
        for (String raw : markdown.lines().toList()) {
            number++;
            String line = fence == null ? reader.visible(raw).strip() : raw.strip();
            if (fence != null) {
                if (line.matches(Pattern.quote(fence.substring(0, 1)) + "{" + fence.length() + ",}\\s*")) fence = null;
                continue;
            }
            var marker = Pattern.compile("^(`{3,}|~{3,}).*$").matcher(line);
            if (marker.matches()) { fence = marker.group(1); continue; }
            result.add(new Line(number, line, depth));
            var tags = Pattern.compile("(?i)<(/?)details\\b[^>]*>").matcher(line.replaceAll("`+[^`]*`+", ""));
            while (tags.find()) depth = Math.max(0, depth + (tags.group(1).isEmpty() ? 1 : -1));
        }
        return List.copyOf(result);
    }

    private static void add(List<BoundaryRules.Finding> findings, String observed, String hint) {
        findings.add(new BoundaryRules.Finding("DOC-TECHNOLOGY", "README.md", observed, hint));
    }
}
