package com.atf.governance.review.contract;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** Finite identifier formats and exact comparison owners; arbitrary regex programs are not policy. */
public record ParityPolicy(List<ValueRule> expectedValues, List<String> routeSegments) {
    private static final String ULID = "[0-9A-HJKMNP-TV-Z]{26}";
    public record ValueRule(String owner, String comparison, String format, String prefix) { }

    public ParityPolicy { expectedValues = List.copyOf(expectedValues); routeSegments = List.copyOf(routeSegments); }

    static ParityPolicy read(JsonNode data, String path) {
        ReviewContract.fields(data, Set.of("expectedValues", "routeSegments"), path);
        var rows = data.path("expectedValues"); var routes = data.path("routeSegments");
        if (!rows.isArray() || rows.size() > 64 || !routes.isArray() || routes.size() > 16)
            throw ReviewContract.invalid("RAG-CONTRACT-NORMALIZATION", path, "Declare bounded expectedValues and routeSegments arrays; all undeclared values remain exact.");
        var values = new ArrayList<ValueRule>(); var names = new HashSet<String>(); var segments = new ArrayList<String>();
        for (var row : rows) {
            ReviewContract.fields(row, Set.of("owner", "comparison", "format", "prefix"), path);
            String owner = ReviewContract.text(row, "owner", path), name = ReviewContract.text(row, "comparison", path);
            String format = ReviewContract.text(row, "format", path), prefix = row.path("prefix").asText("");
            if (!Set.of("UI", "API").contains(owner) || !names.add(owner + '|' + name)
                    || !Set.of("ULID", "PREFIXED_TOKEN").contains(format)
                    || format.equals("ULID") && row.has("prefix")
                    || format.equals("PREFIXED_TOKEN") && (!row.path("prefix").isTextual() || !prefix.matches("[A-Za-z][A-Za-z0-9_-]{0,15}-")))
                throw ReviewContract.invalid("RAG-CONTRACT-NORMALIZATION", path, "Use unique exact owner/name rules and finite ULID or PREFIXED_TOKEN formats with a literal prefix.");
            values.add(new ValueRule(owner, name, format, prefix));
        }
        for (var route : routes) {
            if (!route.isTextual() || !route.asText().matches("[a-z][a-z0-9-]{0,40}") || segments.contains(route.asText()))
                throw ReviewContract.invalid("RAG-CONTRACT-NORMALIZATION", path, "Name distinct literal route segments; patterns and arbitrary URLs are not route rules.");
            segments.add(route.asText());
        }
        return new ParityPolicy(values, segments);
    }

    public String expected(String owner, String name, String value) {
        for (var rule : expectedValues) if (rule.owner().equals(owner) && rule.comparison().equals(name)) {
            if (rule.format().equals("ULID")) return value.replaceAll("(?i)\\b" + ULID + "\\b", "{generated-id}");
            return value.replaceAll(Pattern.quote(rule.prefix()) + "[A-Za-z0-9-]+", rule.prefix() + "{generated}");
        }
        return value;
    }

    public String url(String value) {
        for (String segment : routeSegments)
            value = value.replaceAll("(?i)(" + Pattern.quote('/' + segment + '/') + ")" + ULID + "(?=[/?#]|$)", "$1{generated-id}");
        return value;
    }
}
