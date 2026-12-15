package com.atf.governance.quality;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.reports.NativeAnalyzerReports;
import atf.governance.reports.NativeSourceLocations;
import atf.governance.sources.SourceInventory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Enrolls the Maven reactor and reconciles each original analyzer report through shared governance. */
final class CodeQualityEvidence {
    private record Report(String tool, String file) { }

    private static final List<Report> REPORTS = List.of(new Report("checkstyle", "checkstyle-result.xml"),
            new Report("pmd", "pmd.xml"), new Report("cpd", "cpd.xml"), new Report("spotbugs", "spotbugsXml.xml"));
    private static final Set<String> DISCOVERY_EXCLUSIONS = Set.of(".git", "artifacts", "target");

    private CodeQualityEvidence() { }

    public static void main(String[] args) throws Exception {
        if (args.length != 2 || !args[1].matches("[A-Za-z0-9][A-Za-z0-9_-]*")) {
            throw new IllegalArgumentException("Supply the project root and a portable run name.");
        }
        Path root = Path.of(args[0]).toRealPath();
        Path output = root.resolve("artifacts/runs/" + args[1]);
        if (!output.toRealPath().equals(output) || !Files.isDirectory(output)) {
            throw new IOException("Expected the ordinary run directory under artifacts/runs.");
        }
        var inventory = SourceInventory.maven(root, DISCOVERY_EXCLUSIONS);
        var modules = SourceInventory.reactorModules(root, inventory.poms());
        if (modules.isEmpty()) {
            throw new IOException("Expected the declared Maven reactor modules.");
        }
        var inputs = new LinkedHashMap<String, String>();
        var rows = new ArrayList<String>();
        rows.add("module\ttool\tengine\tfindings\tsuppressed\treport\tsha256");
        for (String module : modules) {
            Path moduleRoot = root.resolve(module);
            var roots = inventory.roots().stream().filter(entry -> entry.module().equals(moduleRoot)).toList();
            var hashes = new LinkedHashMap<String, String>();
            for (Path source : SourceInventory.requireFiles(root, roots)) {
                hashes.put(root.relativize(source).toString().replace('\\', '/'), CanonicalFiles.digest(source));
            }
            inputs.putAll(hashes);
            var locations = new NativeSourceLocations(root, hashes.keySet());
            var bytecode = List.of(moduleRoot.resolve("target/classes"), moduleRoot.resolve("target/test-classes"))
                    .stream().filter(Files::isDirectory).map(Path::toString).collect(Collectors.toSet());
            var profile = new NativeAnalyzerReports.Profile(hashes.keySet(), bytecode, hashes, 100, locations::resolve);
            appendReports(root, output, module, profile, rows);
        }
        Files.write(output.resolve("java-inputs.tsv"), inputs.entrySet().stream()
                .map(entry -> entry.getValue() + "\t" + entry.getKey()).toList(), StandardOpenOption.CREATE_NEW);
        Files.write(output.resolve("summary.tsv"), rows, StandardOpenOption.CREATE_NEW);
    }

    private static void appendReports(Path root, Path output, String module, NativeAnalyzerReports.Profile profile,
            List<String> rows) throws Exception {
        Path retained = Files.createDirectories(output.resolve("native").resolve(module));
        for (Report report : REPORTS) {
            Path source = CanonicalFiles.resolve(root, module + "/target/" + report.file());
            Path copy = Files.copy(source, retained.resolve(report.file()));
            Map<String, Object> result = NativeAnalyzerReports.read(report.tool(), copy, profile);
            String relative = output.relativize(copy).toString().replace('\\', '/');
            rows.add(String.join("\t", module, report.tool(), result.get("engineVersion").toString(),
                    result.get("observations").toString(), result.get("suppressedObservations").toString(),
                    relative, CanonicalFiles.digest(copy)));
        }
    }
}
