package com.api.tests.component;

import com.api.support.model.UserResponse;
import com.api.support.user.validation.UserValidation;
import com.api.support.user.validation.UserValidationContract;
import com.reporting.StepLogger;
import com.api.utils.JsonUtils;
import java.util.List;
import java.util.Map;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

/** Exercises existing acceptance conditions on in-memory responses, without API or browser execution. */
public class UserValidationContractTest {
    private final UserValidation validation = new UserValidation();
    private final UserValidationContract verify = new UserValidationContract();

    @AfterMethod(alwaysRun = true)
    public void releaseExpectedFailures() { StepLogger.clear(); }

    @Test
    public void assignedAndPositiveIdentitiesKeepTheirDifferentBoundaries() {
        verify.identityBoundaries(validation, userWithId(7), userWithId(null), userWithId(0), userWithId(-7));
    }

    @Test
    public void statusValidationRejectsTheWrongExpectedStatus() {
        verify.statusBoundaries(validation, response(200, "{}"));
    }

    @Test
    public void bodyValidationRejectsUnrelatedEvidence() {
        verify.bodyBoundaries(validation, response(422, JsonUtils.toJson(List.of(Map.of("field", "email")))));
    }

    @Test
    public void schemaValidationRejectsAnIncompleteUser() {
        Response valid = response(201, JsonUtils.toJson(Map.of("id", 7, "name", "Test User", "email", "test@example.com", "gender", "male", "status", "active")));
        verify.schemaBoundaries(validation, valid, response(201, JsonUtils.toJson(Map.of("id", 7))));
    }

    private static UserResponse userWithId(Integer id) {
        UserResponse user = new UserResponse();
        user.id = id;
        return user;
    }

    private static Response response(int status, String body) {
        return new ResponseBuilder().setStatusCode(status).setContentType("application/json").setBody(body).build();
    }
}
