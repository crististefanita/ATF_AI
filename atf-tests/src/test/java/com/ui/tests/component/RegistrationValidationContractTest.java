package com.ui.tests.component;

import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.AtfContractRef;
import com.reporting.listener.TestListener;
import com.reporting.StepLogger;
import com.ui.contract.support.StubUiEngine;
import com.ui.contract.support.UiEngineThreadLocalTestSupport;
import com.ui.support.pages.LoginPage;
import com.ui.support.pages.RegisterPage;
import com.ui.support.validation.RegistrationValidation;
import com.ui.support.validation.contract.ValidationAudit;
import com.ui.support.validation.contract.RegistrationObservation;
import com.ui.support.validation.contract.RegistrationContractValidation;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.time.Duration;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.REGISTRATION_VALIDATION_CONTRACT_TEST_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.REGISTRATION_VALIDATION_CONTRACT_TEST_CLASS)
@Listeners(TestListener.class)
public class RegistrationValidationContractTest {
    private final RegistrationValidation validation = new RegistrationValidation();
    private final RegistrationContractValidation verify = new RegistrationContractValidation();
    private ValidationAudit audit;

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        try {
            if (audit != null) audit.close();
        } finally {
            UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null);
        }
    }

    @Test
    public void redirected_to_login_contract_waits_for_url_and_login_button() {
        SequencedTextUiEngine engine = bind(new SequencedTextUiEngine().withCurrentUrl("https://practicesoftwaretesting.com/auth/login"));
        audit.verify(() -> {
            validation.assertRedirectedToLogin();
            verify.loginSurface(audit, engine);
        });
    }

    @Test
    public void any_error_validation_retries_until_error_text_is_present() {
        SequencedTextUiEngine engine = bind(new SequencedTextUiEngine().withTextSequence(RegisterPage.ANY_ERROR, "", "", "Email already exists"));
        audit.verify(() -> {
            validation.assertAnyErrorVisibleOrPresent();
            verify.genericError(audit, engine);
        });
    }

    @Test
    public void password_error_validation_waits_for_expected_message_fragment() {
        SequencedTextUiEngine engine = bind(new SequencedTextUiEngine().withTextSequence(RegisterPage.PASSWORD_ERROR, "", "Password must be longer than 6 characters"));
        audit.verify(() -> {
            validation.assertPasswordErrorContains("longer than 6");
            verify.passwordMessage(audit, engine);
        });
    }

    @Test
    public void phone_error_validation_surfaces_clear_assertion_when_expected_text_never_appears() {
        SequencedTextUiEngine engine = bind(new SequencedTextUiEngine().withTextSequence(RegisterPage.PHONE_ERROR, "", ""));
        audit.verify(() -> {
            AssertionError failure = verify.rejection(() -> validation.assertPhoneErrorContains("Phone number is invalid", Duration.ofSeconds(1)));
            verify.phoneTimeout(audit, engine, failure);
        });
    }

    @Test
    public void registration_form_url_validation_distinguishes_register_from_login() {
        SequencedTextUiEngine engine = bind(new SequencedTextUiEngine());
        audit.verify(() -> {
            validation.assertStillOnRegister();
            verify.registerPage(audit);
        });
        engine.withCurrentUrl("https://practicesoftwaretesting.com/auth/login");
        audit = ValidationAudit.record();
        audit.verify(() -> verify.leftRegisterPage(audit, verify.rejection(validation::assertStillOnRegister)));
    }

    @Test
    public void registration_error_surface_has_a_failed_validation_and_no_success_verdict() {
        bind(new SequencedTextUiEngine().withTextSequence(RegisterPage.ANY_ERROR, "Email already exists"));
        audit.verify(() -> verify.registerErrorSurface(audit, verify.rejection(validation::assertRedirectedToLogin)));
    }

    @Test
    public void unrelated_nonempty_error_cannot_be_reported_as_duplicate_email_acceptance() {
        bind(new SequencedTextUiEngine().withTextSequence(RegisterPage.ANY_ERROR, "Password is invalid"));
        audit.verify(() -> verify.unrelatedEmailError(audit, verify.rejection(validation::assertDuplicateEmailRejected)));
    }

    @Test
    public void validation_preserves_the_original_engine_assertion_and_records_no_false_pass() {
        AssertionError original = new AssertionError("Independent engine observation failed");
        bind(new SequencedTextUiEngine().withTextFailure(original));
        audit.verify(() -> {
            AssertionError observed = verify.rejection(() -> validation.assertPhoneErrorContains("digits", Duration.ofMillis(1)));
            verify.originalFailure(audit, observed, original);
        });
        verify.immutableAudit(audit);
    }

    private SequencedTextUiEngine bind(SequencedTextUiEngine engine) {
        audit = ValidationAudit.record();
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);
        return engine;
    }

    private static final class SequencedTextUiEngine extends StubUiEngine implements RegistrationObservation {
        private final Map<String, Deque<String>> textSequences = new HashMap<>();
        private final Map<String, Integer> textCallCounts = new HashMap<>();
        private final Map<String, Integer> visibleCallCounts = new HashMap<>();
        private String currentUrl = "https://practicesoftwaretesting.com/auth/register";
        private String waitedUrlFragment;
        private int waitedUrlSeconds;
        private String waitedVisibleSelector;
        private int waitedVisibleSeconds;
        private AssertionError textFailure;

        private SequencedTextUiEngine withTextFailure(AssertionError failure) {
            textFailure = failure;
            return this;
        }

        private SequencedTextUiEngine withCurrentUrl(String currentUrl) {
            this.currentUrl = currentUrl;
            return this;
        }

        private SequencedTextUiEngine withTextSequence(String locator, String... values) {
            Deque<String> sequence = new ArrayDeque<>();
            for (String value : values) {
                sequence.addLast(value);
            }
            textSequences.put(locator, sequence);
            return this;
        }

        public int getTextCallCount(String locator) {
            return textCallCounts.getOrDefault(locator, 0);
        }

        public int getVisibleCallCount(String locator) {
            return visibleCallCounts.getOrDefault(locator, 0);
        }

        @Override
        public String getText(String cssSelector) {
            if (textFailure != null) throw textFailure;
            textCallCounts.merge(cssSelector, 1, Integer::sum);
            Deque<String> sequence = textSequences.get(cssSelector);
            if (sequence == null || sequence.isEmpty()) {
                return "";
            }
            if (sequence.size() > 1) {
                return sequence.removeFirst();
            }
            return sequence.peekFirst();
        }

        @Override
        public boolean isVisible(String cssSelector) {
            visibleCallCounts.merge(cssSelector, 1, Integer::sum);
            if (LoginPage.LOGIN_BUTTON.equals(cssSelector)) {
                return currentUrl.contains("/auth/login");
            }
            if (RegisterPage.FIRST_NAME.equals(cssSelector)) {
                return currentUrl.contains("/auth/register");
            }
            return true;
        }

        @Override
        public void waitForVisible(String cssSelector, int seconds) {
            waitedVisibleSelector = cssSelector;
            waitedVisibleSeconds = seconds;
        }

        @Override
        public void waitForUrlContains(String fragment, int seconds) {
            waitedUrlFragment = fragment;
            waitedUrlSeconds = seconds;
        }

        @Override
        public String getCurrentUrl() {
            return currentUrl;
        }

    }
}
