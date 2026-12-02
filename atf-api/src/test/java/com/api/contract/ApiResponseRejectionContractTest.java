package com.api.contract;

import com.api.validation.ApiContractValidator;
import com.reporting.StepLogger;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ApiResponseRejectionContractTest {
    private static final int VALIDATION_STATUS = 422;
    private static final String EXPECTED_MESSAGE = "Validation failed";
    private static final String MESSAGE = "{\"message\":\"Validation failed\"}";
    private static final String MESSAGE_SCHEMA = "schemas/error-message-contract.json";
    private static final String FIELD = "email";
    private static final String FRAGMENT = "required";
    private static final String ERROR = "[{\"field\":\"email\",\"message\":\"An address is required\"}]";
    private static final String ERRORS_SCHEMA = "schemas/validation-errors-contract.json";
    private static final Map<String, String> EXPECTED_ERRORS = Map.of(FIELD, FRAGMENT);
    private static final Map<String, String> RATE_LIMIT = Map.of(
            "x-ratelimit-limit", "60", "x-ratelimit-remaining", "0", "x-ratelimit-reset", "15"
    );

    private ApiCollectionFixtures observation;

    @BeforeMethod
    public void isolateReporting() {
        observation = new ApiCollectionFixtures();
    }

    @AfterMethod(alwaysRun = true)
    public void releaseReporting() {
        StepLogger.clear();
    }

    @Test(dataProvider = "messageRejections")
    public void messageContractsRejectUnexpectedStatusOrPayload(int status, String body, String fragment, String step) {
        observation.rejects(AssertionError.class, fragment, step, 2,
                () -> ApiContractValidator.jsonMessageContract(json(status, body), VALIDATION_STATUS, EXPECTED_MESSAGE, MESSAGE_SCHEMA));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ApiContractValidator.jsonMessageContract(
                json(VALIDATION_STATUS, MESSAGE), VALIDATION_STATUS, EXPECTED_MESSAGE, MESSAGE_SCHEMA));
        observation.passed();
    }

    @DataProvider
    public Object[][] messageRejections() {
        String messageStep = "Validate: message=" + EXPECTED_MESSAGE;
        return new Object[][]{
                {400, MESSAGE, "Unexpected HTTP status", "Validate: status=422"},
                {VALIDATION_STATUS, "{\"message\":\"Different\"}", "Unexpected error message", messageStep},
                {VALIDATION_STATUS, "{}", "Unexpected error message", messageStep},
                {VALIDATION_STATUS, "null", "Expected an error message object", messageStep}
        };
    }

    @Test(dataProvider = "validationErrorRejections")
    public void validationErrorContractsRejectMissingStructureOrEvidence(String body, String fragment) {
        observation.rejects(AssertionError.class, fragment, "Validate: error email~=required", 2,
                () -> ApiContractValidator.jsonValidationErrorContract(json(VALIDATION_STATUS, body), VALIDATION_STATUS, ERRORS_SCHEMA, EXPECTED_ERRORS));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ApiContractValidator.jsonValidationErrorContract(
                json(VALIDATION_STATUS, ERROR), VALIDATION_STATUS, ERRORS_SCHEMA, EXPECTED_ERRORS));
        observation.passed();
    }

    @DataProvider
    public Object[][] validationErrorRejections() {
        String noMatch = "Expected validation error for field email containing message fragment: required";
        return new Object[][]{
                {"null", "Expected validation errors array"},
                {"[]", "Expected at least one validation error"},
                {"[null]", "Expected a validation error object"},
                {"[{\"field\":\"name\",\"message\":\"A name is required\"}]", noMatch},
                {"[{\"field\":\"email\",\"message\":null}]", noMatch},
                {"[{\"field\":\"email\",\"message\":\"Invalid syntax\"}]", noMatch}
        };
    }

    @Test(dataProvider = "missingRateLimitValues")
    public void rateLimitContractsRejectAbsentOrBlankHeaders(String header, String value, String fragment) {
        observation.rejects(AssertionError.class, fragment + header, "Validate: header present=" + header, 2,
                () -> ApiContractValidator.rateLimitHeadersPresent(rateLimitResponse(header, value)));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ApiContractValidator.rateLimitHeadersPresent(rateLimitResponse(header, RATE_LIMIT.get(header))));
        observation.passed();
    }

    @DataProvider
    public Object[][] missingRateLimitValues() {
        List<Object[]> rows = new ArrayList<>();
        for (String header : List.of("x-ratelimit-limit", "x-ratelimit-remaining", "x-ratelimit-reset")) {
            rows.add(new Object[]{header, null, "Expected header to be present: "});
            rows.add(new Object[]{header, " ", "Expected header to be non-blank: "});
        }
        return rows.toArray(new Object[0][]);
    }

    private static Response json(int status, String body) {
        return new ResponseBuilder().setStatusCode(status).setContentType("application/json").setBody(body).build();
    }

    private static Response rateLimitResponse(String header, String value) {
        ResponseBuilder builder = new ResponseBuilder().setStatusCode(429);
        RATE_LIMIT.forEach((key, expected) -> {
            String actual = key.equals(header) ? value : expected;
            if (actual != null) {
                builder.setHeader(key, actual);
            }
        });
        return builder.build();
    }
}
