package com.api.validation.body;

import com.api.validation.ResponseValidationStep;
import io.restassured.response.Response;
import org.testng.Assert;

public final class BodyAssertions {
    private BodyAssertions() {
    }

    public static void bodyContains(Response resp, String expectedText) {
        ResponseValidationStep.run("Validate: body~=" + expectedText, () ->
                Assert.assertTrue(
                        resp.getBody().asString().contains(expectedText),
                        "Expected response body to contain: " + expectedText
                )
        );
    }
}
