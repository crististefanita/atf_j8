package com.atf.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.util.Locale;
import java.util.Set;

/** Bounded JSON handling keeps private fields out of browser evidence at capture time. */
public final class JsonEvidence {
    private static final int MAX_BYTES = 262_144;
    private static final ObjectMapper MAPPER = new ObjectMapper(com.fasterxml.jackson.core.JsonFactory.builder()
            .streamReadConstraints(com.fasterxml.jackson.core.StreamReadConstraints.builder().maxNestingDepth(64).maxStringLength(MAX_BYTES).build())
            .enable(com.fasterxml.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
    private static final Set<String> PRIVATE = Set.of("password", "email", "phone", "firstname", "lastname",
            "address", "street", "city", "state", "postalcode", "dob", "dateofbirth", "authorization",
            "token", "accesstoken", "refreshtoken", "ipaddress", "cookie", "setcookie");

    private JsonEvidence() { }

    public static boolean privateName(String name) {
        String key = name.replaceAll("[^A-Za-z]", "").toLowerCase(Locale.ROOT);
        String scoped = key.replaceFirst("^(?:billing|shipping|guest|customer)", "");
        return PRIVATE.contains(key) || PRIVATE.contains(scoped) || key.endsWith("password")
                || Set.of("secret", "apikey", "clientsecret", "bearer").contains(key);
    }

    public static ObjectNode object() { return MAPPER.createObjectNode(); }

    public static String write(Object value) {
        try { return MAPPER.writeValueAsString(value); }
        catch (com.fasterxml.jackson.core.JsonProcessingException invalid) { throw new IllegalArgumentException("Cannot serialize evidence"); }
    }

    public static JsonNode read(String value) {
        if (value == null || value.length() > MAX_BYTES) throw new IllegalArgumentException("JSON input exceeds the capture budget");
        try {
            JsonNode result = MAPPER.readTree(value);
            if (result == null) throw new IllegalArgumentException("JSON input is empty");
            return result;
        } catch (com.fasterxml.jackson.core.JsonProcessingException invalid) {
            throw new IllegalArgumentException("Input is not valid bounded JSON");
        }
    }

    public static String sanitized(String value) {
        if (value == null || value.isBlank()) return "";
        try {
            JsonNode node = read(value).deepCopy(); redact(node);
            return node.toString();
        } catch (IllegalArgumentException unavailable) {
            return "{\"capture\":\"unavailable\",\"reason\":\"invalid-or-oversized-json\"}";
        }
    }

    private static void redact(JsonNode node) {
        if (node instanceof ObjectNode object) {
            var names = new java.util.ArrayList<String>(); object.fieldNames().forEachRemaining(names::add);
            for (String name : names) {
                String key = name.replaceAll("[^A-Za-z]", "").toLowerCase(Locale.ROOT);
                if (privateName(key)) {
                    JsonNode value = object.get(name);
                    object.put(name, value == null || value.isNull() || value.isTextual() && value.asText().isBlank() ? "[absent]" : "[redacted]");
                } else redact(object.get(name));
            }
        } else if (node != null && node.isArray()) node.forEach(JsonEvidence::redact);
    }
}
