package com.api.support.user.validation;

import com.api.support.model.UserResponse;
import com.api.validation.ResponseValidator;
import com.api.validation.SchemaValidator;
import io.restassured.response.Response;
import org.testng.Assert;

/** Product acceptance entry points. Services own requests; reporting can decorate these validations. */
public final class UserValidation {
    public void assignedIdentity(UserResponse created) {
        Assert.assertNotNull(created, "Created user response must be present");
        Assert.assertNotNull(created.id, "Created user id must be assigned");
    }

    public void positiveIdentity(UserResponse created) {
        assignedIdentity(created);
        Assert.assertTrue(created.id > 0, "Created user id must be positive; observed=" + created.id);
    }

    public void status(Response response, int expected) {
        ResponseValidator.statusIs(response, expected);
    }

    public void bodyContains(Response response, String expected) {
        ResponseValidator.bodyContains(response, expected);
    }

    public void createdUserSchema(Response response) {
        SchemaValidator.validate(response, "tests/schemas/user.json");
    }
}
