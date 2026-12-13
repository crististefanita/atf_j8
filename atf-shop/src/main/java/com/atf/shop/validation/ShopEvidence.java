package com.atf.shop.validation;

import com.atf.core.Comparison;
import com.atf.core.ElementState;
import com.atf.core.NetworkValidation;
import com.atf.shop.pages.ShopControl;
import com.atf.ui.UiActions;
import java.util.ArrayList;
import java.util.List;

/** Each checkpoint owns its assertions; unified flow retains each original observation until completion. */
public final class ShopEvidence {
    private final UiActions ui;
    private final boolean unified;
    private final List<Comparison> accumulated = new ArrayList<>();
    private boolean terminal;

    public ShopEvidence(UiActions ui, boolean unified) {
        this.ui = ui;
        this.unified = unified;
    }

    public ElementState ready(ShopControl control) {
        return ui.await("Visible " + control.label(), control.selector(), () -> ui.observe(control.selector()), ElementState::visible);
    }

    public List<Comparison> rendered(ShopControl... controls) {
        var comparisons = new ArrayList<Comparison>();
        for (ShopControl control : controls) {
            ElementState actual = ready(control);
            comparisons.add(new Comparison("Rendered · " + control.label(), "count >= 1 and area > 0",
                    "count=" + actual.count() + "; area=" + Math.round(actual.width()) + "x" + Math.round(actual.height()),
                    actual.count() > 0 && actual.width() > 0 && actual.height() > 0 && actual.visible()));
        }
        return comparisons;
    }

    public List<Comparison> interactive(ShopControl... controls) {
        var comparisons = new ArrayList<Comparison>();
        for (ShopControl control : controls) {
            var actual = ui.observe(control.selector());
            comparisons.add(new Comparison("Interactive · " + control.label(), "visible and enabled", "visible=" + actual.visible() + "; enabled=" + actual.enabled(),
                    actual.visible() && actual.enabled()));
        }
        return comparisons;
    }

    public void checkpoint(String title, List<Comparison> comparisons, List<NetworkValidation> api) {
        if (!unified) {
            ui.checkpoint(title, "Practice Shop", comparisons, api);
            return;
        }
        if (!api.isEmpty()) {
            throw new IllegalArgumentException("The imported unified variant owns UI evidence only");
        }
        accumulated.addAll(comparisons.stream().map(row -> new Comparison(title + " · " + row.name(), row.expected(), row.actual(), row.passed())).toList());
        if (comparisons.stream().anyMatch(row -> !row.passed())) {
            publish("Purchase flow interrupted");
        }
    }

    public void finish() {
        if (unified && !terminal) {
            publish("Complete guest purchase flow");
        }
    }

    private void publish(String title) {
        terminal = true;
        ui.checkpoint(title, "Practice Shop", List.copyOf(accumulated), List.of());
    }

    public void interrupted(Throwable primary) {
        if (!unified || terminal || accumulated.isEmpty()) {
            return;
        }
        accumulated.add(new Comparison("Purchase completion", "complete journey", "interrupted before completion", false));
        try { publish("Purchase flow interrupted"); }
        catch (RuntimeException | AssertionError secondary) {
            if (primary != secondary) {
                primary.addSuppressed(secondary);
            }
        }
    }
}
