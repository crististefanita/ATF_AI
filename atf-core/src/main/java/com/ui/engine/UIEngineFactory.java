package com.ui.engine;

import com.support.config.UiRuntimeOptions;
import com.ui.engine.window.UIWindowConfiguration;
import com.ui.engine.window.UIWindowSizeResolver;

public final class UIEngineFactory {
    private static final UiEngineRegistry REGISTRY = UiEngineRegistry.defaults();

    private UIEngineFactory() {
    }

    /**
     * Supported ui.engine values: selenium, playwright, default.
     * The legacy default alias is resolved by UiEngineType; framework.properties currently selects playwright explicitly.
     */
    public static UIEngine create() {
        UiRuntimeOptions runtimeOptions = UiRuntimeOptions.load();
        UIWindowConfiguration windowConfiguration = UIWindowSizeResolver.resolve();
        return REGISTRY.create(
                runtimeOptions.engineType(),
                new UiEngineCreationRequest(windowConfiguration, runtimeOptions)
        );
    }

}
