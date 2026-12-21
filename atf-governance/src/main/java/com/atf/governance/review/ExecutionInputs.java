package com.atf.governance.review;

import com.atf.governance.review.contract.ReviewContract;
import com.atf.api.JsonEvidence;
import atf.governance.evidence.CanonicalFiles;
import atf.governance.ProjectScope;
import atf.governance.maven.MavenProject;
import com.atf.governance.evidence.SourceOwnerProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Complete execution-owner closure, including SPI resources and the exact published pair. */
public final class ExecutionInputs {
    public static final String POLICY = "execution-owner-v2";
    private static final Set<String> GENERATED = Set.of(".git", ".vs", "artifacts", "bin", "obj", "target");
    private ExecutionInputs() { }

    public static Set<String> required(Path root) throws Exception {
        root = root.toRealPath();
        requireCurrentOwners(root);
        var inputs = new TreeSet<>(List.of("pom.xml", "lib/library-provenance.json"));
        inputs.addAll(ReviewContract.load(root).configurationFiles());
        for (String config : List.of("config/atf.properties", "config/atf.yaml")) {
            if (Files.exists(root.resolve(config), LinkOption.NOFOLLOW_LINKS)) {
                EvidenceFiles.resolve(root, config);
                inputs.add(config);
            }
        }
        for (String module : SourceOwnerProfile.APPLICATION_MODULES) {
            inputs.add(module + "/pom.xml");
            collect(root, module + "/src/main/java", true, inputs);
            collect(root, module + "/src/test/java", true, inputs);
            collect(root, module + "/src/main/resources", false, inputs);
        }
        var provenance = EvidenceFiles.readLibraryProvenance(root);
        for (var library : provenance.path("libraries")) for (String kind : List.of("jar", "pom")) {
            String path = library.path(kind).asText();
            EvidenceFiles.resolve(root, path);
            inputs.add(path);
        }
        return Set.copyOf(inputs);
    }

    private static void collect(Path root, String relative, boolean javaSources, Set<String> inputs) throws IOException {
        Path source = root.resolve(relative);
        if (Files.notExists(source, LinkOption.NOFOLLOW_LINKS)) return;
        if (!Files.isDirectory(source, LinkOption.NOFOLLOW_LINKS) || !source.equals(source.toRealPath()))
            throw new IOException("RAG-PATH: execution inputs must stay inside their canonical owner: " + relative);
        for (var entry : CanonicalFiles.inventory(source, javaSources ? GENERATED : Set.of())) {
            if (entry.escaped()) throw new IOException("RAG-PATH: execution inputs must stay inside their canonical owner: " + relative);
            if (!entry.directory() && (!javaSources || entry.relative().endsWith(".java")))
                inputs.add(root.relativize(entry.path()).toString().replace('\\', '/'));
        }
    }

    public static void requireCurrentOwners(Path root) throws Exception {
        try {
            var modules = SourceOwnerProfile.APPLICATION_MODULES;
            var reactor = MavenProject.read(CanonicalFiles.resolve(root, "pom.xml")).modules();
            var missing = modules.stream().filter(module -> !reactor.contains(module)).toList();
            if (!missing.isEmpty()) throw new IOException("Restore execution owners in the Maven reactor: " + missing);
            CanonicalFiles.requireDirectories(root, SourceOwnerProfile.currentApplication());
            ProjectScope.required(root, modules.stream().map(module -> module + "/pom.xml").toList());
        } catch (IOException invalid) {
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
