package com.atf.governance.changes;

import atf.governance.changes.TestChangeCli;
import atf.governance.changes.TestChangeGate;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

final class TestChangeReceipt {
    private static final Set<String> MAVEN_OPTIONS = Set.of("-B", "-ntp", "-o", "-am",
            "-Dsurefire.failIfNoSpecifiedTests=false");

    private TestChangeReceipt() { }

    public static void main(String[] args) throws Exception {
        if (args.length == 0 || !args[0].equals("plan")) {
            System.exit(TestChangeCli.run(args, System.out, System.err));
            return;
        }

        Path root = Path.of(args[1]).toRealPath();
        var control = TestChangeGate.readControls(root, Path.of("docs/feedback"),
                        Path.of("docs/governance/ATF_Test_Changes_Baseline.md")).stream()
                .filter(row -> row.id().equals(args[2]) && row.status().equals("ACTIVE"))
                .findFirst().orElseThrow(() -> new IllegalArgumentException("Expected an ACTIVE owner control"));

        var options = new ArrayList<String>();
        List<String> words = List.of(control.proof().replace("\"", "").replace("'", "").strip().split("\\s+"));
        if (!words.getFirst().equals("mvn") || !words.getLast().equals("test")) throw unsupported();
        boolean selected = false;
        boolean modules = false;
        for (int i = 1; i < words.size() - 1; i++) {
            String word = words.get(i);
            if (MAVEN_OPTIONS.contains(word)) continue;
            if (word.equals("-pl") && !modules && i < words.size() - 2) {
                String list = words.get(++i);
                for (String module : list.split(",", -1)) {
                    if (!module.matches("atf-[a-z][a-z0-9-]*") || !Files.isRegularFile(root.resolve(module + "/pom.xml"))) {
                        throw unsupported();
                    }
                }
                options.add("-pl");
                options.add(list);
                modules = true;
            } else if (word.matches("-Dtest=[A-Za-z_$][\\w$.]*(,[A-Za-z_$][\\w$.]*)*") && !selected) {
                options.add(word);
                selected = true;
            } else {
                throw unsupported();
            }
        }
        if (!selected || !modules) throw unsupported();
        System.out.println(control.source());
        options.forEach(System.out::println);
    }

    private static IllegalArgumentException unsupported() {
        return new IllegalArgumentException("Use an explicit Maven test selection with local reactor modules.");
    }
}
