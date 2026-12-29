package com.atf.selenium;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Base64;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/** Tracks the browser tree and recovers a failed Windows launch by its private profile. */
final class OwnedChrome {
    private static final String FIND_PROFILE_OWNER = """
            $ErrorActionPreference = 'Stop'
            $profile = [regex]::Escape($env:ATF_CHROME_PROFILE)
            $match = '(?:^|\\s)(?:"--user-data-dir=' + $profile + '"|--user-data-dir=(?:"' + $profile + '"|' + $profile + '))(?=\\s|$)'
            Get-CimInstance Win32_Process -Filter "Name = 'chrome.exe' OR Name = 'chrome-headless-shell.exe'" |
                Where-Object { $_.CommandLine -match $match } |
                ForEach-Object { $_.ProcessId }
            """;
    private ProcessHandle browser;
    private final Set<ProcessHandle> processes = new LinkedHashSet<>();

    void attach(Object capability) {
        if (capability instanceof Number pid && pid.longValue() > 0) {
            browser = ProcessHandle.of(pid.longValue()).orElse(null);
            if (browser != null) processes.add(browser);
        }
    }

    void rememberTree() {
        if (browser != null && browser.isAlive()) remember(browser);
    }

    void terminateSurvivors(Path profile) throws IOException, InterruptedException {
        rememberTree();
        try {
            if (browser == null || !browser.isAlive()) findProfileOwner(profile);
        } finally {
            for (var process : processes) {
                if (process.isAlive()) process.destroyForcibly();
            }
        }
    }

    private void remember(ProcessHandle root) {
        processes.add(root);
        try (var descendants = root.descendants()) {
            descendants.forEach(processes::add);
        }
    }

    private void findProfileOwner(Path profile) throws IOException, InterruptedException {
        var command = Base64.getEncoder().encodeToString(FIND_PROFILE_OWNER.getBytes(StandardCharsets.UTF_16LE));
        var lookup = new ProcessBuilder("powershell.exe", "-NoLogo", "-NoProfile", "-NonInteractive",
                "-EncodedCommand", command).redirectError(ProcessBuilder.Redirect.DISCARD);
        lookup.environment().put("ATF_CHROME_PROFILE", profile.toString());
        var query = lookup.start();
        try {
            if (!query.waitFor(30, TimeUnit.SECONDS)) {
                throw new IOException("Timed out locating Chrome by its private profile");
            }
            if (query.exitValue() != 0) {
                throw new IOException("Windows Chrome profile lookup failed with exit " + query.exitValue());
            }
            try (var output = query.inputReader()) {
                output.lines().map(String::strip).filter(line -> !line.isEmpty())
                        .mapToLong(Long::parseLong).forEach(pid -> ProcessHandle.of(pid).ifPresent(this::remember));
            }
        } finally {
            if (query.isAlive()) query.destroyForcibly();
        }
    }
}
