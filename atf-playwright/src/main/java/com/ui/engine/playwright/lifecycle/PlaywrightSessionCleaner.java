package com.ui.engine.playwright.lifecycle;

import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.PlaywrightException;

public final class PlaywrightSessionCleaner {
    private static final String CLEAR_SESSION_SCRIPT = "() => { localStorage.clear(); sessionStorage.clear(); }";

    private final BrowserContext context;
    private final Page page;

    public PlaywrightSessionCleaner(BrowserContext context, Page page) {
        this.context = context;
        this.page = page;
    }

    public void clearSession() {
        context.clearCookies();
        try {
            page.evaluate(CLEAR_SESSION_SCRIPT);
        } catch (PlaywrightException ignored) {
        }
    }
}
