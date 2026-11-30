package com.api.support.user.validation;

import com.api.support.model.UserResponse;
import io.restassured.response.Response;
import org.testng.Assert;
import com.reporting.StepLogger;
import java.util.concurrent.atomic.AtomicReference;

/** Local counterexample oracles for the product validation layer; never sends an HTTP request. */
public final class UserValidationContract {
    public void identityBoundaries(UserValidation validation, UserResponse assigned, UserResponse absent, UserResponse zero) {
        validation.assignedIdentity(assigned);
        validation.positiveIdentity(assigned);
        validation.assignedIdentity(zero);
        rejection(() -> validation.assignedIdentity(absent));
        rejection(() -> validation.positiveIdentity(zero));
    }
    public void statusBoundaries(UserValidation validation, Response response) {
        validation.status(response, 200);
        AssertionError failure = rejection(() -> validation.status(response, 204));
        Assert.assertTrue(failure.getMessage().contains("Unexpected HTTP status"));
    }
    public void bodyBoundaries(UserValidation validation, Response response) {
        validation.bodyContains(response, "email");
        rejection(() -> validation.bodyContains(response, "unrelated-marker"));
    }
    public void schemaBoundaries(UserValidation validation, Response valid, Response invalid) {
        validation.createdUserSchema(valid);
        rejection(() -> validation.createdUserSchema(invalid));
    }
    private static AssertionError rejection(Runnable action) {
        AtomicReference<AssertionError> observed = new AtomicReference<>();
        StepLogger.withExpectedFailureLogging(() -> observed.set(Assert.expectThrows(AssertionError.class, action::run)));
        return observed.get();
    }
}
