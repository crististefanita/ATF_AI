package com.ui.support.actions;

import com.ui.runtime.DriverManager;
import com.ui.support.wait.WaitUtils;

final class UiActionWait {
    private UiActionWait() {
    }

    static void visibleIfEngineRequires(String cssSelector) {
        if (!DriverManager.getEngine().supportsAutoWait()) {
            WaitUtils.waitForVisible(cssSelector);
        }
    }
}
