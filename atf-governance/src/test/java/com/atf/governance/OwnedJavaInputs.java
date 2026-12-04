package com.atf.governance;

import atf.governance.evidence.CanonicalFiles;
import atf.governance.maven.MavenProject;
import atf.governance.sources.SourceInventory;
import atf.governance.sources.SourceRoot;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Assertions;

/** Admits the complete authored Java inventory of the declared reactor. */
final class OwnedJavaInputs {
    private OwnedJavaInputs() { }

    static List<Path> admit(Path checkout, List<String> modules) throws Exception {
        Assertions.assertEquals(modules, MavenProject.read(checkout.resolve("pom.xml")).modules(),
                "GOV-MODULE-INVENTORY: Repair hint: align the explicit source-owner profile with the declared reactor before scanning.");
        var selected = new ArrayList<Path>();
        for (String module : modules) {
            Path owner = checkout.resolve(module);
            var model = MavenProject.read(owner.resolve("pom.xml"));
            for (String sourceSet : List.of("main", "test")) {
                boolean test = sourceSet.equals("test");
                String directory = "src/" + sourceSet + "/java";
                if (model.declaresSourceDirectory(test))
                    Assertions.assertEquals(directory, test ? model.testSourceDirectory() : model.sourceDirectory(),
                            "GOV-SOURCE-OWNER: Repair hint: keep Maven inputs at " + module + "/" + directory
                                    + " or update the source-owner policy and package checks together.");
                try {
                    var source = SourceRoot.admit(checkout, owner, directory, test);
                    selected.addAll(SourceInventory.requireFiles(checkout, List.of(source)));
                } catch (IOException invalid) {
                    throw new IOException("GOV-INVENTORY: Repair hint: restore a canonical Java source set with authored files at "
                            + module + "/" + directory, invalid);
                }
            }
        }
        Set<Path> admitted = Set.copyOf(selected);
        var misplaced = CanonicalFiles.inventory(checkout, Set.of(".git", "target")).stream()
                .filter(entry -> !entry.directory() && entry.relative().endsWith(".java") && !admitted.contains(entry.path()))
                .map(CanonicalFiles.Entry::relative).toList();
        if (!misplaced.isEmpty()) throw new IOException("GOV-SOURCE-OWNER: " + misplaced
                + " | Repair hint: move authored Java under src/main/java or src/test/java of a declared reactor module.");
        return List.copyOf(selected);
    }
}
