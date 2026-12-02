package com.ui.tests.component;

import com.ui.contract.support.StubUiEngine;
import com.ui.contract.support.UiEngineThreadLocalTestSupport;
import com.reporting.StepLogger;
import com.ui.support.pages.RegisterPage;
import com.ui.support.service.RegistrationService;
import com.ui.support.model.CustomerData;
import com.ui.support.model.RegistrationData;
import com.ui.support.validation.contract.RegistrationSubmissionValidation;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;

public class RegistrationSubmissionContractTest {
    private final RegistrationSubmissionValidation verify = new RegistrationSubmissionValidation();
    @AfterMethod(alwaysRun = true)
    public void restoreEngine() {
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null);
        StepLogger.clear();
    }

    @Test
    public void positiveUserSubmissionDoesNotHideFirstFormErrorWithAnotherIdentity() {
        assertOneSubmission(false);
        assertDobFailureStopsSubmission(false);
    }

    @Test
    public void positiveCustomerSubmissionDoesNotHideFirstFormErrorWithAnotherIdentity() {
        assertOneSubmission(true);
        assertDobFailureStopsSubmission(true);
    }

    private void assertOneSubmission(boolean customer) {
        RejectedRegistrationEngine engine = new RejectedRegistrationEngine();
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);
        RegistrationService service = new RegistrationService();
        String email;
        String password;
        if (customer) {
            CustomerData data = service.registerValidCustomer();
            email = data.getEmail();
            password = data.getPassword();
        } else {
            RegistrationData data = service.registerValidUser();
            email = data.email();
            password = data.password();
            RegistrationData changed = data.withEmail("changed@example.com").withPostal("20002");
            verify.copiedIdentity(data, changed, email, password);
        }
        verify.oneSubmission(engine.submissions, engine.sessionClears, engine.getText(RegisterPage.ANY_ERROR), email, password, engine.values);
    }

    private void assertDobFailureStopsSubmission(boolean customer) {
        RuntimeException original = new IllegalStateException("Required date-of-birth field is unavailable");
        RejectedRegistrationEngine engine = new RejectedRegistrationEngine(original);
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);
        RegistrationService service = new RegistrationService();
        verify.requiredFieldFailure(() -> {
            if (customer) service.registerValidCustomer();
            else service.registerValidUser();
        }, original, engine.values, () -> engine.submissions);
    }

    private static final class RejectedRegistrationEngine extends StubUiEngine {
        private final RuntimeException dobFailure;
        private int submissions;
        private int sessionClears;
        private final java.util.Map<String, String> values = new java.util.HashMap<>();
        private RejectedRegistrationEngine() { this(null); }
        private RejectedRegistrationEngine(RuntimeException dobFailure) { this.dobFailure = dobFailure; }
        @Override public void type(String selector, String value) {
            if (RegisterPage.DOB.equals(selector) && dobFailure != null) throw dobFailure;
            values.put(selector, value);
        }
        @Override public void select(String selector, String value) { values.put(selector, value); }
        @Override public String getValue(String selector) { return values.getOrDefault(selector, ""); }
        @Override public void click(String selector) {
            if (RegisterPage.REGISTER_BUTTON.equals(selector)) submissions++;
        }
        @Override public void clearSession() { sessionClears++; }
        @Override public String getCurrentUrl() { return "/auth/register"; }
        @Override public String getText(String selector) { return "Registration rejected"; }
    }
}
