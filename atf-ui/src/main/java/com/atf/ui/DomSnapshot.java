package com.atf.ui;

import com.atf.core.ElementState;
import java.util.Map;

/** Both providers execute the same read-only projection of a CSS-selected element. */
public final class DomSnapshot {
    private DomSnapshot() { }

    public static final String SCRIPT = """
        selector => {
            const nodes = selector.startsWith('xpath=') ? (() => {
                const result = document.evaluate(selector.slice(6), document, null, XPathResult.ORDERED_NODE_SNAPSHOT_TYPE, null);
                return Array.from({length: result.snapshotLength}, (_, i) => result.snapshotItem(i));
            })() : document.querySelectorAll(selector), el = nodes[0];
            if (!el) return {};
            const rect = el.getBoundingClientRect(), style = getComputedStyle(el);
            return {text: (el.innerText || el.textContent || '').trim(), value: el.value || '',
                href: el.getAttribute('href') || '', selectedText: el.selectedOptions?.[0]?.textContent?.trim() || '',
                display: style.display, visibility: style.visibility,
                visible: rect.width > 0 && rect.height > 0 && style.visibility !== 'hidden' && style.display !== 'none',
                enabled: !el.disabled && el.getAttribute('aria-disabled') !== 'true',
                count: nodes.length, width: rect.width, height: rect.height};
        }
        """;

    public static ElementState from(Map<?,?> values) {
        if (values.isEmpty()) return ElementState.absent();
        return new ElementState(text(values, "text"), text(values, "value"), text(values, "href"), text(values, "selectedText"),
                text(values, "display"), text(values, "visibility"), Boolean.TRUE.equals(values.get("visible")),
                Boolean.TRUE.equals(values.get("enabled")), ((Number)values.get("count")).intValue(),
                ((Number)values.get("width")).doubleValue(), ((Number)values.get("height")).doubleValue());
    }

    private static String text(Map<?,?> values, String name) { Object value = values.get(name); return value == null ? "" : value.toString(); }
}
