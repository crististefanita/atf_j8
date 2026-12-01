package com.atf.governance;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;

/** Physical AST spans are maintainability limits, not semantic quality scores. */
final class JavaStructureRules {
    private JavaStructureRules() { }

    static List<BoundaryRules.Finding> inspect(CompilationUnitTree unit, SourcePositions positions, String path) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        new TreeScanner<Void,Void>() {
            @Override public Void visitMethod(MethodTree method, Void unused) {
                if (method.getBody() != null) measure(method, method.getName().toString(), 100, "CODE-METHOD-SIZE");
                return super.visitMethod(method, unused);
            }
            @Override public Void visitClass(ClassTree type, Void unused) {
                measure(type, type.getSimpleName().toString(), 320, "CODE-CLASS-SIZE");
                return super.visitClass(type, unused);
            }
            private void measure(Tree node, String name, int maximum, String rule) {
                long first = positions.getStartPosition(unit, node), end = positions.getEndPosition(unit, node);
                if (first < 0 || end <= first) return;
                long line = unit.getLineMap().getLineNumber(first);
                long lines = unit.getLineMap().getLineNumber(end - 1) - line + 1;
                if (lines > maximum) findings.add(new BoundaryRules.Finding(rule, path,
                        name + " at line " + line + " spans " + lines + " lines; maximum " + maximum,
                        "Split by responsibility with named helpers or collaborators; keep the oracle and failure ownership intact. Comments and blank lines inside the declaration count."));
            }
        }.scan(unit, null);
        return List.copyOf(findings);
    }
}
