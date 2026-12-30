package com.atf.governance;

import atf.governance.documentation.links.DocumentationLinkTargets;
import atf.governance.documentation.links.DocumentationLocalLinks;
import atf.governance.documentation.links.MarkdownLinkSyntax;
import atf.governance.jvm.JavaSourceFacts;
import atf.governance.jvm.JavaSourceParser;
import atf.governance.markdown.MarkdownChecks;
import atf.governance.markdown.MarkdownCodeSpans;
import atf.governance.markdown.MarkdownSource;
import com.sun.source.tree.ClassTree;
import com.sun.source.tree.MethodTree;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

final class JavaDocumentationLinks {
    private static final String SHOP_README = "atf-shop/README.md";
    private static final Pattern JAVA_LINES = Pattern.compile("L([0-9]+)(?:-L([0-9]+))?");
    private static final String IDENTIFIER = "\\p{javaJavaIdentifierStart}\\p{javaJavaIdentifierPart}*";
    private static final Pattern METHOD_LABEL = Pattern.compile("(" + IDENTIFIER + ")\\.(" + IDENTIFIER + ")");

    private JavaDocumentationLinks() { }

    static List<MarkdownChecks.Check> inspect(Path root, String relative, MarkdownSource markdown) {
        var findings = new ArrayList<MarkdownChecks.Check>();
        var profile = GovernanceProfiles.DOCUMENT_LINKS;
        var visible = markdown.visibleLines();
        var inventory = MarkdownLinkSyntax.extract(visible, profile.mode(), profile.includeImages(), profile.maskInlineCode());
        for (var link : inventory.targets().stream().distinct().toList()) {
            var target = resolve(root, root.resolve(relative), link.destination());
            if (target == null || !target.file().getFileName().toString().endsWith(".java")) continue;
            var fragment = JAVA_LINES.matcher(target.anchor());
            if (fragment.matches()) {
                var methods = relative.equals(SHOP_README)
                        ? methodsLinkedOn(visible.get(link.line() - 1), link.destination()) : List.<MethodLabel>of();
                inspectTarget(root, target, link, parseRange(fragment), methods, findings);
            }
        }
        return findings;
    }

    private static DocumentationLinkTargets.Local resolve(Path root, Path document, String destination) {
        try {
            return DocumentationLinkTargets.resolve(root, document, destination).orElse(null);
        } catch (IllegalArgumentException nonPortable) {
            return null;
        }
    }

    private static void inspectTarget(Path root, DocumentationLinkTargets.Local target,
                                      DocumentationLocalLinks.Destination link, LineRange range,
                                      List<MethodLabel> methods, List<MarkdownChecks.Check> findings) {
        if (!Files.isRegularFile(target.file())) return;
        try {
            var file = target.file().toRealPath();
            if (!file.startsWith(root.toRealPath()) || !Files.isRegularFile(file)) return;
            String source = Files.readString(file);
            long lines = source.lines().count();
            if (range == null || range.first() < 1 || range.last() < range.first() || range.last() > lines) {
                findings.add(new MarkdownChecks.Check("DOC-JAVA-RANGE", link.line(),
                        "Java link " + link.destination() + " is outside the " + lines + "-line source or has unordered endpoints",
                        "Use an ordered, one-based interval in the linked Java source."));
            } else if (!methods.isEmpty()) {
                checkDeclarations(source, link, range, methods, findings);
            }
        } catch (IOException unreadable) {
            findings.add(new MarkdownChecks.Check("DOC-JAVA-RANGE", link.line(),
                    "Cannot read the Java source for " + link.destination(),
                    "Restore the readable Java source and its line interval."));
        }
    }

    private static LineRange parseRange(Matcher fragment) {
        try {
            int first = Integer.parseInt(fragment.group(1));
            String last = fragment.group(2);
            return new LineRange(first, last == null ? first : Integer.parseInt(last));
        } catch (NumberFormatException oversized) {
            return null;
        }
    }

    private static List<MethodLabel> methodsLinkedOn(String line, String destination) {
        var links = MarkdownLinkSyntax.INLINE.matcher(line);
        var code = MarkdownCodeSpans.ranges(line);
        var methods = new ArrayList<MethodLabel>();
        while (links.find()) {
            int start = links.start();
            if (MarkdownCodeSpans.escaped(line, start) || start > 0 && line.charAt(start - 1) == '!'
                    || code.stream().anyMatch(span -> start >= span.opening() && start < span.end())
                    || !links.group(1).strip().equals(destination)) continue;
            String label = line.substring(start + 1, links.start(1) - 2).strip();
            if (label.startsWith("`") && label.endsWith("`") && label.length() > 2) {
                label = label.substring(1, label.length() - 1);
            }
            var method = METHOD_LABEL.matcher(label);
            if (method.matches()) methods.add(new MethodLabel(method.group(1), method.group(2)));
        }
        return methods;
    }

    private static void checkDeclarations(String source, DocumentationLocalLinks.Destination link, LineRange range,
                                          List<MethodLabel> methods, List<MarkdownChecks.Check> findings) {
        JavaSourceFacts facts;
        try {
            facts = JavaSourceFacts.parse(source);
        } catch (JavaSourceParser.SyntaxException invalidSource) {
            findings.add(new MarkdownChecks.Check("DOC-JAVA-DECLARATION", link.line(),
                    "Cannot read Java method declarations at " + link.destination(),
                    "Restore valid Java source and link the named declaration."));
            return;
        }
        for (var method : methods) {
            if (!declaredInRange(facts, method, range)) {
                findings.add(new MarkdownChecks.Check("DOC-JAVA-DECLARATION", link.line(),
                        "Java link " + link.destination() + " does not contain the declaration of "
                                + method.owner() + "." + method.method(),
                        "Move the link interval to the named method in its Java source."));
            }
        }
    }

    private static boolean declaredInRange(JavaSourceFacts facts, MethodLabel label, LineRange range) {
        for (var type : facts.tree().getTypeDecls()) {
            if (!(type instanceof ClassTree owner) || !owner.getSimpleName().contentEquals(label.owner())) continue;
            for (var member : owner.getMembers()) {
                if (member instanceof MethodTree method && method.getName().contentEquals(label.method())
                        && range.contains(declarationLine(facts, method))) return true;
            }
        }
        return false;
    }

    private static long declarationLine(JavaSourceFacts facts, MethodTree method) {
        if (method.getReturnType() == null) return -1;
        long returnEnd = facts.positions().getEndPosition(facts.tree(), method.getReturnType());
        if (returnEnd < 0 || returnEnd >= facts.codeOnly().length()) return -1;
        var name = Pattern.compile("\\s*(" + Pattern.quote(method.getName().toString()) + ")\\s*\\(")
                .matcher(facts.codeOnly()).region((int) returnEnd, facts.codeOnly().length());
        return name.lookingAt() ? facts.tree().getLineMap().getLineNumber(name.start(1)) : -1;
    }

    private record MethodLabel(String owner, String method) { }

    private record LineRange(int first, int last) {
        boolean contains(long line) { return first <= line && line <= last; }
    }
}
