package com.reporting.adapters.extent.spark.style;

import com.reporting.adapters.extent.spark.sections.theme.content.ExtentSparkContentBadgeCss;
import com.reporting.adapters.extent.spark.sections.theme.content.ExtentSparkContentSurfaceCss;
import com.reporting.adapters.extent.spark.sections.theme.content.ExtentSparkContentTextCss;

final class ExtentSparkContentTypographyCss {

    private ExtentSparkContentTypographyCss() {
    }

    static String css() {
        return ExtentSparkContentSurfaceCss.css()
                + ExtentSparkContentTextCss.css()
                + ExtentSparkContentBadgeCss.css();
    }
}
