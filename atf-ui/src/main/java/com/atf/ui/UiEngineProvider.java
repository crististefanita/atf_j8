package com.atf.ui;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;

public interface UiEngineProvider {
    Engine engine();

    UiEngine open(RunConfiguration configuration);
}
