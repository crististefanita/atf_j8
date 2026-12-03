package com.atf.governance.documentation;

import com.atf.governance.DocumentationRules;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class MarkdownAnchorsTest {
    @Test public void existingFileDoesNotRepairAMissingLocalFragment(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("owner.md"), "# Owned contract\n");
        assertRejectedFragment(root, "[Owner](owner.md#missing)", "missing");
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "[Owner](owner.md#owned-contract)").isEmpty());
    }

    @Test public void localExplicitIdsAndRepeatedHeadingSlugsRemainAddressable(@TempDir Path root) throws Exception {
        String text = "<a id=\"stable-contract\"></a>\n# Contract revizuit\n\n## Scope\n\n## Scope\n";
        Files.writeString(root.resolve("README.md"), text);
        String links = "[Stable](#stable-contract) [Heading](#contract-revizuit) [Second](#scope-1)";
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", text + "\n" + links).isEmpty());
    }

    @Test public void commentsAndCodeExamplesCannotSupplyARealNavigationTarget(@TempDir Path root) throws Exception {
        String text = "<!-- <a id=\"fake\"></a> -->\n<a data-id=\"metadata-only\" data-note=\"id='quoted-only'\"></a>\n"
                + "```markdown\n# Example only\n```\n# Real\n";
        Files.writeString(root.resolve("README.md"), text);
        for (String fragment : List.of("fake", "example-only", "metadata-only", "quoted-only"))
            assertRejectedFragment(root, text + "\n[Target](#" + fragment + ")", fragment);
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", text + "\n[Target](#real)").isEmpty());
    }

    private static void assertRejectedFragment(Path root, String text, String fragment) {
        var findings = DocumentationRules.inspect(root, "README.md", text);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("DOC-ANCHOR")
                && row.path().equals("README.md") && row.observed().contains("#" + fragment)
                && !row.hint().isBlank()), findings.toString());
    }
}
