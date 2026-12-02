package com.api.contract;

import com.api.contract.ApiCollectionFixtures.CollectionCheck;
import com.api.contract.ApiCollectionFixtures.CollectionPath;
import com.api.contract.ApiCollectionFixtures.SizeCheck;
import com.api.validation.ApiContractValidator;
import com.api.validation.ResponseValidator;
import com.reporting.StepLogger;
import io.restassured.path.json.exception.JsonPathException;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.api.contract.ApiCollectionFixtures.ONE;
import static com.api.contract.ApiCollectionFixtures.SCHEMA;
import static com.api.contract.ApiCollectionFixtures.THREE;
import static com.api.contract.ApiCollectionFixtures.TWO;
import static com.api.contract.ApiCollectionFixtures.response;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Public validation contracts on in-memory REST Assured responses, with no server or request execution. */
public class ApiCollectionValidationContractTest {
    private ApiCollectionFixtures observation;

    @BeforeMethod
    public void isolateReporting() {
        observation = new ApiCollectionFixtures();
    }

    @AfterMethod(alwaysRun = true)
    public void releaseReporting() {
        StepLogger.clear();
    }

    @Test(dataProvider = "realCollections")
    public void sizeChecksAcceptRealCollections(String body, int size) {
        StepLogger.withConsoleMuted(() -> ResponseValidator.arraySizeEquals(response(body), size));
        StepLogger.withConsoleMuted(() -> ResponseValidator.arraySizeAtMost(response(body), size));
        observation.passed();
    }

    @Test(dataProvider = "wrongBounds")
    public void sizeChecksRejectWrongBounds(SizeCheck check, String body, int bound, int actualSize, String fragment) {
        observation.rejects(AssertionError.class, fragment, check.step(bound), 1,
                () -> check.validate(response(body), bound));
        observation.reset();
        StepLogger.withConsoleMuted(() -> check.validate(response(body), actualSize));
        observation.passed();
    }

    @Test(dataProvider = "nonArrays")
    public void shapeChecksRejectNonArrays(CollectionCheck check, String body) {
        observation.rejects(AssertionError.class, "Expected response body to be a JSON array", check.step(), 1,
                () -> check.validate(response(body)));
        observation.reset();
        StepLogger.withConsoleMuted(() -> check.validate(response(check == CollectionCheck.NONEMPTY ? ONE : "[]")));
        observation.passed();
    }

    @Test
    public void presenceRejectsAnEmptyArray() {
        observation.rejects(AssertionError.class, "Expected response array to be non-empty", "Validate: array not empty", 1,
                () -> ResponseValidator.arrayNotEmpty(response("[]")));
        observation.repair(CollectionPath.DIRECT);
    }

    @Test(dataProvider = "matchingFields")
    public void fieldChecksAcceptEachMatchingValue(String body, Object expected) {
        StepLogger.withConsoleMuted(() -> ResponseValidator.everyFieldEquals(response(body), "status", expected));
        observation.passed();
    }

