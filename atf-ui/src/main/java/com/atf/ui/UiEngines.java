package com.atf.ui;

import com.atf.core.Engine;
import com.atf.core.RunConfiguration;
import java.util.Collection;
import java.util.EnumMap;
import java.util.ServiceLoader;

public final class UiEngines {
    private UiEngines() { }

    public static UiEngine open(RunConfiguration configuration) {
        var providers = ServiceLoader.load(UiEngineProvider.class).stream().map(ServiceLoader.Provider::get).toList();
        return select(configuration.engine(), providers).open(configuration);
    }

    public static UiEngineProvider select(Engine desired, Collection<UiEngineProvider> providers) {
        var byEngine = new EnumMap<Engine, UiEngineProvider>(Engine.class);
        for (var provider : providers) if (byEngine.putIfAbsent(provider.engine(), provider) != null)
            throw new IllegalStateException("Duplicate UI provider: " + provider.engine().id() + "; keep one adapter per engine");
        var selected = byEngine.get(desired);
        if (selected == null) throw new IllegalStateException("Missing UI adapter for " + desired.id() + "; available: " + byEngine.keySet());
        return selected;
    }
}
