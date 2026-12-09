package com.api.validation;

import com.reporting.StepLogger;

public final class ResponseValidationStep {
    private ResponseValidationStep() {
    }

    public static void run(String stepName, Runnable assertion) {
        StepLogger.startStep(stepName);
        try {
            assertion.run();
            StepLogger.pass("Validated");
        } catch (RuntimeException | AssertionError e) {
            StepLogger.fail(e.getMessage(), e);
            throw e;
        }
    }
}
