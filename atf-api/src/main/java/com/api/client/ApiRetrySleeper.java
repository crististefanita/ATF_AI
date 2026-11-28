package com.api.client;

import com.api.utils.ApiSleeper;

public final class ApiRetrySleeper {
    public void sleep(ApiRetryDecision decision) {
        ApiSleeper.sleep(decision.delay(), "Interrupted while waiting for API rate limit reset");
    }
}
