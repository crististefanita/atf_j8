package com.atf.governance.documentation;

import com.atf.governance.DocumentationRules;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

public final class MarkdownAnchorsTest {
    @Test public void existingFileDoesNotRepairAMissingLocalFragment(@TempDir Path root) throws Exception {
        Files.writeString(root.resolve("owner.md"), "# Owned contract\n");
        var findings = DocumentationRules.inspect(root, "README.md", "[Owner](owner.md#missing)");
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("DOC-ANCHOR") && !row.hint().isBlank()));
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", "[Owner](owner.md#owned-contract)").isEmpty());
    }

    @Test public void localExplicitIdsAndRepeatedHeadingSlugsRemainAddressable(@TempDir Path root) throws Exception {
        String text = "<a id=\"stable-contract\"></a>\n# Contract revizuit\n\n## Scope\n\n## Scope\n";
        Files.writeString(root.resolve("README.md"), text);
        Assertions.assertTrue(DocumentationRules.inspect(root, "README.md", text + "\n[Stable](#stable-contract) [Second](#scope-1)").isEmpty());
        Assertions.assertTrue(MarkdownAnchors.declared(text).contains("contract-revizuit"));
    }

    @Test public void commentsAndCodeExamplesCannotSupplyARealNavigationTarget() {
        String text = "<!-- <a id=\"fake\"></a> -->\n<span data-id=\"metadata-only\" data-note=\"id='quoted-only'\"></span>\n```markdown\n# Example only\n```\n# Real\n";
        var anchors = MarkdownAnchors.declared(text);
        Assertions.assertFalse(anchors.contains("fake"));
        Assertions.assertFalse(anchors.contains("example-only"));
        Assertions.assertFalse(anchors.contains("metadata-only"));
        Assertions.assertFalse(anchors.contains("quoted-only"));
        Assertions.assertTrue(anchors.contains("real"));
    }
}
