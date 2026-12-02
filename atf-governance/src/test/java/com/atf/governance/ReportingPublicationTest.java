package com.atf.governance;

import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.jar.JarFile;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ReportingPublicationTest {
    @Test public void actualPublishedReadingAssetsMatchTheirPortableSourceArchive() throws Exception {
        var root = RunConfiguration.findRoot();
        var library = new com.fasterxml.jackson.databind.ObjectMapper().readTree(root.resolve("lib/library-provenance.json").toFile()).path("libraries").get(0);
        var archive = root.resolve(library.path("sourceArchive").asText());
        Assertions.assertEquals(library.path("sourceArchiveSha256").asText(), HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(archive))),
                "REPORT-SOURCE: Repair hint: restore the exact published source archive before explaining a derived library binary.");
        try (var source = new JarFile(archive.toFile()); var runtime = new JarFile(root.resolve(library.path("jar").asText()).toFile())) {
            for (String asset : java.util.List.of("theme-navigation.css", "evidence-stack.css", "ui-evidence.css")) {
                String path = "atf/reporting/css/" + asset;
                Assertions.assertArrayEquals(source.getInputStream(source.getJarEntry(path)).readAllBytes(), runtime.getInputStream(runtime.getJarEntry(path)).readAllBytes(),
                        "REPORT-SOURCE: Repair hint: publish and load the assets from the source archive; consumer CSS cannot substitute for the library.");
            }
        }
    }
}
