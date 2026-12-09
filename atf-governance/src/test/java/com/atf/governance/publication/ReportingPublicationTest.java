package com.atf.governance.publication;

import atf.governance.ProjectScope;
import atf.governance.publication.PublishedLibrary;
import com.atf.core.RunConfiguration;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ReportingPublicationTest {
    @Test public void actualPublishedReadingAssetsMatchTheirPortableSourceArchive() throws Exception {
        var root = RunConfiguration.findRoot();
        var library = new com.fasterxml.jackson.databind.ObjectMapper()
                .readTree(root.resolve("lib/library-provenance.json").toFile()).path("libraries").get(0);
        var files = ProjectScope.required(root, java.util.List.of(library.path("sourceArchive").asText(),
                library.path("jar").asText())).files();
        Assertions.assertEquals(library.path("sourceArchiveSha256").asText(), PublishedLibrary.sha256(files.getFirst()),
                "REPORT-SOURCE: Repair hint: restore the exact published source archive before explaining a derived library binary.");
        try (var source = new JarFile(files.getFirst().toFile()); var runtime = new JarFile(files.get(1).toFile())) {
            for (String asset : java.util.List.of("theme-navigation.css", "evidence-stack.css", "ui-evidence.css")) {
                String path = "atf/reporting/css/" + asset;
                var authored = source.getJarEntry(path);
                var published = runtime.getJarEntry(path);
                String hint = "REPORT-SOURCE: Repair hint: publish the exact source asset " + path + ".";
                Assertions.assertNotNull(authored, hint);
                Assertions.assertNotNull(published, hint);
                try (var expected = source.getInputStream(authored); var actual = runtime.getInputStream(published)) {
                    Assertions.assertArrayEquals(expected.readAllBytes(), actual.readAllBytes(), hint);
                }
            }
        }
    }
}
