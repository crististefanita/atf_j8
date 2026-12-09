package com.atf.governance.review;

import com.atf.governance.review.contract.ReviewContract;
import com.atf.rag.SourceRetrieval;
import com.atf.api.JsonEvidence;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.ProjectScope;
import com.atf.governance.evidence.SourceOwnerProfile;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.TreeSet;

/** Complete execution-owner closure, including SPI resources and the exact published pair. */
public final class ExecutionInputs {
    public static final String POLICY = "execution-owner-v2";
    private ExecutionInputs() { }

    public static Set<String> required(Path root) throws Exception {
        requireCurrentOwners(root);
        var inputs = new TreeSet<String>();
        var review = ReviewContract.load(root).inputs().keySet();
        for (String path : SourceRetrieval.inventory(root, ReviewContract.retrievalInputs(root))) if (!path.endsWith(".md")
                && !review.contains(path)
                && !path.startsWith("atf-governance/") && !path.startsWith("atf-rag/")) inputs.add(path);
        var modules = inputs.stream().filter(path -> path.endsWith("/pom.xml"))
                .map(path -> path.substring(0, path.lastIndexOf('/'))).toList();
        for (String module : modules) {
            Path resources = root.resolve(module + "/src/main/resources");
            if (Files.isDirectory(resources)) for (var entry : CanonicalFiles.inventory(resources, Set.of())) {
                if (entry.escaped()) throw new IllegalArgumentException("RAG-PATH: execution resources cannot escape their module owner");
                if (!entry.directory()) inputs.add(root.relativize(entry.path()).toString().replace('\\', '/'));
            }
        }
        inputs.add("lib/library-provenance.json");
        var provenance = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(root, "lib/library-provenance.json")));
        for (var library : provenance.path("libraries")) for (String kind : java.util.List.of("jar", "pom")) {
            String path = library.path(kind).asText(); EvidenceFiles.resolve(root, path); inputs.add(path);
        }
        return Set.copyOf(inputs);
    }

    public static void requireCurrentOwners(Path root) throws Exception {
        try {
            CanonicalFiles.requireDirectories(root, SourceOwnerProfile.currentApplication());
            ProjectScope.required(root, SourceOwnerProfile.APPLICATION_MODULES.stream().map(module -> module + "/pom.xml").toList());
        } catch (java.io.IOException invalid) {
            throw ReviewContract.invalid("RAG-OWNER-ROOT", "atf-governance/src/main/java/com/atf/governance/evidence/SourceOwnerProfile.java", invalid.getMessage()
                    + "; restore every declared source and SPI owner before capturing current inputs; a missing or empty owner cannot reduce the required scope.");
        }
    }

    /** Both SPI factories can be discovered; only the selected implementation executes a journey. */
    static com.fasterxml.jackson.databind.JsonNode forEngine(com.fasterxml.jackson.databind.JsonNode inputs, String engine) {
        String inactive = switch (engine) {
            case "playwright" -> "atf-selenium/";
            case "selenium" -> "atf-playwright/";
            default -> throw new IllegalArgumentException("Select a known engine before scoping execution owners");
        };
        var selected = JsonEvidence.object(); var entries = inputs.fields();
        while (entries.hasNext()) {
            var entry = entries.next(); String path = entry.getKey();
            if (path.startsWith(inactive + "src/test/") || path.startsWith(inactive + "src/main/java/") && !path.endsWith("Provider.java")) continue;
            selected.set(path, entry.getValue());
        }
        return selected;
    }
}
