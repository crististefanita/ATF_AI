package com.api.validation;

import com.api.validation.model.ApiErrorMessage;
import com.reporting.StepLogger;
import io.restassured.response.Response;
import org.testng.Assert;

final class ErrorPayloadAssertions {
    private ErrorPayloadAssertions() {
    }

    static void messageEquals(Response resp, String expectedMessage) {
        ResponseValidationStep.run("Validate: message=" + expectedMessage, () -> {
            ApiErrorMessage actual = ResponseJsonAssertions.errorMessage(resp);
            Assert.assertNotNull(actual, "Expected an error message object");
            StepLogger.logDetail("actual=" + actual.message);
            Assert.assertEquals(actual.message, expectedMessage, "Unexpected error message");
        });
    }

    static void errorFieldContains(Response resp, String fieldName, String expectedMessageFragment) {
        ResponseValidationStep.run("Validate: error " + fieldName + "~=" + expectedMessageFragment,
                () -> ResponseJsonAssertions.assertValidationErrorContains(resp, fieldName, expectedMessageFragment));
    }
}