    @Test(dataProvider = "wrongFields")
    public void fieldChecksRejectMissingEmptyAndDifferentValues(String body, String fragment) {
        observation.rejects(AssertionError.class, fragment, "Validate: every status=active", 1,
                () -> ResponseValidator.everyFieldEquals(response(body), "status", "active"));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ResponseValidator.everyFieldEquals(response(TWO), "status", "active"));
        observation.passed();
    }

    @Test(dataProvider = "collectionPaths")
    public void matchingContractsPublishTheirActualValidationOrder(CollectionPath path) {
        observation.passes(path);
    }

    @Test(dataProvider = "wrongEvidence")
    public void contractsRejectTheIntendedEvidenceBoundary(CollectionPath path, String body, String contentType,
                                                           String page, String limit, String fragment, String stage, int layers) {
        observation.rejects(AssertionError.class, fragment, stage, layers,
                () -> path.validate(response(body, contentType, page, limit), SCHEMA));
        observation.repair(path);
    }

    @Test(dataProvider = "schemaPaths")
    public void nullContentTypeStopsBeforeReadingTheBody(CollectionPath path) {
        Response missing = mock(Response.class);
        observation.rejects(AssertionError.class, "Expected content type to contain: application/json",
                "Validate: content-type~=application/json", path.failureLayers(), () -> path.validate(missing, SCHEMA));
        verify(missing, never()).jsonPath();
        verify(missing, never()).then();
        observation.repair(path);
    }

    @Test
    public void filterRejectsASecondConditionThatDoesNotMatch() {
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("status", "active");
        filters.put("id", 7);
        observation.rejects(AssertionError.class, "found 8", "Validate: every id=7", 2,
                () -> ApiContractValidator.filteredJsonCollection(response(TWO), 2, SCHEMA, filters));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ApiContractValidator.filteredJsonCollection(response(ONE), 2, SCHEMA, filters));
        observation.passed();
    }

    @Test
    public void schemaDistinguishesAnAbsentFieldFromAnExplicitNull() {
        String schema = "schemas/nullable-status-contract.json";
        Map<String, Object> filters = Collections.singletonMap("status", null);
        observation.rejects(AssertionError.class, "status", "Validate JSON schema", 2,
                () -> ApiContractValidator.filteredJsonCollection(response("[{\"id\":7}]"), 2, schema, filters));
        observation.reset();
        StepLogger.withConsoleMuted(() -> ApiContractValidator.filteredJsonCollection(
                response("[{\"id\":7,\"status\":null}]"), 2, schema, filters));
        observation.passed();
    }

    @Test(dataProvider = "malformedBodies")
    public void malformedJsonRetainsItsParserCauseAndClosesSteps(CollectionPath path, String body) {
        JsonPathException failure = observation.rejects(JsonPathException.class, "Failed to parse", "Validate: array not empty",
                path.failureLayers(), () -> path.validate(response(body), SCHEMA));
        Assert.assertNotNull(failure.getCause(), "The real JSON parser must retain its underlying failure.");
        observation.repair(path);
    }

    @Test(dataProvider = "collectionPaths")
    public void parserFailureIdentitySurvivesNestedReporting(CollectionPath path) {
        IllegalArgumentException cause = new IllegalArgumentException("original parser cause");
        IllegalStateException original = new IllegalStateException("JSON reader unavailable", cause);
        Response broken = brokenReader(original);
        IllegalStateException observed = observation.rejects(IllegalStateException.class, original.getMessage(),
                "Validate: array not empty", path.failureLayers(), () -> path.validate(broken, SCHEMA));
        Assert.assertSame(observed, original);
        Assert.assertSame(observed.getCause(), cause);
        Assert.assertEquals(observed.getSuppressed().length, 0);
        observation.repair(path);
    }

    @Test(dataProvider = "schemaPaths")
    public void missingSchemaRejectsWithoutLeakingNestedSteps(CollectionPath path) {
        observation.rejects(IllegalArgumentException.class, "Schema", "Validate JSON schema", path.failureLayers(),
                () -> path.validate(response(TWO), "schemas/absent-collection-contract.json"));
        observation.repair(path);
    }

    @Test(dataProvider = "schemaPaths")
    public void schemaFailureIdentitySurvivesNestedReporting(CollectionPath path) {
        IllegalArgumentException cause = new IllegalArgumentException("original schema cause");
        IllegalStateException original = new IllegalStateException("Schema evaluation unavailable", cause);
        Response broken = spy(response(TWO));
        doThrow(original).when(broken).then();
        IllegalStateException observed = observation.rejects(IllegalStateException.class, original.getMessage(),
                "Validate JSON schema", path.failureLayers(), () -> path.validate(broken, SCHEMA));
        Assert.assertSame(observed, original);
        Assert.assertSame(observed.getCause(), cause);
        Assert.assertEquals(observed.getSuppressed().length, 0);
        observation.repair(path);
    }

    @DataProvider
    public Object[][] realCollections() {
        return new Object[][]{{"[]", 0}, {ONE, 1}, {TWO, 2}};
    }

    @DataProvider
    public Object[][] wrongBounds() {
        return new Object[][]{
                {SizeCheck.EXACT, ONE, 0, 1, "Unexpected response array size"},
                {SizeCheck.EXACT, ONE, 2, 1, "Unexpected response array size"},
                {SizeCheck.EXACT, "[]", -1, 0, "Unexpected response array size"},
                {SizeCheck.MAXIMUM, ONE, 0, 1, "Expected response array size to be <= 0 but was 1"},
                {SizeCheck.MAXIMUM, TWO, 1, 2, "Expected response array size to be <= 1 but was 2"},
                {SizeCheck.MAXIMUM, "[]", -1, 0, "Expected response array size to be <= -1 but was 0"}
        };
    }

    @DataProvider
    public Object[][] nonArrays() {
        List<Object[]> rows = new ArrayList<>();
        for (CollectionCheck check : CollectionCheck.values()) {
            for (String body : List.of("null", "{}", "7", "\"value\"", "true")) {
                rows.add(new Object[]{check, body});
            }
        }
        return rows.toArray(new Object[0][]);
    }

    @DataProvider
    public Object[][] matchingFields() {
        return new Object[][]{{TWO, "active"}, {"[{\"status\":null}]", null}};
    }

    @DataProvider
    public Object[][] wrongFields() {
        return new Object[][]{
                {"[]", "Expected at least one value for path: status"},
                {"{}", "Expected values for path: status"},
                {"[{\"status\":\"active\"},{\"status\":\"inactive\"}]", "found inactive"},
                {"[{\"status\":\"active\"},{\"id\":8}]", "found null"}
        };
    }

    @DataProvider
    public Object[][] collectionPaths() {
        return new Object[][]{{CollectionPath.DIRECT}, {CollectionPath.PAGINATED}, {CollectionPath.FILTERED}, {CollectionPath.COMBINED}};
    }

    @DataProvider
    public Object[][] schemaPaths() {
        return new Object[][]{{CollectionPath.PAGINATED}, {CollectionPath.FILTERED}, {CollectionPath.COMBINED}};
    }

    @DataProvider
    public Object[][] malformedBodies() {
        List<Object[]> rows = new ArrayList<>();
        for (CollectionPath path : CollectionPath.values()) {
            for (String body : List.of("[broken", "")) {
                rows.add(new Object[]{path, body});
            }
        }
        return rows.toArray(new Object[0][]);
    }

    @DataProvider
    public Object[][] wrongEvidence() {
        return new Object[][]{
                {CollectionPath.PAGINATED, "[broken", null, "1", "2", "Expected content type", "Validate: content-type~=application/json", 2},
                {CollectionPath.PAGINATED, "[broken", "application/json", null, "2", "Unexpected header value for: X-Pagination-Page", "Validate: header X-Pagination-Page=1", 2},
                {CollectionPath.COMBINED, "[broken", "application/json", "1", null, "Unexpected header value for: X-Pagination-Limit", "Validate: header X-Pagination-Limit=2", 3},
                {CollectionPath.PAGINATED, ONE, "text/plain", "1", "2", "Expected content type", "Validate: content-type~=application/json", 2},
                {CollectionPath.PAGINATED, ONE, "application/json", "9", "2", "Unexpected header value for: X-Pagination-Page", "Validate: header X-Pagination-Page=1", 2},
                {CollectionPath.PAGINATED, ONE, "application/json", "1", "7", "Unexpected header value for: X-Pagination-Limit", "Validate: header X-Pagination-Limit=2", 2},
                {CollectionPath.PAGINATED, "[]", "application/json", "1", "2", "Expected response array to be non-empty", "Validate: array not empty", 2},
                {CollectionPath.PAGINATED, THREE, "application/json", "1", "2", "but was 3", "Validate: array size <= 2", 2},
                {CollectionPath.PAGINATED, "[{\"id\":7}]", "application/json", "1", "2", "status", "Validate JSON schema", 2},
                {CollectionPath.PAGINATED, "[{\"id\":\"wrong\",\"status\":\"active\"}]", "application/json", "1", "2", "integer", "Validate JSON schema", 2},
                {CollectionPath.FILTERED, "[{\"id\":7,\"status\":\"inactive\"}]", "application/json", "1", "2", "found inactive", "Validate: every status=active", 2},
                {CollectionPath.FILTERED, "[{\"id\":7}]", "application/json", "1", "2", "found null", "Validate: every status=active", 2},
                {CollectionPath.COMBINED, "[{\"id\":7,\"status\":\"inactive\"}]", "application/json", "1", "2", "found inactive", "Validate: every status=active", 2},
                {CollectionPath.FILTERED, "[]", "application/json", "1", "2", "Expected response array to be non-empty", "Validate: array not empty", 2}
        };
    }

    private static Response brokenReader(RuntimeException failure) {
        Response response = mock(Response.class);
        when(response.getContentType()).thenReturn("application/json");
        when(response.getHeader("X-Pagination-Page")).thenReturn("1");
        when(response.getHeader("X-Pagination-Limit")).thenReturn("2");
        when(response.jsonPath()).thenThrow(failure);
        return response;
    }
}
