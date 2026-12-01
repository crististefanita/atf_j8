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
                result.add("API|" + exchange.path("method").asText() + '|' + exchange.path("url").asText()
                        .replaceAll("(?i)(/(?:products|carts)/)[0-9A-HJKMNP-TV-Z]{26}(?=[/?#]|$)", "$1{generated-id}"));
                comparisons(result, network.path("comparisons"), "API");
            }
        }
        return List.copyOf(result);
    }

    private static void comparisons(List<String> result, JsonNode rows, String owner) {
        for (var row : rows) {
            String name = row.path("name").asText(), value = row.path("expected").asText();
            if (name.toLowerCase(java.util.Locale.ROOT).contains("invoice")) value = value.replaceAll("INV-[A-Za-z0-9-]+", "INV-{generated}");
            if (java.util.Set.of("API product id", "API selected product belongs to search", "API cart request product",
                    "API cart contains configured line", "API order uses active cart").contains(name))
                value = value.replaceAll("(?i)\\b[0-9A-HJKMNP-TV-Z]{26}\\b", "{generated-id}");
            result.add(owner + '|' + name + '|' + value);
        }
    }
}
