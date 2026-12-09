package com.atf.governance.review.contract;

import com.atf.governance.review.BundleReview;
import com.atf.governance.review.EvidenceFiles;
import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Governance-owned application selection and evidence policy; no application names belong in the algorithm. */
public record ReviewContract(String path, Map<String, Mode> scenarios, ParityPolicy parity,
                             Set<String> configurationFiles, Map<String, String> inputs) {
    public static final String SELECTOR = "config/review-policy.json";
    public enum Mode { UI_ONLY, UI_API }

    public ReviewContract {
        scenarios = Map.copyOf(scenarios); configurationFiles = Set.copyOf(configurationFiles); inputs = Map.copyOf(inputs);
    }

    public static ReviewContract load(Path root) throws Exception {
        var selector = read(root, SELECTOR);
        fields(selector, Set.of("schemaVersion", "contract"), SELECTOR);
        version(selector, SELECTOR);
        String path = text(selector, "contract", SELECTOR);
        if (!path.matches("atf-governance/contracts/[a-z][a-z0-9-]*/[a-z][a-z0-9-]*\\.json")
                || !Files.isRegularFile(root.resolve("atf-governance/pom.xml")))
            throw invalid("RAG-CONTRACT-OWNER", SELECTOR, "Select an application contract under atf-governance/contracts/<application>/.");
        var data = read(root, path);
        fields(data, Set.of("schemaVersion", "scenarios", "parity", "executionConfiguration", "supportingSources"), path);
        version(data, path);
        var rows = data.path("scenarios");
        if (!rows.isArray() || rows.isEmpty() || rows.size() > 64)
            throw invalid("RAG-CONTRACT-SCHEMA", path, "Declare 1..64 distinct native class/method identities and their evidence policies.");
        var scenarios = new LinkedHashMap<String, Mode>();
        for (var row : rows) {
            fields(row, Set.of("testClass", "method", "evidence"), path);
            String type = text(row, "testClass", path), method = text(row, "method", path);
            if (!type.matches("(?:[A-Za-z_$][A-Za-z0-9_$]*\\.)+[A-Za-z_$][A-Za-z0-9_$]*")
                    || !method.matches("[A-Za-z_$][A-Za-z0-9_$]*"))
                throw invalid("RAG-CONTRACT-SCHEMA", path, "Use exact fully qualified native class and method names.");
            Mode mode;
            try { mode = Mode.valueOf(text(row, "evidence", path)); }
            catch (IllegalArgumentException unknown) { throw invalid("RAG-CONTRACT-POLICY", path, "Select UI_ONLY or UI_API; unknown policies cannot waive evidence."); }
            if (scenarios.put(type + '#' + method, mode) != null)
                throw invalid("RAG-CONTRACT-SELECTION", path, "Remove duplicate identities; counts cannot establish a unique selection.");
        }
        var inputs = new LinkedHashMap<String, String>();
        inputs.put(SELECTOR, CanonicalFiles.digest(EvidenceFiles.resolve(root, SELECTOR)));
        inputs.put(path, CanonicalFiles.digest(EvidenceFiles.resolve(root, path)));
        var supporting = data.path("supportingSources");
        if (!supporting.isArray() || supporting.size() > 16)
            throw invalid("RAG-CONTRACT-SCHEMA", path, "Declare a bounded supportingSources array, including an empty array when none is required.");
        String owner = path.substring(0, path.lastIndexOf('/') + 1);
        for (var source : supporting) {
            if (!source.isTextual() || !source.asText().startsWith(owner) || !source.asText().endsWith(".json") || inputs.containsKey(source.asText()))
                throw invalid("RAG-CONTRACT-OWNER", path, "Keep distinct supporting JSON sources under the same application governance owner.");
            read(root, source.asText());
            inputs.put(source.asText(), CanonicalFiles.digest(EvidenceFiles.resolve(root, source.asText())));
        }
        var configuration = data.path("executionConfiguration"); var names = new java.util.HashSet<String>();
        if (!configuration.isArray() || configuration.size() > 16)
            throw invalid("RAG-CONTRACT-OWNER", path, "Declare a bounded executionConfiguration array; local credentials are never execution inputs.");
        for (var item : configuration) {
            String name = item.asText();
            if (!item.isTextual() || !name.matches("config/[a-z][a-z0-9-]*\\.(?:properties|yaml|json)")
                    || name.equals(SELECTOR) || !names.add(name))
                throw invalid("RAG-CONTRACT-OWNER", path, "Select distinct project configuration files; private local settings and review policy are excluded.");
            EvidenceFiles.resolve(root, name);
        }
        return new ReviewContract(path, scenarios, ParityPolicy.read(data.path("parity"), path), names, inputs);
    }

    public static Set<String> retrievalInputs(Path root) throws Exception {
        if (!Files.isRegularFile(root.resolve(SELECTOR))) return Set.of();
        var contract = load(root); var paths = new java.util.HashSet<>(contract.inputs().keySet());
        paths.addAll(contract.configurationFiles()); return Set.copyOf(paths);
    }

    static JsonNode read(Path root, String path) throws Exception {
        try {
            var file = EvidenceFiles.resolve(root, path);
            if (Files.size(file) > 65_536) throw invalid("RAG-CONTRACT-SIZE", path, "Keep review policy below 64 KiB; link bounded owned supporting sources.");
            return JsonEvidence.read(Files.readString(file));
        } catch (Invalid invalid) { throw invalid; }
        catch (Exception invalid) {
            throw invalid("RAG-CONTRACT-JSON", path, "Restore canonical readable JSON with unique keys; the policy cannot be skipped (" + invalid.getClass().getSimpleName() + ").");
        }
    }

    static void fields(JsonNode data, Set<String> allowed, String path) {
        if (!data.isObject()) throw invalid("RAG-CONTRACT-SCHEMA", path, "Restore a JSON object with the documented fields.");
        data.fieldNames().forEachRemaining(name -> {
            if (!allowed.contains(name)) throw invalid("RAG-CONTRACT-SCHEMA", path, "Remove the unknown policy field: " + name);
        });
    }

    private static void version(JsonNode data, String path) {
        if (!data.path("schemaVersion").isIntegralNumber() || !data.path("schemaVersion").canConvertToInt() || data.path("schemaVersion").intValue() != 1)
            throw invalid("RAG-CONTRACT-SCHEMA", path, "Use numeric schemaVersion 1; coercion is not a schema migration.");
    }

    static String text(JsonNode data, String name, String path) {
        var value = data.path(name);
        if (!value.isTextual() || value.asText().isBlank() || value.asText().length() > 240)
            throw invalid("RAG-CONTRACT-SCHEMA", path, "Declare a bounded nonblank string for " + name + '.');
        return value.asText();
    }

    public static Invalid invalid(String rule, String path, String repair) { return new Invalid(rule, path, repair); }

    public static final class Invalid extends IllegalArgumentException {
        private final String rule;
        private final String path;

        private Invalid(String rule, String path, String repair) {
            super("Repair hint: " + repair + " Owner: " + path + ". Recheck: mvn -pl atf-governance -am verify.");
            this.rule = rule; this.path = path;
        }

        public BundleReview.Finding finding() { return new BundleReview.Finding(rule, path, getMessage()); }
    }
}
