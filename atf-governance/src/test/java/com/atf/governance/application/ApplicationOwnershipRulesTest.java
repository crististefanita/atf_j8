package com.atf.governance.application;

import com.atf.governance.maven.MavenRules;
import java.util.List;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public final class ApplicationOwnershipRulesTest {
    private static final String PARENT = "<project><modules><module>atf-shop</module></modules></project>";

    @Test public void applicationCompositionKeepsRuntimeReusableAndBothEnginesTestScoped() throws Exception {
        String owner = owner();
        Assertions.assertTrue(MavenRules.applicationOwner(PARENT, owner).isEmpty());
        for (String dependency : List.of("atf-junit", "atf-playwright", "atf-selenium", "junit-jupiter")) {
            String entry = dependency(dependency);
            assertRule(PARENT, owner.replace(entry, ""), "APP-OWNER-SCOPE");
            assertRule(PARENT, owner.replace(entry, entry.replace("test", "compile")), "APP-OWNER-SCOPE");
            assertRule(PARENT, owner.replace(entry, entry + entry), "APP-OWNER-SCOPE");
            assertRule(PARENT, owner.replace(entry, entry.replace("<groupId>", "<groupId>unowned.")), "APP-OWNER-SCOPE");
        }
        Assertions.assertTrue(MavenRules.applicationOwner(PARENT, owner).isEmpty());
    }

    @Test public void retiredOrDuplicateOwnersCannotReturnThroughTheReactorOrDependencies() throws Exception {
        assertRule(PARENT.replace("</modules>", "<module>atf-tests</module></modules>"), owner(), "APP-OWNER-REACTOR");
        assertRule(PARENT.replace("</modules>", "<module>atf-shop</module></modules>"), owner(), "APP-OWNER-REACTOR");
        var findings = MavenRules.inspect("atf-shop", "<project><dependencies><dependency><groupId>com.atf</groupId>"
                + "<artifactId>atf-tests</artifactId><scope>test</scope></dependency></dependencies></project>");
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals("MAVEN-OWNER") && row.hint().contains("forwarding")));
        Assertions.assertTrue(MavenRules.applicationOwner(PARENT, owner()).isEmpty());
    }

    @Test public void optInSelectionCannotOmitComponentsOrSilentlySuppressApplicationMethods() throws Exception {
        String owner = owner();
        for (String mutation : List.of(owner.replace("<include>**/*UiIT.java</include>", ""),
                owner.replace("<include>**/*Test.java</include>", ""), owner.replace("<failIfNoTests>true", "<failIfNoTests>false"),
                owner.replace("</configuration>", "<skipTests>true</skipTests></configuration>")))
            assertRule(PARENT, mutation, "APP-OWNER-SELECTION");
        Assertions.assertTrue(MavenRules.applicationOwner(PARENT, owner).isEmpty());
    }

    private static void assertRule(String parent, String owner, String rule) throws Exception {
        var findings = MavenRules.applicationOwner(parent, owner);
        Assertions.assertTrue(findings.stream().anyMatch(row -> row.rule().equals(rule) && row.hint().contains("Owner:")
                && row.hint().contains("Recheck:")), findings.toString());
    }

    private static String owner() {
        var dependencies = new StringBuilder();
        for (String name : List.of("atf-junit", "atf-playwright", "atf-selenium", "junit-jupiter"))
            dependencies.append(dependency(name));
        return "<project><dependencies>" + dependencies + "</dependencies><profiles><profile><id>ui</id><build><plugins><plugin>"
                + "<artifactId>maven-surefire-plugin</artifactId><configuration><includes><include>**/*Test.java</include>"
                + "<include>**/*UiIT.java</include></includes><failIfNoTests>true</failIfNoTests></configuration>"
                + "</plugin></plugins></build></profile></profiles></project>";
    }

    private static String dependency(String name) {
        String group = name.equals("junit-jupiter") ? "org.junit.jupiter" : "com.atf";
        return "<dependency><groupId>" + group + "</groupId><artifactId>" + name + "</artifactId><scope>test</scope></dependency>";
    }
}
