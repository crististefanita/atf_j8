package com.atf.governance.documentation;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Keeps immutable receipts and declared external references separate from reusable source names. */
public final class GovernedIdentityText {
    private static final String TEST_CHANGE_REGISTER = "docs/governance/ATF_Test_Changes_Baseline.md";
    private static final Pattern CONTROL_BLOCK = Pattern.compile("(?ms)^```yaml\\ntestChanges:\\n.*?^```[ \\t]*$");
    private static final Pattern PRODUCER_REPOSITORY = Pattern.compile("^https://github\\.com/([\\w.-]+/[\\w.-]+)/tree/");
    // The original contents of verified historical controls are retained by their receipts.
    private static final Set<String> HISTORICAL_CONTROL_BLOCKS = Set.of(
            "ad831672212e1b6f171d99f04b6fb48c6ed7f02b12ec3a433609e7da4247ae3e",
            "6f788ad40c1aa4bd3a8f43551687a8c85e530512bd25e9df0aeedea215a6b14b",
            "e203d54873e039f980e2fae2859423ff1bd56dc9d9eb10eaa1ddbeb88d18ef1a",
            "a4daf4ee6ffa12a86e395e4c66fb1db42fbcaed7e7befb65fe7cdb69fa59a9bf",
            "32a061903d8c6fc972f56d9d6d15aa3307569a6e1b9a3e2a72134989fd24a5b6",
            "b88e030d191aba7a8783bd74629d76c88e4c2c933620712525ea97f4bc7caf04",
            "eb4037a5135e5744592876909e637c3312ac251afa3707c4a6d02e6436a528f0",
            "dce8334a7367ef1fa2ef3b10e034f00f3c4ce987ad08eef1189787dae702be78",
            "20f21eb14341770044df282fd2fdda52883f7bad491a7ece1dd66cfabc5e65e6",
            "3498962a84b535bed81a7202bbf2970dacf8e7fcfab6a9a1cf2803f55a7b7739",
            "f0baa88a16e25a60d038477c7c4aa4fe470121c6946f3ac779b21aaffb63f649",
            "2efffa1d0b1bd8a3945d6c13b11e10676a9d57d989155cd32428b735a27d6b5b",
            "844e28e083a6f826a4ca0dba4165549532d6e769d721e82529c3b34d825208bf");
    private final Pattern workflowProducerReferences;

    public GovernedIdentityText(Path root) throws IOException {
        var provenance = new ObjectMapper().readTree(Files.readString(root.resolve("lib/library-provenance.json")));
        String source = provenance.path("libraries").path(0).path("producerSource").asText();
        var repository = PRODUCER_REPOSITORY.matcher(source);
        if (!repository.find()) throw new IOException("Declare the published producer repository in library provenance.");
        String producer = Pattern.quote(repository.group(1));
        workflowProducerReferences = Pattern.compile("(?m)^(\\h*repository:\\h+)" + producer + "(?=\\h*(?:#.*)?$)"
                + "|^(\\h*-?\\h*uses:\\h+)" + producer + "(?=/\\.github/actions/[a-z0-9-]+@[a-f0-9]{40}\\h*(?:#.*)?$)");
    }

    public String forInspection(String relative, String text) throws NoSuchAlgorithmException {
        if (relative.startsWith(".github/workflows/") && (relative.endsWith(".yml") || relative.endsWith(".yaml")))
            return workflowProducerReferences.matcher(text).replaceAll("$1$2");
        return relative.equals(TEST_CHANGE_REGISTER) ? withoutHistoricalControls(text) : text;
    }

    public static String withoutHistoricalControls(String text) throws NoSuchAlgorithmException {
        var digest = MessageDigest.getInstance("SHA-256");
        return CONTROL_BLOCK.matcher(text.replace("\r\n", "\n")).replaceAll(block -> {
            String content = block.group();
            String hash = HexFormat.of().formatHex(digest.digest(content.getBytes(StandardCharsets.UTF_8)));
            return HISTORICAL_CONTROL_BLOCKS.contains(hash) ? "" : Matcher.quoteReplacement(content);
        });
    }
}
