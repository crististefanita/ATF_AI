package com.api.validation.body;

import com.api.validation.ResponseValidationStep;
import com.reporting.StepLogger;
import io.restassured.response.Response;
import org.testng.Assert;

import java.util.List;

public final class JsonArrayAssertions {
    private JsonArrayAssertions() {
    }

    public static void arrayNotEmpty(Response resp) {
        ResponseValidationStep.run("Validate: array not empty", () -> {
            List<?> items = ResponseJsonAssertions.rootArray(resp);
            int size = items.size();
            StepLogger.logDetail("actual.size=" + size);
            Assert.assertFalse(items.isEmpty(), "Expected response array to be non-empty");
        });
    }

    public static void arraySizeAtMost(Response resp, int maxSize) {
        ResponseValidationStep.run("Validate: array size <= " + maxSize, () -> {
            List<?> items = ResponseJsonAssertions.rootArray(resp);
            int size = items.size();
            StepLogger.logDetail("actual.size=" + size);
            Assert.assertTrue(
                    size <= maxSize,
                    "Expected response array size to be <= " + maxSize + " but was " + size
            );
        });
    }

    public static void arraySizeEquals(Response resp, int expectedSize) {
        ResponseValidationStep.run("Validate: array size = " + expectedSize, () -> {
            List<?> items = ResponseJsonAssertions.rootArray(resp);
            int size = items.size();
            StepLogger.logDetail("actual.size=" + size);
            Assert.assertEquals(size, expectedSize, "Unexpected response array size");
        });
    }
}
