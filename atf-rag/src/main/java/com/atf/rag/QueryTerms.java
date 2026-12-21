package com.atf.rag;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

/** Bounded Romanian query vocabulary for English project sources. */
final class QueryTerms {
    private static final Set<String> QUERY_CONNECTORS = Set.of(
            "and", "can", "does", "from", "how", "just", "that", "the", "this", "what", "where", "which");
    private static final Set<String> ROMANIAN_CONNECTORS = Set.of(
            "cand", "care", "cum", "din", "dintre", "dupa", "este", "faptul", "imi", "pentru", "prin", "tocmai", "unde");
    private static final Map<String, String> ENGLISH_ALIASES = englishAliases();

    private final Map<String, Set<String>> concepts = new HashMap<>();

    QueryTerms(Set<String> words) {
        boolean romanian = words.stream().anyMatch(ENGLISH_ALIASES::containsKey);
        for (String word : words) {
            if (QUERY_CONNECTORS.contains(word) || romanian && ROMANIAN_CONNECTORS.contains(word)) {
                continue;
            }
            String concept = ENGLISH_ALIASES.getOrDefault(word, word);
            Set<String> forms = concepts.computeIfAbsent(concept, ignored -> new HashSet<>());
            forms.add(word);
            forms.add(concept);
        }
    }

    int size() {
        return concepts.size();
    }

    int matches(Set<String> sourceWords) {
        return (int) concepts.values().stream().filter(forms -> !Collections.disjoint(forms, sourceWords)).count();
    }

    private static Map<String, String> englishAliases() {
        var vocabulary = new Properties();
        try (var source = QueryTerms.class.getResourceAsStream("romanian-terms.properties")) {
            if (source == null) {
                throw new IllegalStateException("Missing Romanian query vocabulary");
            }
            vocabulary.load(source);
        } catch (IOException failure) {
            throw new UncheckedIOException("Cannot read Romanian query vocabulary", failure);
        }
        var aliases = new HashMap<String, String>();
        for (String concept : vocabulary.stringPropertyNames()) {
            for (String form : vocabulary.getProperty(concept).strip().split("\\s+")) {
                if (aliases.putIfAbsent(form, concept) != null) {
                    throw new IllegalStateException("Duplicate Romanian query form: " + form);
                }
            }
        }
        return Map.copyOf(aliases);
    }
}
