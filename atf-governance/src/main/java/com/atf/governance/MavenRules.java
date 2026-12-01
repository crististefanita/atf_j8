package com.atf.governance;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

/** Checks declared production edges, including scopes that an import scan cannot observe. */
public final class MavenRules {
    private static final Map<String,List<String>> EDGES = Map.ofEntries(
            Map.entry("atf-core", List.of()),
            Map.entry("atf-api", List.of("atf-core")),
            Map.entry("atf-ui", List.of("atf-core", "atf-api")),
            Map.entry("atf-playwright", List.of("atf-ui")),
            Map.entry("atf-selenium", List.of("atf-ui")),
            Map.entry("atf-reporting", List.of("atf-core")),
            Map.entry("atf-junit", List.of("atf-ui", "atf-reporting")),
            Map.entry("atf-shop", List.of("atf-ui")),
            Map.entry("atf-rag", List.of("atf-api", "atf-reporting")),
            Map.entry("atf-tests", List.of("atf-ui")),
            Map.entry("atf-governance", List.of("atf-core")));
    private MavenRules() { }

    public static List<BoundaryRules.Finding> runnerMemory(String xml) throws Exception {
        var document = model(xml);
        var xpath = javax.xml.xpath.XPathFactory.newInstance().newXPath();
        String expression = "/project/build/pluginManagement/plugins/plugin[artifactId='maven-surefire-plugin']/configuration";
        String args = xpath.evaluate(expression + "/argLine", document).strip();
        String heap = xpath.evaluate("/project/properties/atf.test.heap.max", document).strip();
        var limits = java.util.Arrays.stream(args.split("\\s+")).filter(value -> value.startsWith("-Xmx")).toList();
        boolean bounded = limits.size() == 1;
        if (bounded) {
            String value = limits.getFirst().substring(4).replace("${atf.test.heap.max}", heap).toLowerCase(java.util.Locale.ROOT);
            bounded = value.matches("[0-9]{1,6}m") && Long.parseLong(value.substring(0, value.length() - 1)) >= 128
                    && Long.parseLong(value.substring(0, value.length() - 1)) <= 512;
        }
        if (bounded && "1".equals(xpath.evaluate(expression + "/forkCount", document))) return List.of();
        return List.of(new BoundaryRules.Finding("JUNIT-MEMORY", "pom.xml", "Unbounded or competing test forks",
                "Declare one effective -Xmx of 128m..512m and forkCount 1; retain the bounded shared JVM policy instead of relying on the machine default."));
    }

    public static List<BoundaryRules.Finding> inspect(String module, String xml) throws Exception {
        var document = model(xml);
        var findings = new ArrayList<BoundaryRules.Finding>();
        var nodes = document.getElementsByTagName("dependency");
        for (int index = 0; index < nodes.getLength(); index++) {
            var dependency = (Element)nodes.item(index);
            String group = child(dependency, "groupId"), artifact = child(dependency, "artifactId"), scope = child(dependency, "scope");
            boolean production = scope.isEmpty() || scope.equals("compile") || scope.equals("runtime");
            String repair = null;
            if (group.equals("com.atf") && production && !EDGES.getOrDefault(module, List.of()).contains(artifact))
                repair = "Keep production dependencies within the documented owner graph; application helpers depend only on atf-ui.";
            if (group.equals("org.testng") || group.equals("junit") || group.equals("org.junit.vintage"))
                repair = "Use JUnit Jupiter only; remove the retired runner or Vintage engine from every scope.";
            if ((group.equals("org.junit.jupiter") || group.equals("org.junit.platform")) && production
                    && !(module.equals("atf-junit") && artifact.equals("junit-jupiter-api")))
                repair = "Only atf-junit exports the Jupiter API. Keep engines, launchers and all other JUnit dependencies in test scope.";
            if (group.equals("com.microsoft.playwright") && !module.equals("atf-playwright")
                    || group.equals("org.seleniumhq.selenium") && !module.equals("atf-selenium"))
                repair = "Declare browser SDKs only at their provider; application tests select provider modules in test scope.";
            if (group.equals("atf.api") && artifact.equals("atf-reporting") && production && !module.equals("atf-reporting"))
                repair = "Consume the renderer through atf-reporting; direct verification dependencies belong in test scope.";
            if (repair != null) findings.add(new BoundaryRules.Finding("MAVEN-OWNER", module + "/pom.xml",
                    group + ':' + artifact + ':' + (scope.isEmpty() ? "compile" : scope), repair));
        }
        return List.copyOf(findings);
    }

    static org.w3c.dom.Document model(String xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
    }

    private static String child(Element parent, String tag) {
        for (var node = parent.getFirstChild(); node != null; node = node.getNextSibling())
            if (node instanceof Element element && element.getTagName().equals(tag)) return element.getTextContent().strip();
        return "";
    }
}
