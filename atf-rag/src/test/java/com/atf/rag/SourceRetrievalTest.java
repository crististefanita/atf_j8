package com.atf.rag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class SourceRetrievalTest {
    @TempDir Path root;

    @Test public void retrievalCitesExactFreshLinesAndExcludesSecretsAndGeneratedOutputs() throws Exception {
        write("atf-shop/src/main/java/com/atf/shop/Order.java", "package com.atf.shop;\nclass Order { /* independent total */ }\n");
        write("config/account.local.properties", "independent total secret");
        write("artifacts/runs/report.html", "independent total generated");
        var found = SourceRetrieval.retrieve(root, "independent total", 5);
        Assertions.assertEquals(1, found.size()); var citation = found.getFirst();
        Assertions.assertEquals(1, citation.firstLine()); Assertions.assertEquals(2, citation.lastLine());
        Assertions.assertEquals(sha(root.resolve(citation.path())), citation.sha256());
        write(citation.path(), "package com.atf.shop; class Order { /* revised total */ }");
        Assertions.assertNotEquals(citation.sha256(), SourceRetrieval.retrieve(root, "total", 5).getFirst().sha256());
        Assertions.assertThrows(IllegalArgumentException.class, () -> SourceRetrieval.retrieve(root, "", 5));
    }

    @Test public void declaredContextCannotSelectPrivateGeneratedOrEscapedFiles() throws Exception {
        write("config/public.json", "{\"context\":\"owned source\"}");
        for (String path : Set.of("config/account.local.properties", "CONFIG/ACCOUNT.LOCAL.PROPERTIES", ".git", "artifacts/audit.json", "target/generated.java", "a/../outside.java")) {
            write(path, "private source");
            Assertions.assertThrows(IllegalArgumentException.class, () -> SourceRetrieval.inventory(root, Set.of(path)));
        }
        Assertions.assertEquals(1, SourceRetrieval.retrieve(root, "owned source", 5, Set.of("config/public.json")).size());
        Assertions.assertTrue(SourceRetrieval.inventory(root).isEmpty());
    }

    private void write(String relative, String value) throws Exception {
        Path file = root.resolve(relative); Files.createDirectories(file.getParent()); Files.writeString(file, value);
    }

    private static String sha(Path file) throws Exception {
        return java.util.HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(file)));
    }
}
