package com.ui.support.validation.contract;

/** Read-only observations used by registration contract oracles; contains no browser SDK. */
public interface RegistrationObservation {
    int getTextCallCount(String locator);
    int getVisibleCallCount(String locator);
}
