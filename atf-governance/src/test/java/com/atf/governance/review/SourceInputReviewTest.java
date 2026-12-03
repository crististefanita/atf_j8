package com.atf.governance.review;

import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Local inventory policy stays independent of the shared canonical-file/byte mechanism. */
public final class SourceInputReviewTest {
    @TempDir Path root;

    @Test public void exactOwnedInventoryUsesCurrentBytesAndPreservesStaleDiagnostics() throws Exception {
        Path file = write("owned.txt", "original\n");
        var observed = JsonEvidence.object().put("owned.txt", CanonicalFiles.digest(file));
        Assertions.assertTrue(BundleReview.inspectInputs(root, Set.of("owned.txt"), observed).isEmpty());
        Files.writeString(file, "changed\n");
        var stale = BundleReview.inspectInputs(root, Set.of("owned.txt"), observed);
        Assertions.assertEquals(List.of("RAG-STALE"), stale.stream().map(BundleReview.Finding::rule).toList());
        Assertions.assertEquals("owned.txt", stale.getFirst().path());
        Files.writeString(file, "original\n");
        Assertions.assertTrue(BundleReview.inspectInputs(root, Set.of("owned.txt"), observed).isEmpty());
        for (String invalid : List.of("", "A".repeat(64), "not-a-sha256")) {
            observed.put("owned.txt", invalid);
            Assertions.assertEquals("RAG-STALE", BundleReview.inspectInputs(root, Set.of("owned.txt"), observed).getFirst().rule());
        }
    }

    @Test public void missingExtraAndEmptyInventoriesCannotReduceTheRequiredOwnerClosure() throws Exception {
        Path file = write("owned.txt", "owned"); Path extra = write("extra.txt", "extra");
        var observed = JsonEvidence.object();
        Assertions.assertEquals(List.of("RAG-SOURCE-MISSING"), BundleReview.inspectInputs(root, Set.of("owned.txt"), observed)
                .stream().map(BundleReview.Finding::rule).toList());
        Assertions.assertFalse(BundleReview.inspectInputs(root, Set.of(), observed).isEmpty());
        observed.put("owned.txt", CanonicalFiles.digest(file)).put("extra.txt", CanonicalFiles.digest(extra));
        Assertions.assertEquals(List.of("RAG-SOURCE-MISSING"), BundleReview.inspectInputs(root, Set.of("owned.txt"), observed)
                .stream().map(BundleReview.Finding::rule).toList());
        observed.put("extra.txt", "0".repeat(64));
        Assertions.assertEquals(Set.of("RAG-SOURCE-MISSING", "RAG-STALE"), BundleReview.inspectInputs(root, Set.of("owned.txt"), observed)
                .stream().map(BundleReview.Finding::rule).collect(java.util.stream.Collectors.toSet()));
        observed.remove("extra.txt");
        Assertions.assertTrue(BundleReview.inspectInputs(root, Set.of("owned.txt"), observed).isEmpty());
    }

    @Test public void sharedCanonicalRejectionRetainsTheExistingRagPathFailureBoundary() throws Exception {
        write("owned.txt", "owned"); Files.createDirectory(root.resolve("folder"));
        for (String relative : List.of("../owned.txt", "./owned.txt", "/owned.txt", "C:/owned.txt", "a\\b", "a//b", "missing.txt", "folder")) {
            var observed = JsonEvidence.object().put(relative, "0".repeat(64));
            var invalid = Assertions.assertThrows(IllegalArgumentException.class,
                    () -> BundleReview.inspectInputs(root, Set.of(relative), observed), relative);
            Assertions.assertTrue(invalid.getMessage().contains("RAG-PATH"), relative);
        }
        var repaired = JsonEvidence.object().put("owned.txt", CanonicalFiles.digest(root.resolve("owned.txt")));
        Assertions.assertTrue(BundleReview.inspectInputs(root, Set.of("owned.txt"), repaired).isEmpty());
    }

    @Test public void wrongDigestValueKindsRemainRejectedWithoutChangingTheDeclaredInventory() throws Exception {
        write("owned.txt", "owned");
        for (String literal : List.of("null", "42", "true", "[]", "{}")) {
            var observed = JsonEvidence.object(); observed.set("owned.txt", JsonEvidence.read(literal));
            Assertions.assertEquals(List.of("RAG-STALE"), BundleReview.inspectInputs(root, Set.of("owned.txt"), observed)
                    .stream().map(BundleReview.Finding::rule).toList());
        }
    }

    private Path write(String relative, String text) throws Exception {
        Path file = root.resolve(relative); Files.writeString(file, text); return file;
    }
}
