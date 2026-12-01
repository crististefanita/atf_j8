package com.atf.rag;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Compares authored contracts, retaining generated identities within their own invocation. */
public final class EngineParity {
    private EngineParity() { }

    public static List<String> signature(JsonNode audit) {
        var result = new ArrayList<String>();
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            result.add(event.path("phase").asText() + '|' + event.path("kind").asText() + '|' + event.path("title").asText());
            comparisons(result, event.path("comparisons"), "UI");
            for (var network : event.path("exchanges")) {
                var exchange = network.path("exchange");
                result.add("API|" + exchange.path("method").asText() + '|' + normalize(exchange.path("url").asText()));
                comparisons(result, network.path("comparisons"), "API");
            }
        }
        return List.copyOf(result);
    }

    private static void comparisons(List<String> result, JsonNode rows, String owner) {
        for (var row : rows) result.add(owner + '|' + row.path("name").asText() + '|' + normalize(row.path("expected").asText()));
    }

    private static String normalize(String value) {
        return value.replaceAll("INV-[A-Za-z0-9-]+", "INV-{generated}")
                .replaceAll("\\b[0-9A-HJKMNP-TV-Z]{26}\\b", "{generated-id}");
    }
}
