package com.atf.governance.review;

import com.atf.governance.review.contract.ReviewContract;
import atf.governance.evidence.CanonicalFiles;
import com.atf.api.JsonEvidence;
import com.fasterxml.jackson.databind.JsonNode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Current review inputs bind application policy independently of immutable application executions. */
public final class ReviewInputs {
    public static final String RECEIPT = "review-inputs.json";
    public static final String DOCUMENTATION = "documentation-parity.json";
    public static final String QUALITY = "quality-review.json";
    private ReviewInputs() { }

    public static Map<String, Object> capture(Path root, Path bundle) throws Exception {
        ExecutionInputs.requireCurrentOwners(root);
        var contract = ReviewContract.load(root);
        var command = new ProcessBuilder("git", "rev-parse", "HEAD").directory(root.toFile()).start();
        String commit = new String(command.getInputStream().readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).strip();
        if (command.waitFor() != 0 || !commit.matches("[a-f0-9]{40}"))
            throw ReviewContract.invalid("RAG-CONTRACT-PIN", ReviewContract.SELECTOR, "Commit the review policy before capturing its source baseline.");
        var inputs = JsonEvidence.object(); contract.inputs().forEach(inputs::put);
        if (!PinnedSource.differences(root, commit, inputs).isEmpty())
            throw ReviewContract.invalid("RAG-CONTRACT-PIN", contract.path(), "Commit the exact application contract and supporting sources; uncommitted policy cannot establish admission.");
        return Map.of("schemaVersion", 1, "manifestSha256", CanonicalFiles.digest(bundle.resolve("release.json")),
                "sourceCommit", commit, "contractInputs", contract.inputs());
    }

    static List<BundleReview.Finding> inspect(Path root, Path bundle, ReviewContract contract) throws Exception {
        return inspect(root, bundle, contract, root);
    }

    static List<BundleReview.Finding> inspect(Path root, Path bundle, ReviewContract contract, Path review) throws Exception {
        var result = new ArrayList<BundleReview.Finding>();
        var receipt = JsonEvidence.read(Files.readString(EvidenceFiles.resolve(review, RECEIPT)));
        if (!receipt.path("schemaVersion").isInt() || receipt.path("schemaVersion").intValue() != 1
                || !receipt.path("manifestSha256").asText().equals(CanonicalFiles.digest(bundle.resolve("release.json"))))
            result.add(ReviewContract.invalid("RAG-CONTRACT-BINDING", RECEIPT, "Capture the review inputs for this exact original release manifest.").finding());
        JsonNode inputs = receipt.path("contractInputs"); var expected = JsonEvidence.object(); contract.inputs().forEach(expected::put);
        if (!inputs.equals(expected))
            result.add(ReviewContract.invalid("RAG-CONTRACT-HASH", RECEIPT, "Restore the selected application policy; a different or rehashed release cannot substitute for its authority.").finding());
        for (String difference : PinnedSource.differences(root, receipt.path("sourceCommit").asText(), expected))
            result.add(ReviewContract.invalid("RAG-CONTRACT-PIN", difference, "Match the recorded committed policy baseline before admitting current evidence.").finding());
        return List.copyOf(result);
    }
}
