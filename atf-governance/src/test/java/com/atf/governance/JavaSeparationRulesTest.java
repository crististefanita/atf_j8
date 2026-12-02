package com.atf.governance;

import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class JavaSeparationRulesTest {
    private static final String PATH = "atf-ui/src/main/java/com/atf/ui/Probe.java";

    @Test public void adjacentMethodsAndConstructorsRequireAnActualBlankLineAndAcceptTheirRepair() throws Exception {
        for (String[] pair : List.of(new String[]{"void first() {}", "void second() {}"},
                new String[]{"Probe() {}", "Probe(int value) {}"}, new String[]{"Probe() {}", "void second() {}"})) {
            for (String gap : List.of(" ", "\n", "\r\n")) refused(type(pair[0] + gap + pair[1]));
            accepted(type(pair[0] + "\n\n" + pair[1]));
        }
    }

    @Test public void commentOnlyLinesAndBlankLinesInsideCommentsCannotSupplySeparation() throws Exception {
        for (String gap : List.of("\n// Next operation\n", "\n/*\n\n*/\n", "\n/**\n * Next operation.\n *\n */\n")) {
            refused(type("void first() {}" + gap + "void second() {}"));
            accepted(type("void first() {}\n" + gap + "void second() {}"));
        }
        accepted(type("void first() {} // Previous operation\n\n/** Next operation. */\nvoid second() {}"));
    }

    @Test public void annotationsBelongToTheirMethodAndCannotDonateInternalBlankLines() throws Exception {
        String next = "@SuppressWarnings({\n\"unused\",\n\n\"unchecked\"})\nvoid second() {}";
        refused(type("void first() {}\n" + next));
        accepted(type("void first() {}\n\n" + next));
    }

    @Test public void bodylessInterfaceMethodsRecordsAndAnonymousTypesKeepTheirOwnBoundaries() throws Exception {
        for (String source : List.of("interface Probe { void first();\nvoid second(); }",
                "record Probe(int value) { Probe { }\nint doubled() { return value * 2; } }",
                "class Probe { Object worker = new Object() { void first() {}\nvoid second() {} }; }")) {
            refused("package com.atf.ui; " + source);
            accepted("package com.atf.ui; " + source.replace("\n", "\n\n"));
        }
        accepted(type("void first() {}\nint value;\nvoid second() {}"));
    }

    @Test public void stringsTextBlocksAndNestedBodiesNeverBecomeAdjacentMemberDeclarations() throws Exception {
        String literal = "String example = \"void first() {} void second() {}\";\n";
        String block = "String script = \"\"\"\nvoid first() {}\n\nvoid second() {}\n\"\"\";\n";
        accepted(type(literal + block + "void only() { Runnable value = () -> { }; }"));
        accepted(type("void outer() { class Nested { void only() {} } }\n\nvoid next() {}"));
    }

    @Test public void whitespaceOnlyPhysicalLinesAreAcceptedAndFindingsNameTheActualNextLine() throws Exception {
        for (String gap : List.of("\n\n", "\r\n\r\n", "\n \t\n"))
            accepted(type("void first() {}" + gap + "void second() {}"));
        var findings = inspect("package com.atf.ui;\nclass Probe {\nvoid first() {}\nvoid second() {}\n}");
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("CODE-METHOD-SEPARATION")
                && row.observed().contains("line 4")), findings.toString());
    }

    private static String type(String members) {
        return "package com.atf.ui; class Probe { " + members + " }";
    }

    private static List<BoundaryRules.Finding> inspect(String source) throws Exception {
        return BoundaryRules.inspect("atf-ui", PATH, source);
    }

    private static void accepted(String source) throws Exception {
        var findings = inspect(source);
        Assertions.assertTrue(findings.isEmpty(), findings.toString());
    }

    private static void refused(String source) throws Exception {
        var findings = inspect(source);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("CODE-METHOD-SEPARATION")
                && row.path().equals(PATH) && row.hint().contains("Owner:") && row.hint().contains("Recheck:")), findings.toString());
    }
}
