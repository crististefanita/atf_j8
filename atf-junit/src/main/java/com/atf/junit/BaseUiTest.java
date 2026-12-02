package com.atf.junit;

import com.atf.core.RunConfiguration;
import com.atf.ui.UiActions;
import com.atf.ui.UiEngine;
import com.atf.ui.UiEngines;
import java.net.URI;
import org.junit.jupiter.api.extension.ExtendWith;

/** Neutral application access; the inherited Jupiter extension owns the invocation. */
@ExtendWith(UiTestExtension.class)
public abstract class BaseUiTest {
    UiTestExtension.Invocation invocation;

    protected UiEngine openEngine(RunConfiguration configuration) { return UiEngines.open(configuration); }

    protected void prepareScenario() { }

    protected final UiActions ui() { return current().actions; }

    protected final URI baseUrl() { return current().configuration.baseUrl(); }

    private UiTestExtension.Invocation current() {
        var current = invocation;
        if (current == null || current.actions == null)
            throw new IllegalStateException("No active UI invocation; run BaseUiTest through JUnit Jupiter");
        return current;
    }
}
