package com.api.validation.body;

import com.api.validation.ResponseValidationStep;
import com.api.validation.model.ApiErrorMessage;
import com.reporting.StepLogger;
import io.restassured.response.Response;
import org.testng.Assert;

public final class ErrorPayloadAssertions {
    private ErrorPayloadAssertions() {
    }

    public static void messageEquals(Response resp, String expectedMessage) {
        ResponseValidationStep.run("Validate: message=" + expectedMessage, () -> {
            ApiErrorMessage actual = ResponseJsonAssertions.errorMessage(resp);
            Assert.assertNotNull(actual, "Expected an error message object");
            StepLogger.logDetail("actual=" + actual.message);
            Assert.assertEquals(actual.message, expectedMessage, "Unexpected error message");
        });
    }

    public static void errorFieldContains(Response resp, String fieldName, String expectedMessageFragment) {
        ResponseValidationStep.run("Validate: error " + fieldName + "~=" + expectedMessageFragment,
                () -> ResponseJsonAssertions.assertValidationErrorContains(resp, fieldName, expectedMessageFragment));
    }
}
