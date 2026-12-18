package com.atf.playwright;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import com.atf.ui.ReleasePhase;
import com.atf.ui.UiEngine;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Base64;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/** Real local HTML controls exercise engine mechanics; application/provider qualification remains separate. */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public final class PlaywrightBrowserComponentIT {
    private static final Duration ACTION_BUDGET = Duration.ofSeconds(2);
    private static final String HTML = """
            <!doctype html><html lang="en"><meta charset="utf-8"><title>UI mechanics component</title>
            <style>input,select,button { display:block; margin:4px; }</style>
            <input id="text" value="original text"><input id="date" type="date" value="2024-01-02">
            <input id="disabled-text" disabled value="locked text"><button id="repair-disabled-text" data-repair="disabled-text">Enable text</button>
            <input id="readonly-text" readonly value="locked text"><button id="repair-readonly-text" data-repair="readonly-text">Unlock text</button>
            <input id="disabled-date" type="date" disabled value="2024-01-02"><button id="repair-disabled-date" data-repair="disabled-date">Enable date</button>
            <input id="readonly-date" type="date" readonly value="2024-01-02"><button id="repair-readonly-date" data-repair="readonly-date">Unlock date</button>
            <input id="fill-first" class="duplicate-fill" value="first"><input id="fill-second" class="duplicate-fill" value="second">
            <select id="select-first" class="duplicate-select"><option value="initial-first">Initial</option><option value="picked-first">Second</option></select>
            <select id="select-second" class="duplicate-select"><option value="initial-second">Initial</option><option value="picked-second">Second</option></select>
            <span class="duplicate-observe">first observation</span><span class="duplicate-observe">second observation</span>
            <span class="hidden-first" style="display:none">hidden observation</span><span class="hidden-first">visible observation</span>
            <button id="native-action">Apply local action</button><div id="status">waiting</div><div id="events"></div>
            <script>
            document.getElementById('native-action').addEventListener('click', () => {
                document.getElementById('status').textContent = 'clicked';
            });
            for (const input of document.querySelectorAll('input')) {
                for (const type of ['input', 'change']) input.addEventListener(type, () => {
                    document.getElementById('events').textContent += input.id + ':' + type + ';';
                });
            }
            for (const button of document.querySelectorAll('[data-repair]')) button.addEventListener('click', () => {
                const input = document.getElementById(button.dataset.repair); input.disabled = false; input.readOnly = false;
            });
            </script></html>
            """;
    private static final URI PAGE = URI.create("data:text/html;base64," + Base64.getEncoder().encodeToString(HTML.getBytes(StandardCharsets.UTF_8)));
    private UiEngine engine;

    @BeforeAll void openRealBrowserWithAnIndependentActionBudget() {
        Path root = RunConfiguration.findRoot();
        var configuration = new RunConfiguration(root, Engine.PLAYWRIGHT, true, Duration.ofSeconds(60), 900, 700,
                URI.create("https://component.invalid"), binary("ui.browser.binary", false), null, Path.of("target/browser-components"));
        com.microsoft.playwright.Playwright runtime = null;
        com.microsoft.playwright.Browser browser = null;
        com.microsoft.playwright.BrowserContext context = null;
        try {
            runtime = com.microsoft.playwright.Playwright.create(PlaywrightProvider.runtimeOptions());
            browser = runtime.chromium().launch(PlaywrightProvider.launchOptions(configuration));
            context = browser.newContext(new com.microsoft.playwright.Browser.NewContextOptions().setViewportSize(900, 700).setLocale("en-US"));
            var page = context.newPage();
            page.setDefaultTimeout(ACTION_BUDGET.toMillis());
            page.setDefaultNavigationTimeout(configuration.timeout().toMillis());
            engine = new PlaywrightEngine(runtime, browser, context, page, configuration.timeout().toMillis());
        } catch (RuntimeException | Error failure) {
            com.atf.core.Closeables.suppress(failure, context); com.atf.core.Closeables.suppress(failure, browser); com.atf.core.Closeables.suppress(failure, runtime);
            throw failure;
        }
    }

    @AfterAll void closeBrowser() {
        if (engine == null) return;
        engine.close();
        var phases = engine.releasePhases();
        engine.close();
        Assertions.assertEquals(List.of("context-close", "browser-close", "playwright-stop"),
                phases.stream().map(ReleasePhase::phase).toList());
        Assertions.assertTrue(phases.stream().allMatch(row -> row.status() == ReleasePhase.Status.COMPLETED
                && Double.isFinite(row.elapsedMillis()) && row.elapsedMillis() >= 0));
        Assertions.assertEquals(phases, engine.releasePhases(), "A second close leaves the original measurements intact");
        System.out.println("ATF_PLAYWRIGHT_RELEASE " + phases);
    }

    @BeforeEach void loadLocalControls() {
        engine.navigate(URI.create("about:blank")); engine.navigate(PAGE);
    }

    @Test void localNavigationClickTextDescriptionAndPngUseTheRealBrowser() {
        Assertions.assertEquals(PAGE, engine.currentUrl());
        engine.click("#native-action");
        Assertions.assertEquals("clicked", engine.text("#status"));
        Assertions.assertFalse(engine.description().isBlank());
        byte[] screenshot = engine.screenshot();
        Assertions.assertTrue(screenshot.length >= 8);
        Assertions.assertArrayEquals(new byte[]{(byte)137, 80, 78, 71, 13, 10, 26, 10}, java.util.Arrays.copyOf(screenshot, 8));
    }

    @ParameterizedTest @ValueSource(strings = {"text", "date"})
    void editableTextAndDateReceiveTheRequestedValueAndInputEvent(String id) {
        String value = replacement(id);
        engine.fill('#' + id, value);
        Assertions.assertEquals(value, engine.observe('#' + id).value());
        Assertions.assertTrue(engine.observe("#events").text().contains(id + ":input;"));
    }

    @ParameterizedTest @ValueSource(strings = {"disabled-text", "readonly-text", "disabled-date", "readonly-date"})
    void blockedControlsRemainUnchangedUntilTheUserRepairsThem(String id) {
        String original = engine.observe('#' + id).value();
        Assertions.assertThrows(RuntimeException.class, () -> engine.fill('#' + id, replacement(id)));
        Assertions.assertEquals(original, engine.observe('#' + id).value(), "A rejected fill cannot mutate an uneditable control");
        Assertions.assertEquals("", engine.observe("#events").text(), "A rejected fill cannot dispatch input/change events");
        engine.click("#repair-" + id);
        engine.fill('#' + id, replacement(id));
        Assertions.assertEquals(replacement(id), engine.observe('#' + id).value());
        Assertions.assertTrue(engine.observe("#events").text().contains(id + ":input;"));
    }

    @Test void duplicateFillChangesOnlyTheFirstMatchingControl() {
        engine.fill(".duplicate-fill", "changed");
        Assertions.assertEquals("changed", engine.observe("#fill-first").value());
        Assertions.assertEquals("second", engine.observe("#fill-second").value());
    }

    @Test void duplicateSelectChangesOnlyTheFirstMatchingControl() {
        engine.select(".duplicate-select", "Second");
        Assertions.assertEquals("picked-first", engine.observe("#select-first").value());
        Assertions.assertEquals("Second", engine.observe("#select-first").selectedText());
        Assertions.assertEquals("initial-second", engine.observe("#select-second").value());
    }

    @Test void observationReturnsTheFirstMatchAndTheCompleteMatchCount() {
        var observed = engine.observe(".duplicate-observe");
        Assertions.assertEquals(2, observed.count());
        Assertions.assertEquals("first observation", observed.text());
        Assertions.assertTrue(observed.visible());
    }

    @Test void aHiddenFirstMatchIsNotReplacedByALaterVisibleMatch() {
        var observed = engine.observe(".hidden-first");
        Assertions.assertEquals(2, observed.count());
        Assertions.assertEquals("hidden observation", observed.text());
        Assertions.assertFalse(observed.visible());
    }

    private static String replacement(String id) { return id.endsWith("date") ? "2031-02-03" : "replacement text"; }

    private static Path binary(String name, boolean required) {
        String value = System.getProperty(name, "").strip();
        if (value.isEmpty() && required) throw new IllegalStateException("Prepare the local browser component binary and set " + name);
        return value.isEmpty() ? null : Path.of(value);
    }
}
