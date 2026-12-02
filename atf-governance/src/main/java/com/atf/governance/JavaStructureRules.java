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

    static List<BoundaryRules.Finding> inspect(CompilationUnitTree unit, SourcePositions positions, String path, String source) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        new TreeScanner<Void,Void>() {
            @Override public Void visitMethod(MethodTree method, Void unused) {
                if (method.getBody() != null) measure(method, method.getName().toString(), 100, "CODE-METHOD-SIZE");
                return super.visitMethod(method, unused);
            }

            @Override public Void visitClass(ClassTree type, Void unused) {
                measure(type, type.getSimpleName().toString(), 320, "CODE-CLASS-SIZE");
                MethodTree previous = null;
                for (Tree member : type.getMembers()) {
                    if (member instanceof MethodTree next) {
                        if (previous != null) {
                            long end = positions.getEndPosition(unit, previous), start = positions.getStartPosition(unit, next);
                            if (end >= 0 && start >= end && start <= source.length() && !blankLineInGap(source.substring((int)end, (int)start)))
                                findings.add(new BoundaryRules.Finding("CODE-METHOD-SEPARATION", path,
                                        previous.getName() + " -> " + next.getName() + " at line " + unit.getLineMap().getLineNumber(start),
                                        "Insert a blank physical line between adjacent methods or constructors. Keep annotations and leading documentation with their declaration; comment-only and comment-internal blank lines do not count. Owner: atf-governance/src/main/java/com/atf/governance/JavaStructureRules.java. Recheck: mvn -pl atf-governance -am verify."));
                        }
                        previous = next;
                    } else previous = null;
                }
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

    static boolean blankLineInGap(String gap) {
        boolean block = false, lineComment = false, content = true;
        for (int index = 0; index < gap.length(); index++) {
            char current = gap.charAt(index), next = index + 1 < gap.length() ? gap.charAt(index + 1) : '\0';
            if (current == '\r' || current == '\n') {
                if (!content && !block && !lineComment) return true;
                if (current == '\r' && next == '\n') index++;
                lineComment = false; content = block;
            } else if (block) {
                content = true;
                if (current == '*' && next == '/') { block = false; index++; }
            } else if (lineComment) content = true;
            else if (current == '/' && (next == '*' || next == '/')) {
                block = next == '*'; lineComment = next == '/'; content = true; index++;
            } else if (!Character.isWhitespace(current)) content = true;
        }
        return false;
    }
}
