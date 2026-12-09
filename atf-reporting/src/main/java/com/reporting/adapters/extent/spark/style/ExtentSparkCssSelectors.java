package com.reporting.adapters.extent.spark.style;

import com.reporting.adapters.extent.tokens.ExtentDomIds;

public final class ExtentSparkCssSelectors {
    private static final String CLASS_PREFIX = ".";
    private static final String SELECTOR_SEPARATOR = ",";

    private ExtentSparkCssSelectors() {
    }

    public static String dashboard(String suffix) {
        return CLASS_PREFIX + ExtentDomIds.DASHBOARD_VIEW + suffix;
    }

    public static String category(String suffix) {
        return CLASS_PREFIX + ExtentDomIds.CATEGORY_VIEW + suffix;
    }

    public static String dashboardAndCategory(String suffix) {
        return dashboard(suffix) + SELECTOR_SEPARATOR + category(suffix);
    }
}
