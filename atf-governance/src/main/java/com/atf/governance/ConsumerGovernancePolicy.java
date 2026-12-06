package com.atf.governance;

import java.util.List;
import java.util.Map;
import java.util.Set;

/** Consumer-owned admission and architectural choices; shared engines do not discover or invent policy. */
public final class ConsumerGovernancePolicy {
    public static final List<String> MODULES = List.of("atf-core", "atf-api", "atf-ui", "atf-playwright", "atf-selenium",
            "atf-reporting", "atf-junit", "atf-shop-contracts", "atf-shop", "atf-rag", "atf-governance");
    public static final String GOVERNANCE_COORDINATE = "atf.api:atf-governance-kit:1.0.0-g19";
    public static final String LEXICAL_COORDINATE = "atf.api:atf-core:1.0.0-c6";
    public static final int PUBLICATION_SCHEMA = 1;
    public static final Set<String> REQUIRED_DOCUMENT_RULES = Set.of("DOC-FENCE-LANGUAGE", "DOC-DISCLOSURE",
            "DOC-TABLE-SHAPE", "DOC-READING", "DOC-COMMAND", "DOC-STYLE");
    public static final String PACKAGE_PREFIX = "com.atf.";
    public static final int METHOD_LINES = 100;
    public static final int CLASS_LINES = 320;
    public static final int PROSE_CHARACTERS = 224;
    public static final int LEGEND_MINIMUM = 2;
    public static final int LEGEND_MAXIMUM = 5;
    public static final int LEGEND_CHARACTERS = 200;
    public static final int HEAP_MINIMUM_MIB = 128;
    public static final int HEAP_MAXIMUM_MIB = 512;
    public static final String FORKS = "1";
    public static final Set<String> EDITIONS = Set.of("en", "ro");
    public static final String RECHECK = "mvn -pl atf-governance -am verify";
    public static final Map<String,String> SDK_OWNERS = Map.of(
            "com.microsoft.playwright", "atf-playwright", "org.openqa.selenium", "atf-selenium",
            "com.aventstack", "published Reporting library");
    public static final Map<String,List<String>> PRODUCTION_EDGES = Map.ofEntries(
            Map.entry("atf-core", List.of()), Map.entry("atf-api", List.of("atf-core")),
            Map.entry("atf-ui", List.of("atf-core", "atf-api")), Map.entry("atf-playwright", List.of("atf-ui")),
            Map.entry("atf-selenium", List.of("atf-ui")), Map.entry("atf-reporting", List.of("atf-core")),
            Map.entry("atf-junit", List.of("atf-ui", "atf-reporting")), Map.entry("atf-shop", List.of("atf-ui", "atf-shop-contracts")),
            Map.entry("atf-shop-contracts", List.of("atf-core", "atf-api")),
            Map.entry("atf-rag", List.of()),
            Map.entry("atf-governance", List.of("atf-core", "atf-api", "atf-reporting", "atf-rag")));
    private ConsumerGovernancePolicy() { }
}
