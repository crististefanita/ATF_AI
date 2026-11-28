package com.support.contract;

import com.support.contract.yaml.model.AtfCoreYamlContractAnnotationSpec;
import com.support.contract.yaml.AtfCoreYamlContractCatalog;

public enum AtfContractProfile {
    CORE_CONTRACT,
    API_BASE_CONTRACT,
    LIVE_API_SMOKE_CONTRACT,
    REPORTING_CONTRACT,
    EXTENT_CONTRACT,
    UI_SUPPORT_CONTRACT,
    UI_PRODUCT_SMOKE_CONTRACT;

    public String recommendedEngine() {
        return spec().recommendedEngine();
    }

    public boolean isPureFramework() {
        return spec().pureFramework();
    }

    public boolean isLiveBoundary() {
        return spec().liveBoundary();
    }

    public boolean isExtentRecommended() {
        return "extent".equals(recommendedEngine());
    }

    private AtfCoreYamlContractAnnotationSpec spec() {
        return AtfCoreYamlContractCatalog.contractAnnotationProfile(name());
    }
}
