package com.atf.governance;

import atf.governance.markdown.MarkdownSource;
import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.ToolProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

final class UiCatalogExamplesTest {
    @Test void documentedExamplesCompileAgainstTheLiveNeutralUi() throws Exception {
        Path root = RunConfiguration.findRoot();
        String catalog = Files.readString(root.resolve("atf-ui/README.md"));
        var source = MarkdownSource.parse(catalog);
        var examples = source.blocks().stream().filter(block -> block.language().equals("java")).toList();
        Assertions.assertFalse(examples.isEmpty(), "Repair hint: restore the executable UI examples.");
        Path work = Files.createTempDirectory(Path.of("target"), "ui-doc-compile-");
        for (var example : examples) {
            var errors = compile(root, work, example.body());
            Assertions.assertTrue(errors.isEmpty(), () -> "DOC-UI-EXAMPLE atf-ui/README.md:" + example.start()
                    + " Repair hint: use current UiActions names and parameters. " + errors);
        }
        rejectsChangedCall(root, work, examples, "ui.expectText(", "ui.expectMissingText(");
        rejectsChangedCall(root, work, examples, "countryCss, countryLabel);", "countryCss, 42);");
    }

    private static void rejectsChangedCall(Path root, Path work, List<MarkdownSource.Block> examples,
                                           String original, String changed) throws Exception {
        String snippet = examples.stream().map(MarkdownSource.Block::body).filter(body -> body.contains(original))
                .findFirst().orElseThrow(() -> new AssertionError("Repair hint: restore the example call " + original));
        Assertions.assertFalse(compile(root, work, snippet.replace(original, changed)).isEmpty(),
                "Repair hint: compilation must reject UI call drift: " + changed);
    }

    @Test void bothProvidersRouteReadersToTheSharedExamples() throws Exception {
        Path root = RunConfiguration.findRoot();
        for (String provider : List.of("atf-playwright", "atf-selenium")) {
            String markdown = Files.readString(root.resolve(provider).resolve("README.md"));
            for (String anchor : List.of("ui-catalog-example", "ui-select-example"))
                Assertions.assertTrue(markdown.contains("../atf-ui/README.md#" + anchor),
                        "DOC-UI-EXAMPLE: Restore the shared example link in " + provider + "/README.md: " + anchor);
        }
    }

    private static List<String> compile(Path root, Path work, String snippet) throws Exception {
        var compiler = ToolProvider.getSystemJavaCompiler();
        Assertions.assertNotNull(compiler, "Repair hint: run documentation verification with the project JDK.");
        Path source = work.resolve("UiGuideProbe.java");
        Files.writeString(source, """
                import java.net.URI;
                import com.atf.ui.UiActions;
                class UiGuideProbe {
                    void example(UiActions ui, URI catalogUri, String productId, String expectedName, String countryLabel) {
                """ + snippet + "\n    }\n}\n");
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        String classpath = System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"));
        try (var files = compiler.getStandardFileManager(diagnostics, null, null)) {
            var options = List.of("-proc:none", "-classpath", classpath,
                    "-sourcepath", root.resolve("atf-ui/src/main/java").toString(), "-d", work.toString());
            compiler.getTask(null, files, diagnostics, options, null, files.getJavaFileObjects(source)).call();
        }
        return diagnostics.getDiagnostics().stream().filter(item -> item.getKind() == Diagnostic.Kind.ERROR)
                .map(item -> item.getMessage(java.util.Locale.ROOT)).toList();
    }
}
