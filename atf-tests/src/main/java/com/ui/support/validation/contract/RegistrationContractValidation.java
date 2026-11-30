package com.ui.support.validation.contract;

import com.reporting.StepLogger;
import com.ui.support.pages.LoginPage;
import com.ui.support.pages.RegisterPage;
import org.testng.Assert;

/** Independent oracles for registration observations and their recorded evidence. */
public final class RegistrationContractValidation {
    public void immutableAudit(ValidationAudit audit) {
        Assert.expectThrows(UnsupportedOperationException.class, () -> audit.events().add("changed"));
        Assert.expectThrows(UnsupportedOperationException.class, () -> audit.details().add("changed"));
        Assert.expectThrows(UnsupportedOperationException.class, () -> audit.failures().add("changed"));
        Assert.assertFalse(StepLogger.testHasFailed(), "A validated rejection must not leak failure state");
        audit.close();
    }
    public AssertionError rejection(Runnable action) { return Assert.expectThrows(AssertionError.class, action::run); }
    public void loginSurface(ValidationAudit audit, RegistrationObservation engine) {
        Assert.assertTrue(engine.getVisibleCallCount(LoginPage.LOGIN_BUTTON) >= 1, "Expected validation to inspect the login surface");
        Assert.assertTrue(engine.getVisibleCallCount(RegisterPage.FIRST_NAME) >= 1, "Expected validation to distinguish login from register surface");
        assertPassedAudit(audit, "registration redirects to login", "login-surface", "login-surface");
        Assert.assertTrue(audit.details().contains("currentUrl=https://practicesoftwaretesting.com/auth/login"));
    }

    public void genericError(ValidationAudit audit, RegistrationObservation engine) {
        Assert.assertTrue(engine.getTextCallCount(RegisterPage.ANY_ERROR) >= 3, "Expected validation to poll for the generic registration error");
        assertPassedAudit(audit, "registration error is present", "non-empty registration error", "Email already exists");
        Assert.assertTrue(audit.details().contains("locator=" + RegisterPage.ANY_ERROR));
    }

    public void passwordMessage(ValidationAudit audit, RegistrationObservation engine) {
        Assert.assertTrue(engine.getTextCallCount(RegisterPage.PASSWORD_ERROR) >= 2, "Expected validation to retry until the password message contained the expected fragment");
        assertPassedAudit(audit, "Password validation message", "longer than 6", "Password must be longer than 6 characters");
    }

    public void phoneTimeout(ValidationAudit audit, RegistrationObservation engine, AssertionError error) {
        Assert.assertTrue(error.getMessage().contains("Phone validation message"), "Expected failure message to identify the phone validation contract");
        Assert.assertTrue(engine.getTextCallCount(RegisterPage.PHONE_ERROR) < 10, "Expected negative validation contract to use a short timeout, not the global UI wait");
        assertFailedAudit(audit, "Phone validation message");
        Assert.assertTrue(audit.details().contains("expected=Phone number is invalid"));
        Assert.assertTrue(audit.details().contains("actual="), "A timeout must retain the last empty observation.");
        Assert.assertTrue(audit.failures().get(0).contains(error.getMessage()), "Failure evidence must retain the original assertion.");
    }

    public void registerPage(ValidationAudit audit) {
        assertPassedAudit(audit, "registration form remains open", "URL contains /auth/register", "https://practicesoftwaretesting.com/auth/register");
    }

    public void leftRegisterPage(ValidationAudit audit, AssertionError error) {
        Assert.assertTrue(error.getMessage().contains("Expected to remain on /auth/register"));
        assertFailedAudit(audit, "registration form remains open");
        Assert.assertTrue(audit.details().contains("actual=https://practicesoftwaretesting.com/auth/login"));
    }

    public void registerErrorSurface(ValidationAudit audit, AssertionError error) {
        Assert.assertTrue(error.getMessage().contains("register error surface"));
        assertFailedAudit(audit, "registration redirects to login");
        Assert.assertTrue(audit.details().contains("expected=login-surface"));
        Assert.assertTrue(audit.details().contains("actual=register-error"));
        Assert.assertTrue(audit.details().contains("registrationError=Email already exists"));
    }

    public void unrelatedEmailError(ValidationAudit audit, AssertionError error) {
        Assert.assertTrue(error.getMessage().contains("duplicate email rejection"));
        assertFailedAudit(audit, "duplicate email is rejected");
        Assert.assertTrue(audit.events().contains("pass:Validated registration error is present"), "A successful precondition must remain distinct from the failed business oracle.");
        Assert.assertTrue(audit.details().contains("actual=Password is invalid"));
    }

    public void originalFailure(ValidationAudit audit, AssertionError error, AssertionError original) {
        Assert.assertSame(error, original, "Audit decoration must not replace the failing observation.");
        assertFailedAudit(audit, "Phone validation message");
        Assert.assertTrue(audit.details().contains("actual=<not observed>"));
        Assert.assertTrue(audit.failures().get(0).contains(original.getMessage()));
    }

    private static void assertPassedAudit(ValidationAudit audit, String description, String expected, String actual) {
        Assert.assertTrue(audit.events().contains("step:Validate " + description));
        Assert.assertTrue(audit.details().contains("expected=" + expected));
        Assert.assertTrue(audit.details().contains("actual=" + actual));
        Assert.assertEquals(audit.events().stream().filter(event -> event.equals("pass:Validated " + description)).count(), 1L);
        Assert.assertTrue(audit.failures().isEmpty());
        Assert.assertFalse(StepLogger.testHasFailed());
        Assert.expectThrows(IllegalStateException.class, () -> StepLogger.logDetail("outside completed validation"));
    }

    private static void assertFailedAudit(ValidationAudit audit, String description) {
        Assert.assertTrue(audit.events().contains("step:Validate " + description));
        Assert.assertTrue(audit.events().contains("fail:Validation failed for " + description));
        Assert.assertFalse(audit.events().contains("pass:Validated " + description));
        Assert.assertTrue(StepLogger.testHasFailed());
        Assert.expectThrows(IllegalStateException.class, () -> StepLogger.logDetail("outside failed validation"));
    }

}
