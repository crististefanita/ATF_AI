package com.ui.engine.selenium.element.actions;

import com.ui.wait.UiSleeper;

public final class SeleniumRetryPause {
    private final long millis;

    public SeleniumRetryPause(long millis) {
        this.millis = millis;
    }

    public void sleepBriefly() {
        UiSleeper.pauseMillis(millis);
    }
}
