package com.atf.governance;

import atf.governance.jvm.JavaSourceFacts;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.Tree;
import com.sun.source.util.TreeScanner;
import java.util.ArrayList;
import java.util.List;

/** Consumer budgets apply to actual shared AST declaration spans, including comments and blank lines. */
final class JavaStructureRules {
    private JavaStructureRules() { }


    static List<BoundaryRules.Finding> inspect(JavaSourceFacts source, String path, String code) {
        var findings = new ArrayList<BoundaryRules.Finding>();
        for (var declaration : source.declarations()) {
            if (declaration.start() < 0 || declaration.end() <= declaration.start()) continue;
            boolean method = declaration.kind().equals("METHOD");
            if (method && !declaration.hasBody()) continue;
            int maximum = method ? ConsumerGovernancePolicy.METHOD_LINES : ConsumerGovernancePolicy.CLASS_LINES;
            long firstLine = source.tree().getLineMap().getLineNumber(declaration.start());
            long lines = source.tree().getLineMap().getLineNumber(declaration.end() - 1) - firstLine + 1;
            if (lines > maximum) findings.add(new BoundaryRules.Finding(method ? "CODE-METHOD-SIZE" : "CODE-CLASS-SIZE", path,
                    declaration.name() + " at line " + firstLine + " spans " + lines + " lines; maximum " + maximum,
                    "Split by responsibility with named helpers or collaborators; keep the oracle and failure ownership intact. Comments and blank lines inside the declaration count."));
        }
        inspectSeparation(source, path, code, findings);
        return List.copyOf(findings);
    }

    private static void inspectSeparation(JavaSourceFacts source, String path, String code, List<BoundaryRules.Finding> findings) {
        new TreeScanner<Void,Void>() {
            @Override public Void visitClass(ClassTree type, Void unused) {
                MethodTree previous = null;
                for (Tree member : type.getMembers()) {
                    if (member instanceof MethodTree next) {
                        if (previous != null) {
                            long end = source.positions().getEndPosition(source.tree(), previous);
                            long start = source.positions().getStartPosition(source.tree(), next);
                            if (end >= 0 && start >= end && start <= code.length() && !blankLineInGap(code.substring((int)end, (int)start)))
                                findings.add(new BoundaryRules.Finding("CODE-METHOD-SEPARATION", path,
                                        previous.getName() + " -> " + next.getName() + " at line " + source.tree().getLineMap().getLineNumber(start),
                                        "Insert a blank physical line between adjacent methods or constructors. Keep annotations and leading documentation with their declaration; comment-only and comment-internal blank lines do not count. Owner: atf-governance/src/main/java/com/atf/governance/JavaStructureRules.java. Recheck: mvn -pl atf-governance -am verify."));
                        }
                        previous = next;
                    } else previous = null;
                }
                return super.visitClass(type, unused);
            }
        }.scan(source.tree(), null);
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
