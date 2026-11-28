package atf.j8.ui;

import atf.j8.core.Engine;
import atf.j8.core.RunConfiguration;

public interface UiEngineProvider {
    Engine engine();
    UiEngine open(RunConfiguration configuration);
}
