package com.api.tests;

import com.api.support.user.validation.UserValidation;

import com.api.BaseTestAPI;
import com.api.support.model.UserResponse;
import com.api.support.steps.UsersSteps;
import io.restassured.response.Response;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class PositiveUserTests extends BaseTestAPI {
    private final UserValidation validation = new UserValidation();
    private UsersSteps users;

    @BeforeMethod(alwaysRun = true)
    public void setUp() {
        users = new UsersSteps();
    }

    @Test(description = "Create a user and validate response schema",
            groups = {"api", "api.users", "api.flow"})
    public void create_user_success() {
        Response resp = users.createValidUserResponse();
        validation.createdUserSchema(resp);

        UserResponse created = resp.as(UserResponse.class);
        validation.assignedIdentity(created);
    }

    @Test(description = "Create user, wait until available, then delete",
            groups = {"api", "api.users", "api.flow"})
    public void create_wait_and_delete_user() {
        UserResponse created = users.createValidUser();
        validation.assignedIdentity(created);

        Response getResp = users.waitUntilAvailable(created.id);
        validation.status(getResp, 200);

        Response deleteResp = users.deleteUser(created.id);
        validation.status(deleteResp, 204);
    }
}
