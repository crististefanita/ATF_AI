package com.ui.engine.playwright;

import com.support.config.UiEngineType;
import com.ui.engine.UIEngine;
import com.ui.engine.UiEngineCreationRequest;
import com.ui.engine.UiEngineProvider;

public final class PlaywrightProvider implements UiEngineProvider {
    @Override
    public UiEngineType type() { return UiEngineType.PLAYWRIGHT; }

    @Override
    public UIEngine create(UiEngineCreationRequest request) {
        return new PlaywrightEngine(request.windowConfiguration(), request.runtimeOptions());
    }
}