package com.atf.governance;

import atf.governance.changes.TestChangeGate;
import com.atf.core.RunConfiguration;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.LocalDate;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

/** Runs the published gate against this project's declared test and evidence owners. */
public final class ProtectedTestChangesIT {
    private static final String PROTECTED_PATHS = "atf-governance/contracts/test-change-paths.txt";

    @Test
    public void protectedChangesHaveAnEligibleControl() throws Exception {
        Path root = RunConfiguration.findRoot();
        String base = TestChangeGate.baseRef(System.getProperty(TestChangeGate.BASE_PROPERTY), System.getenv());
        Assertions.assertTrue(base.matches("[a-f0-9]{40}|[a-f0-9]{64}"),
                () -> "TEST-CHANGE-BASE: Supply the full ancestor commit through " + TestChangeGate.BASE_PROPERTY
                        + " or " + TestChangeGate.BASE_ENV + ".");
        String evidence = System.getProperty(TestChangeGate.EVIDENCE_DIRECTORY_PROPERTY, "");
        var protectedPaths = Files.readAllLines(root.resolve(PROTECTED_PATHS));
        for (String module : ConsumerGovernancePolicy.MODULES)
            Assertions.assertTrue(protectedPaths.contains(module + "/pom.xml")
                            && (protectedPaths.contains(module + "/src/") || protectedPaths.contains(module + "/src/test/")),
                    () -> "TEST-CHANGE-PROFILE " + PROTECTED_PATHS + ": Protect test sources and selection POM for " + module + ".");
        var result = TestChangeGate.evaluate(root, base, Path.of("docs/feedback"),
                Path.of("docs/governance/ATF_Test_Changes_Baseline.md"),
                protectedPaths, LocalDate.now(Clock.systemUTC()),
                evidence.isBlank() ? null : Path.of(evidence));
        Assertions.assertTrue(result.accepted(), () -> "Test-change review for " + result.base() + System.lineSeparator()
                + String.join(System.lineSeparator(), result.violations()));
    }
}
