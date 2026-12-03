package com.atf.governance;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class JavaSeparationRulesTest {
    private static final String PATH = "atf-ui/src/main/java/com/atf/ui/Probe.java";

    @Test public void whitespaceOnlyPhysicalLinesAreAcceptedAndFindingsNameTheActualNextLine() throws Exception {
        String source = "package com.atf.ui;\nclass Probe {\nvoid first() {}\nvoid second() {}\n}";
        var findings = BoundaryRules.inspect("atf-ui", PATH, source);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("CODE-METHOD-SEPARATION")
                && row.path().equals(PATH) && row.observed().contains("line 4")
                && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings::toString);
        var repaired = BoundaryRules.inspect("atf-ui", PATH, source.replace("\nvoid second()", "\n \t\nvoid second()"));
        Assertions.assertTrue(repaired.isEmpty(), repaired::toString);
    }
}
