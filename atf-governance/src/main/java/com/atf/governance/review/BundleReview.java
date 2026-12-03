package com.atf.governance.review;

import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.databind.JsonNode;
import com.atf.reporting.ReportEvidenceReview;
import atf.governance.reports.NativeTestReports;
import atf.governance.reports.NativeXmlReports;
import atf.governance.evidence.CanonicalFiles;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Fail-closed evidence admission. Semantic quality remains an explicitly cited advisory judgment. */
public final class BundleReview {
    public record Finding(String rule, String path, String hint) { }
    public record Result(String status, List<Finding> findings) { }
    private BundleReview() { }

    public static Result review(Path root, Path bundle, boolean currentSource) throws Exception {
        return review(root, bundle, currentSource, root);
    }

    public static Result review(Path root, Path bundle, boolean currentSource, Path review) throws Exception {
        try { return reviewOwned(root, bundle, currentSource, review); }
        catch (ReviewContract.Invalid invalid) { return new Result("BLOCKED", List.of(invalid.finding())); }
        catch (Exception invalid) {
            if (invalid instanceof InterruptedException) Thread.currentThread().interrupt();
            return new Result("BLOCKED", List.of(new Finding("RAG-EVIDENCE-INVALID", "release.json",
                    "Repair hint: restore canonical files, valid bounded JSON/XML and the pinned Git baseline; malformed or unavailable evidence cannot be admitted (" + invalid.getClass().getSimpleName() + ").")));
        }
    }

