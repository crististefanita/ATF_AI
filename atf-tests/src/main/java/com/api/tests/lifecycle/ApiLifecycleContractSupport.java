package com.api.tests.lifecycle;

import com.api.BaseTestAPI;
import com.api.support.user.validation.UserValidation;
import com.support.contract.ids.AtfContractSteps;
import io.restassured.response.Response;

abstract class ApiLifecycleContractSupport extends BaseTestAPI {
    protected final UserValidation validation = new UserValidation();

    protected final void observedLifecycle(String hookPath, Integer userId, Response... responses) {
        StringBuilder details = new StringBuilder("hook.path=").append(hookPath)
                .append(" | user.id=").append(userId);
        for (int i = 0; i < responses.length; i++) {
            Response response = responses[i];
            if (response != null) {
                details.append(" | response.").append(i + 1).append(".status=")
                        .append(response.getStatusCode());
            }
        }
        AtfContractSteps.observed(details.toString());
    }
}
