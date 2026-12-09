package com.atf.governance.review.contract;

import com.fasterxml.jackson.databind.JsonNode;
import java.util.ArrayList;
import java.util.List;

/** Compares authored contracts, retaining generated identities within their own invocation. */
public final class EngineParity {
    private EngineParity() { }

    public static List<String> signature(JsonNode audit, ParityPolicy policy) {
        var result = new ArrayList<String>();
        for (var test : audit.path("cases")) for (var event : test.path("events")) {
            result.add(event.path("phase").asText() + '|' + event.path("kind").asText() + '|' + event.path("title").asText());
            comparisons(result, event.path("comparisons"), "UI", policy);
            for (var network : event.path("exchanges")) {
                var exchange = network.path("exchange");
                result.add("API|" + exchange.path("method").asText() + '|' + policy.url(exchange.path("url").asText()));
                comparisons(result, network.path("comparisons"), "API", policy);
            }
        }
        return List.copyOf(result);
    }

    private static void comparisons(List<String> result, JsonNode rows, String owner, ParityPolicy policy) {
        for (var row : rows) {
            String name = row.path("name").asText(), value = row.path("expected").asText();
            result.add(owner + '|' + name + '|' + policy.expected(owner, name, value));
        }
    }
}