    private static Result reviewOwned(Path root, Path bundle, boolean currentSource, Path review) throws Exception {
        if (currentSource) ExecutionInputs.requireCurrentOwners(root);
        JsonNode manifest = JsonEvidence.read(Files.readString(bundle.resolve("release.json")));
        var findings = new ArrayList<Finding>();
        var contract = ReviewContract.load(root);
        if (manifest.path("schemaVersion").asInt() != 1 || !manifest.path("sourceCommit").asText().matches("[a-f0-9]{40}"))
            add(findings, "RAG-MANIFEST", "release.json", "Pin the schema and the actual committed execution baseline.");
        var hashes = manifest.path("files");
        if (!hashes.isObject() || hashes.isEmpty()) add(findings, "RAG-INVENTORY", "release.json", "Inventory every original artifact before admission.");
        var actualFiles = new HashSet<String>();
        for (var entry : CanonicalFiles.inventory(bundle, java.util.Set.of())) {
            if (entry.escaped()) add(findings, "RAG-PATH", entry.relative(), "Keep evidence inside its canonical bundle owner.");
            if (!entry.directory() && !entry.relative().endsWith(".md") && !entry.relative().equals("release.json")) actualFiles.add(entry.relative());
        }
        var declaredFiles = new HashSet<String>(); hashes.fieldNames().forEachRemaining(declaredFiles::add);
        if (!actualFiles.equals(declaredFiles)) add(findings, "RAG-INVENTORY", "release.json", "Inventory the exact original file set; remove unrelated outputs only after preserving diagnostics.");
        var fields = hashes.fields();
        while (fields.hasNext()) {
            var entry = fields.next();
            if (!EvidenceFiles.digest(EvidenceFiles.resolve(bundle, entry.getKey())).equals(entry.getValue().asText()))
                add(findings, "RAG-HASH", entry.getKey(), "Restore the original bytes; do not repin altered evidence.");
        }
        if (currentSource) {
            findings.addAll(ReviewInputs.inspect(root, bundle, contract, review));
            if (!manifest.path("inputPolicy").asText().equals(ExecutionInputs.POLICY))
                add(findings, "RAG-INPUT-POLICY", "release.json", "Declare the current owner policy: current global review plus pinned engine implementations and both discovered factories.");
            verifyInputs(root, manifest.path("sourceInputs"), findings);
            for (String difference : PinnedSource.differences(root, manifest.path("sourceCommit").asText(), manifest.path("sourceInputs")))
                add(findings, "RAG-BASELINE", difference, "Match execution bytes to the named committed tree before retaining acceptance.");
            var quality = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(review, ReviewInputs.QUALITY)));
            var documents = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(review, ReviewInputs.DOCUMENTATION)));
            findings.addAll(DocumentationReceiptReview.inspect(root, documents));
            for (String finding : QualityReview.inspect(root, quality)) add(findings, "RAG-QUALITY", ReviewInputs.QUALITY, finding);
        }
        var engines = new HashSet<String>();
        var inspectedHtml = new java.util.HashMap<String,List<String>>();
        var contracts = new java.util.HashMap<String,List<String>>();
        for (var engine : manifest.path("engines")) {
            String name = engine.path("engine").asText();
            if (!List.of("playwright", "selenium").contains(name) || !engines.add(name))
                add(findings, "RAG-ENGINE", name, "Retain one unambiguous selection for each real engine.");
            if (currentSource) {
                inspectExecution(root, bundle, hashes, name, engine, manifest.path("sourceInputs"), contract, findings);
                inspectSelection(bundle, hashes, engine, contract, findings);
            }
            var methods = new HashSet<String>();
            for (var invocation : engine.path("invocations")) {
                inspectInvocation(bundle, hashes, name, invocation, methods, findings, currentSource, contract, inspectedHtml);
                var audit = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, invocation.path("audit").asText())));
                String identity = invocation.path("testClass").asText() + '#' + invocation.path("method").asText();
                audit = invocationAudit(audit, invocation);
                var signature = EngineParity.signature(audit, contract.parity()); var previous = contracts.putIfAbsent(identity, signature);
                if (previous != null && !previous.equals(signature)) add(findings, "RAG-PARITY", identity,
                        "Keep checkpoint order, UI/API ownership and independent expected values equivalent across engines; generated ids stay local.");
            }
            var expected = new HashSet<String>(); boolean valid = manifest.path("expectedMethods").isArray();
            for (var row : manifest.path("expectedMethods")) valid &= row.isTextual() && expected.add(row.asText());
            if (!valid || !expected.equals(contract.scenarios().keySet()) || !methods.equals(expected))
                add(findings, "RAG-SELECTION", name, "Retain the exact unique native selection declared by the application contract; counts alone cannot prove identity.");
        }
        if (!engines.equals(java.util.Set.of("playwright", "selenium"))) add(findings, "RAG-ENGINES", "release.json", "Qualify both configured engines.");
        if (currentSource) inspectRendering(bundle, manifest, findings);
        return new Result(findings.isEmpty() ? "PASS" : "BLOCKED", List.copyOf(findings));
    }

    private static void inspectRendering(Path bundle, JsonNode manifest, List<Finding> findings) throws Exception {
        var render = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, "render-review.json")));
        if (!render.path("method").asText().equals("TAB_MCP")) add(findings, "RAG-RENDER-METHOD", "render-review.json", "Use actual TAB MCP measurements, not inferred CSS strings.");
        var selected = new HashSet<String>(); var reviewed = new HashSet<String>();
        for (var engine : manifest.path("engines")) for (var invocation : engine.path("invocations")) {
            String html = invocation.path("html").asText(); if (!selected.add(html)) continue;
            var matches = new ArrayList<JsonNode>();
            for (var item : render.path("reports")) if (item.path("html").asText().equals(html)) matches.add(item);
            if (matches.size() != 1) { add(findings, "RAG-RENDER-SELECTION", html, "Retain one review for this exact native invocation."); continue; }
            var item = matches.getFirst();
            if (!EvidenceFiles.digest(EvidenceFiles.resolve(bundle, html)).equals(item.path("sha256").asText()))
                add(findings, "RAG-RENDER-HASH", html, "Review the original selected HTML; another run cannot supply its geometry.");
            var audit = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, invocation.path("audit").asText())));
            findings.addAll(RenderingReview.inspect(item, audit));
            findings.addAll(RenderingReview.inspectReadingBudget(item));
            findings.addAll(RenderingReview.inspectCaptures(bundle, item, audit));
            findings.addAll(RenderingReview.inspectScenarioReviews(item, audit));
        }
        for (var item : render.path("reports")) if (!reviewed.add(item.path("html").asText()))
            add(findings, "RAG-RENDER-SELECTION", "render-review.json", "Remove duplicate reviews after retaining the exact selection.");
        if (!selected.equals(reviewed)) add(findings, "RAG-RENDER-SELECTION", "render-review.json", "Match the review inventory to the retained native reports.");
    }

    private static void verifyInputs(Path root, JsonNode inputs, List<Finding> findings) throws Exception {
        findings.addAll(inspectInputs(root, ExecutionInputs.required(root), inputs));
    }

    static List<Finding> inspectInputs(Path root, Set<String> expected, JsonNode inputs) throws Exception {
        var findings = new ArrayList<Finding>();
        var observed = new java.util.TreeMap<String,String>();
        inputs.fields().forEachRemaining(entry -> observed.put(entry.getKey(), entry.getValue().asText()));
        if (expected.isEmpty() || !observed.keySet().equals(expected))
            add(findings, "RAG-SOURCE-MISSING", "release.json", "Bind the complete runtime, test and configuration owner closure without unrelated inputs.");
        if (observed.isEmpty()) return List.copyOf(findings);
        // The consumer owns the exact inventory above. Shared mechanics check every declared file,
        // including rejected extras, preserving stale/path diagnostics independently of scope.
        for (var entry : CanonicalFiles.inspect(root, observed.keySet(), observed)) {
            if (entry.kind() == CanonicalFiles.Kind.STALE)
                add(findings, "RAG-STALE", entry.path(), "Requalify changed execution inputs; a historical run is not fresh acceptance.");
            else if (entry.kind() == CanonicalFiles.Kind.OUTSIDE_SCOPE) {
                EvidenceFiles.resolve(root, entry.path());
                throw new IllegalArgumentException("RAG-PATH: declared execution input changed canonical ownership during inspection");
            } else throw new IllegalStateException("Declared input verification returned an inconsistent inventory");
        }
        return List.copyOf(findings);
    }

    private static void inspectExecution(Path root, Path bundle, JsonNode hashes, String engine, JsonNode selection,
                                         JsonNode inputs, ReviewContract contract, List<Finding> findings) throws Exception {
        String path = selection.path("execution").asText();
        if (!hashes.has(path)) {
            add(findings, "RAG-EXECUTION", engine, "Bind the original execution receipt, not only the report files."); return;
        }
        var execution = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, path)));
        if (!execution.path("Engine").asText().equals(engine) || execution.path("ExitCode").asInt(-1) != 0
                || execution.path("Attempts").size() != 1 || execution.path("Attempts").path(0).path("ExitCode").asInt(-1) != 0)
            add(findings, "RAG-EXECUTION", path, "Retain the complete successful engine selection with its actual committed baseline.");
        for (String difference : PinnedSource.differences(root, execution.path("SourceCommit").asText(), ExecutionInputs.forEngine(inputs, engine)))
            add(findings, "RAG-EXECUTION-BASELINE", difference, "Requalify changed execution owners; a different engine receipt cannot borrow the reviewed source baseline.");
    }

    private static void inspectSelection(Path bundle, JsonNode hashes, JsonNode selection, ReviewContract contract, List<Finding> findings) throws Exception {
        var html = new HashSet<String>(); var audits = new HashSet<String>();
        for (var invocation : selection.path("invocations")) {
            html.add(invocation.path("html").asText()); audits.add(invocation.path("audit").asText());
        }
        if (html.size() != 1 || audits.size() != 1) {
            add(findings, "RAG-ENGINE-REPORT", selection.path("engine").asText(), "Run the complete existing selection once per engine and retain its single original report and audit."); return;
        }
        String lifecycle = selection.path("lifecycle").asText();
        if (!hashes.has(lifecycle)) { add(findings, "RAG-LIFECYCLE", lifecycle, "Bind the original monotonic lifecycle receipt."); return; }
        var audit = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, audits.iterator().next())));
        var timings = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, lifecycle)));
        if (SelectionEvidenceRules.schemaVersion(timings) != 2)
            add(findings, "RAG-LIFECYCLE", lifecycle, "Restore the current schema 2 receipt with a RELEASED outcome for each original invocation.");
        for (String finding : SelectionEvidenceRules.inspect(audit, timings, contract.scenarios().keySet()))
            add(findings, "RAG-ENGINE-REPORT", lifecycle, finding);
    }

    private static void inspectInvocation(Path bundle, JsonNode hashes, String engine, JsonNode item,
                                          HashSet<String> methods, List<Finding> findings, boolean application, ReviewContract contract,
                                          java.util.Map<String,List<String>> inspectedHtml) throws Exception {
        for (String key : List.of("html", "audit", "nativeXml")) if (!hashes.has(item.path(key).asText()))
            add(findings, "RAG-UNBOUND", key, "Bind the original HTML, audit projection and named native XML together.");
        var audit = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(bundle, item.path("audit").asText())));
        String htmlPath = item.path("html").asText();
        String sourceKey = htmlPath + '|' + item.path("audit").asText();
        var sourceFindings = inspectedHtml.get(sourceKey);
        if (sourceFindings == null) {
            sourceFindings = ReportEvidenceReview.inspect(EvidenceFiles.resolve(bundle, htmlPath), audit);
            inspectedHtml.put(sourceKey, sourceFindings);
        }
        audit = invocationAudit(audit, item);
        if (application) {
            var observed = audit.path("cases").path(0);
            String identity = item.path("testClass").asText() + '#' + item.path("method").asText();
            var published = inspectedHtml.get("published|" + htmlPath);
            if (published == null) {
                published = ReportEvidenceReview.publishedContract(EvidenceFiles.resolve(bundle, htmlPath));
                inspectedHtml.put("published|" + htmlPath, published);
            }
            for (String finding : EvidencePolicy.inspect(contract.scenarios().get(identity), published, audit, sourceFindings))
                add(findings, "RAG-PUBLISHED-HTML", item.path("html").asText(), finding);
            for (var test : audit.path("cases")) for (var event : test.path("events"))
                if (event.path("kind").asText().equals("VALIDATION") && !event.path("screenshotSha256").asText().matches("[a-f0-9]{64}"))
                    add(findings, "RAG-APPLICATION-CAPTURE", item.path("audit").asText(), "Retain the complete configured browser viewport at every business checkpoint.");
        }
        for (String finding : sourceFindings)
            add(findings, "RAG-HTML", item.path("html").asText(), finding);
        if (!audit.path("engine").asText().equals(engine) || audit.path("cases").size() != 1)
            add(findings, "RAG-AUDIT", engine, "Match the recorded engine and single original invocation.");
        String relative = item.path("nativeXml").asText();
        String method = item.path("testClass").asText() + '#' + item.path("method").asText();
        if (!inspectNativeReport(EvidenceFiles.resolve(bundle, relative), relative, engine, method, findings)) return;
        var observed = audit.path("cases").path(0);
        if (!methods.add(method) || !method.endsWith('.' + observed.path("testClass").asText() + '#' + observed.path("method").asText())
                || !observed.path("outcome").asText().equals("PASS"))
            add(findings, "RAG-IDENTITY", method, "Match native class/method, engine and terminal audit outcome without duplicate selections.");
        if (observed.path("events").isEmpty()) add(findings, "RAG-EMPTY", method, "Retain source-authored business comparisons, not only a green runner result.");
    }

    private static boolean inspectNativeReport(Path file, String relative, String engine, String identity,
                                               List<Finding> findings) throws Exception {
        try {
            var result = NativeTestReports.read(file, Set.of(identity));
            var suite = NativeXmlReports.root(file, "testsuite");
            var nativeEngines = new ArrayList<String>();
            for (var properties : NativeXmlReports.children(suite, "properties")) {
                for (var property : NativeXmlReports.children(properties, "property")) {
                    if (property.getAttribute("name").equals("ui.engine")) nativeEngines.add(property.getAttribute("value"));
                }
            }
            if (!nativeEngines.equals(List.of(engine)))
                add(findings, "RAG-NATIVE-ENGINE", relative,
                        "Match ui.engine exactly once in the original suite properties for " + engine + ".");

            if (!suite.getAttribute("tests").equals("1")) {
                add(findings, "RAG-NATIVE", relative, "Retain exactly one named native method per invocation bundle.");
                return false;
            }
            boolean zeroCounters = List.of("failures", "errors", "skipped").stream()
                    .allMatch(attribute -> suite.getAttribute(attribute).equals("0"));
            if (!result.get("status").equals("PASSED") || !zeroCounters)
                add(findings, "RAG-NATIVE", relative, "Preserve the unsuccessful run; qualify a new complete run before admission.");
            return true;
        } catch (NativeXmlReports.InvalidReport invalid) {
            String rule = invalid.code().equals("REPORT-XML") ? "RAG-EVIDENCE-INVALID" : "RAG-NATIVE";
            add(findings, rule, relative, "Restore the original native XML for " + identity + ". " + invalid.getMessage());
            return false;
        }
    }

    static JsonNode invocationAudit(JsonNode audit, JsonNode invocation) {
        var selected = ((com.fasterxml.jackson.databind.node.ObjectNode)audit).deepCopy();
        var cases = selected.putArray("cases");
        String type = invocation.path("testClass").asText(); type = type.substring(type.lastIndexOf('.') + 1);
        for (var test : audit.path("cases"))
            if (test.path("testClass").asText().equals(type) && test.path("method").equals(invocation.path("method")))
                cases.add(test);
        return selected;
    }

    private static void add(List<Finding> findings, String rule, String path, String hint) { findings.add(new Finding(rule, path, "Repair hint: " + hint)); }
}
