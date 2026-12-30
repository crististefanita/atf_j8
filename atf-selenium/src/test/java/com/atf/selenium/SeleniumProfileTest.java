package com.atf.selenium;

import java.nio.file.Files;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.condition.EnabledOnOs;
import org.junit.jupiter.api.condition.OS;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/** Verifies Selenium profile cleanup on Windows when an owned process holds the journal open. */
final class SeleniumProfileTest {
    @Test
    @Timeout(25)
    @EnabledOnOs(OS.WINDOWS)
    void closesTheOwnedProcessWhenItsJournalStillBlocksProfileDeletion() throws Exception {
        var profile = SeleniumProfile.create(true);
        var workspace = profile.directory();
        var userData = Files.createDirectory(workspace.resolve("scoped_dir"));
        var journal = Files.createFile(userData.resolve("Shortcuts-journal"));
        var builder = new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command",
                "$stream = [IO.File]::Open($env:ATF_TEST_JOURNAL, 'Open', 'Read', 'None'); "
                        + "try { [Console]::WriteLine('locked'); Start-Sleep -Seconds 40 } finally { $stream.Dispose() }");
        builder.environment().put("ATF_TEST_JOURNAL", journal.toString());
        var holder = builder.start();
        try {
            assertEquals("locked", holder.inputReader().readLine());
            profile.requireOwned(Map.of("userDataDir", userData.toString()), holder.pid());
            profile.rememberChromeTree();
            profile.close();
            holder.onExit().get(5, TimeUnit.SECONDS);
            assertFalse(Files.exists(workspace));
        } finally {
            holder.destroyForcibly();
            holder.waitFor(5, TimeUnit.SECONDS);
            profile.close();
        }
    }
}
