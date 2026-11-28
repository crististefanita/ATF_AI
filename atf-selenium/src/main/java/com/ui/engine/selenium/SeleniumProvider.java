package com.ui.engine.selenium;

import com.support.config.UiEngineType;
import com.ui.engine.UIEngine;
import com.ui.engine.UiEngineCreationRequest;
import com.ui.engine.UiEngineProvider;

public final class SeleniumProvider implements UiEngineProvider {
    @Override
    public UiEngineType type() { return UiEngineType.SELENIUM; }

    @Override
    public UIEngine create(UiEngineCreationRequest request) {
        return new SeleniumEngine(request.windowConfiguration(), request.runtimeOptions());
    }
}