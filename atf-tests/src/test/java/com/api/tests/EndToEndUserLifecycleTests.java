package com.api.tests;

import com.api.support.user.validation.UserValidation;

import com.support.contract.AtfContractSuiteRef;
import com.support.contract.AtfContractRef;
import com.api.BaseTestAPI;
import com.api.support.factory.UserFactory;
import com.api.support.model.UserRequest;
import com.api.support.model.UserResponse;
import com.api.support.steps.UsersSteps;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.failure.AtfExpectedFailure;
import com.support.contract.failure.AtfExpectedFailureContractRef;
import com.support.contract.ids.AtfContractSteps;
import com.reporting.listener.TestListener;
import com.reporting.StepLogger;
import io.restassured.response.Response;
import org.testng.annotations.Listeners;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.END_TO_END_USER_LIFECYCLE_TESTS_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.END_TO_END_USER_LIFECYCLE_TESTS_CLASS)
@Listeners(TestListener.class)
public class EndToEndUserLifecycleTests extends BaseTestAPI {
    private final UserValidation validation = new UserValidation();

    private UsersSteps users;
    private Integer createdUserId;

    @BeforeMethod
    public void setUp() {
        users = new UsersSteps();
        createdUserId = null;
    }

    @AfterMethod
    public void cleanUp() {
        if (createdUserId != null) {
            users.deleteUserSilently(createdUserId);
        }
    }

    @Test(description = "E2E: Create -> Get -> Update -> Delete -> Verify deletion with controlled negative assertion",
            groups = {"api", "api.users", "api.lifecycle", "api.expected-failure", "api.contract"})
    @AtfExpectedFailureContractRef(AtfContractNarrativeIds.ExpectedFailure.API_DELETED_RESOURCE_NOT_READABLE)
    @AtfContractRef(AtfContractNarrativeIds.Contract.END_TO_END_USER_LIFECYCLE_TESTS_USER_LIFECYCLE_E2E)
    public void user_lifecycle_e2e() {
        AtfContractSteps.ContractDetails contract = AtfContractSteps.contractDetailsFor(
                getClass(),
                "user_lifecycle_e2e"
        );
        AtfContractSteps.expected(contract);

        StepLogger.startStep("API lifecycle flow");
        StepLogger.logDetail("Create -> Get -> Patch -> Delete -> Verify deleted resource");
        StepLogger.logDetail("Layer path: BaseTestAPI -> UsersSteps -> ApiActions -> ResponseValidator");
        StepLogger.pass("API lifecycle path declared");

        UserResponse created = users.createValidUser();
        validation.positiveIdentity(created);
        createdUserId = created.id;

        Response getResp = users.getUser(createdUserId);
        validation.status(getResp, 200);

        UserRequest patch = UserFactory.fromResponse(created);
        patch.status = "inactive";

        Response patchResp = users.patchUser(createdUserId, patch);
        validation.status(patchResp, 200);

        Response delResp = users.deleteUser(createdUserId);
        validation.status(delResp, 204);
        createdUserId = null;

        Response getAfterDel = users.getUser(created.id);

        AssertionError expectedFailure = AtfExpectedFailure.expect(
                "Deleted resource must not validate as active/readable",
                AssertionError.class,
                () -> validation.status(getAfterDel, 200),
                "Unexpected HTTP status"
        );

        validation.status(getAfterDel, 404);

        AtfContractSteps.observed("created.user.id=" + created.id
                + " | patch.status=200"
                + " | delete.status=204"
                + " | deleted.read.status=404"
                + " | controlled.failure=" + expectedFailure.getMessage());
        AtfContractSteps.verdict(
                "Live API lifecycle and expected negative validator behavior are auditable in one green test.",
                contract.repairHint()
        );
    }

}
