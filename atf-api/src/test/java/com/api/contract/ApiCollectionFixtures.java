package com.api.contract;

import com.api.validation.ApiContractValidator;
import com.api.validation.ResponseValidator;
import com.reporting.ReportLogger;
import com.reporting.StepLogger;
import io.restassured.builder.ResponseBuilder;
import io.restassured.response.Response;
import org.mockito.ArgumentCaptor;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

/** Local response inputs and independent reporting observations; never sends a request. */
final class ApiCollectionFixtures {
    private static final String RECHECK = "Repair hint: inspect the public API validator and its nested reporting boundary. "
            + "See atf-api/README.md#collection-validation and rerun the owning contract in the API module.";
    static final String SCHEMA = "schemas/collection-contract.json";
    static final String ONE = "[{\"id\":7,\"status\":\"active\"}]";
    static final String TWO = "[{\"id\":7,\"status\":\"active\"},{\"id\":8,\"status\":\"active\"}]";
    static final String THREE = "[{\"id\":7,\"status\":\"active\"},{\"id\":8,\"status\":\"active\"},{\"id\":9,\"status\":\"active\"}]";
    private ReportLogger report;

    ApiCollectionFixtures() {
        reset();
    }

    void reset() {
        StepLogger.clear();
        report = mock(ReportLogger.class);
        StepLogger.setDelegate(report);
    }

    static Response response(String body) {
        return response(body, "application/json", "1", "2");
    }

    static Response response(String body, String contentType, String page, String limit) {
        ResponseBuilder builder = new ResponseBuilder().setStatusCode(200).setBody(body);
        if (contentType != null) {
            builder.setContentType(contentType);
        }
        if (page != null) {
            builder.setHeader("X-Pagination-Page", page);
        }
        if (limit != null) {
            builder.setHeader("X-Pagination-Limit", limit);
        }
        return builder.build();
    }

    void passes(CollectionPath path) {
        StepLogger.withConsoleMuted(() -> path.validate(response(TWO), SCHEMA));
        ArgumentCaptor<String> steps = ArgumentCaptor.forClass(String.class);
        verify(report, times(path.steps().size())).startStep(steps.capture());
        Assert.assertEquals(steps.getAllValues(), path.steps(), "The public contract must expose its actual validation order.");
        verify(report, times(path.steps().size())).pass(anyString());
        passed();
    }

    void passed() {
        Assert.assertFalse(StepLogger.testHasFailed(), "Matching evidence must not inherit a previous negative verdict.");
        verify(report, never()).fail(anyString(), anyString());
        closed();
    }

    <T extends Throwable> T rejects(Class<T> type, String fragment, String stage, int layers, Runnable validation) {
        T failure = Assert.expectThrows(RECHECK, type, () -> StepLogger.withConsoleMuted(validation));
        Assert.assertTrue(failure.getMessage().contains(fragment), "Unexpected rejection: " + failure);
        Assert.assertTrue(StepLogger.testHasFailed(), "A rejected observation must reach reporting. " + RECHECK);
        ArgumentCaptor<String> messages = ArgumentCaptor.forClass(String.class);
        ArgumentCaptor<String> traces = ArgumentCaptor.forClass(String.class);
        verify(report, times(layers)).fail(messages.capture(), traces.capture());
        for (String message : messages.getAllValues()) {
            Assert.assertEquals(message, failure.getMessage(), "Parent contracts must retain the original diagnostic.");
        }
        for (String trace : traces.getAllValues()) {
            Assert.assertTrue(trace.contains(failure.getClass().getSimpleName()), "The report must retain the original failure type.");
        }
        ArgumentCaptor<String> steps = ArgumentCaptor.forClass(String.class);
        verify(report, org.mockito.Mockito.atLeastOnce()).startStep(steps.capture());
        List<String> actual = steps.getAllValues();
        Assert.assertEquals(actual.get(actual.size() - 1), stage, "Reject at the intended validation boundary.");
        closed();
        return failure;
    }

    void repair(CollectionPath path) {
        reset();
        passes(path);
    }

    private static void closed() {
        IllegalStateException failure = Assert.expectThrows(IllegalStateException.class,
                () -> StepLogger.logDetail("outside completed validation"));
        Assert.assertEquals(failure.getMessage(), "No active step.", "Every nested validation step must close.");
    }

    enum SizeCheck {
        EXACT {
            @Override
            void validate(Response response, int bound) {
                ResponseValidator.arraySizeEquals(response, bound);
            }
        },
        MAXIMUM {
            @Override
            void validate(Response response, int bound) {
                ResponseValidator.arraySizeAtMost(response, bound);
            }
        };

        abstract void validate(Response response, int bound);

        String step(int bound) {
            return this == EXACT ? "Validate: array size = " + bound : "Validate: array size <= " + bound;
        }
    }

    enum CollectionCheck {
        NONEMPTY {
            @Override
            void validate(Response response) {
                ResponseValidator.arrayNotEmpty(response);
            }
        },
        EXACT_ZERO {
            @Override
            void validate(Response response) {
                ResponseValidator.arraySizeEquals(response, 0);
            }
        },
        MAXIMUM_ZERO {
            @Override
            void validate(Response response) {
                ResponseValidator.arraySizeAtMost(response, 0);
            }
        };

        abstract void validate(Response response);

        String step() {
            if (this == NONEMPTY) {
                return "Validate: array not empty";
            }
            return this == EXACT_ZERO ? "Validate: array size = 0" : "Validate: array size <= 0";
        }
    }

    enum CollectionPath {
        DIRECT, PAGINATED, FILTERED, COMBINED;

        void validate(Response response, String schema) {
            switch (this) {
                case DIRECT:
                    ResponseValidator.arrayNotEmpty(response);
                    break;
                case PAGINATED:
                    ApiContractValidator.paginatedJsonCollection(response, 1, 2, schema);
                    break;
                case FILTERED:
                    ApiContractValidator.filteredJsonCollection(response, 2, schema, Map.of("status", "active"));
                    break;
                case COMBINED:
                    ApiContractValidator.paginatedFilteredJsonCollection(response, 1, 2, schema, Map.of("status", "active"));
                    break;
                default:
                    throw new IllegalStateException("Unsupported collection path: " + this);
            }
        }

        int failureLayers() {
            if (this == DIRECT) {
                return 1;
            }
            return this == COMBINED ? 3 : 2;
        }

        List<String> steps() {
            if (this == DIRECT) {
                return List.of("Validate: array not empty");
            }
            if (this == FILTERED) {
                return List.of("Contract: FILTER_VALIDATION", "Validate: content-type~=application/json",
                        "Validate: array not empty", "Validate: array size <= 2", "Validate: every status=active", "Validate JSON schema");
            }
            List<String> paginated = List.of("Contract: PAGINATION_VALIDATION", "Validate: content-type~=application/json",
                    "Validate: header X-Pagination-Page=1", "Validate: header X-Pagination-Limit=2", "Validate: array not empty",
                    "Validate: array size <= 2", "Validate JSON schema");
            if (this == PAGINATED) {
                return paginated;
            }
            List<String> combined = new ArrayList<>();
            combined.add("Contract: PAGINATION_FILTER_VALIDATION");
            combined.addAll(paginated);
            combined.add("Validate: every status=active");
            return combined;
        }
    }
}
