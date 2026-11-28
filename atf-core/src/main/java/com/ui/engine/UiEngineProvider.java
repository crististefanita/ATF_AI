package com.ui.engine;

import com.support.config.UiEngineType;

public interface UiEngineProvider {
    UiEngineType type();

    UIEngine create(UiEngineCreationRequest request);
}
