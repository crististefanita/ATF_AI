package com.ui.contract;

import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.AtfContractRef;
import com.reporting.listener.TestListener;
import org.testng.annotations.Listeners;

import com.support.contract.ids.AtfRuntimeConfigSandbox;
import com.support.contract.wait.AtfTestWaiter;
import com.support.config.ConfigManager;
import com.reporting.StepLogger;
import com.support.config.UiRuntimeOptions;
import com.ui.contract.support.StubUiEngine;
import com.ui.contract.support.UiEngineThreadLocalTestSupport;
import com.ui.support.wait.WaitUtils;
import com.ui.wait.UiSleeper;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import org.testng.annotations.DataProvider;

import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.WAIT_UTILS_CONTRACT_TEST_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.WAIT_UTILS_CONTRACT_TEST_CLASS)
@Listeners(TestListener.class)
public class WaitUtilsContractTest {

    @DataProvider(name = "invalidConfiguredWaits")
    public Object[][] invalidConfiguredWaits() {
        return new Object[][]{{"-1"}, {"0"}, {"2147484"}, {"bad"}};
    }

    @Test(dataProvider = "invalidConfiguredWaits")
    public void configuredWaitsRejectInvalidBudgetsBeforeObservingTheCondition(String value) {
        AtomicInteger observations = new AtomicInteger();
        try (AtfRuntimeConfigSandbox ignored = AtfRuntimeConfigSandbox.open()
                .setConfigAndSystemProperty(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY, value)) {
            IllegalStateException failure = Assert.expectThrows(IllegalStateException.class, () ->
                    WaitUtils.waitForCondition("Controlled condition", () -> {
                        observations.incrementAndGet();
                        return true;
                    }, "Condition was not met"));
            Assert.assertTrue(failure.getMessage().contains(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY));
            Assert.assertEquals(observations.get(), 0, "Invalid configuration is rejected before the first observation");
        }
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        StepLogger.clear();
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null);
    }

    @Test
    public void wait_until_returns_first_matching_value_before_timeout() {
        assertPollingInputs();
        AtomicInteger attempts = new AtomicInteger();

        Integer value = WaitUtils.waitUntil(
                attempts::incrementAndGet,
                current -> current >= 3,
                Duration.ofSeconds(2),
                Duration.ofMillis(1)
        );

        Assert.assertEquals(value, Integer.valueOf(3));
        Assert.assertEquals(attempts.get(), 3);
    }

    @Test
    public void wait_until_returns_last_observed_value_when_timeout_expires() {
        AtomicInteger attempts = new AtomicInteger();

        Integer value = WaitUtils.waitUntil(
                attempts::incrementAndGet,
                current -> false,
                Duration.ofMillis(20),
                Duration.ofMillis(1)
        );

        Assert.assertTrue(attempts.get() >= 1, "Expected waitUntil to evaluate the supplier at least once");
        Assert.assertEquals(value, Integer.valueOf(attempts.get()));
        assertRequestedPausesRespectBudget();
    }

    private static void assertPollingInputs() {
        AtomicInteger observations = new AtomicInteger();
        for (Duration interval : List.of(Duration.ZERO, Duration.ofMillis(-1))) {
            IllegalArgumentException failure = Assert.expectThrows(IllegalArgumentException.class, () ->
                    WaitUtils.waitUntil(observations::incrementAndGet, value -> true, Duration.ofSeconds(1), interval));
            Assert.assertTrue(failure.getMessage().contains("pollInterval"));
        }
        IllegalArgumentException failure = Assert.expectThrows(IllegalArgumentException.class, () ->
                WaitUtils.waitUntil(observations::incrementAndGet, value -> true, Duration.ofMillis(-1), Duration.ofMillis(1)));
        Assert.assertTrue(failure.getMessage().contains("timeout"));
        Assert.assertEquals(observations.get(), 0, "Invalid explicit budgets must fail before observation");
    }

    private static void assertRequestedPausesRespectBudget() {
        // Inspect requested pauses instead of using host scheduling latency as the oracle.
        try (MockedStatic<UiSleeper> sleeper = Mockito.mockStatic(UiSleeper.class)) {
            List<Duration> pauses = new ArrayList<>();
            sleeper.when(() -> UiSleeper.pause(Mockito.any(Duration.class))).thenAnswer(call -> {
                pauses.add(call.getArgument(0));
                return true;
            });
            AtomicInteger observations = new AtomicInteger();
            Integer last = WaitUtils.waitUntil(observations::incrementAndGet, value -> false, Duration.ZERO, Duration.ofHours(1));
            Assert.assertEquals(last, Integer.valueOf(1));
            Assert.assertEquals(observations.get(), 1, "A zero budget permits one observation");
            Assert.assertTrue(pauses.isEmpty(), "An exhausted budget must not request a pause");

            observations.set(0);
            Duration budget = Duration.ofMinutes(10);
            Integer found = WaitUtils.waitUntil(observations::incrementAndGet, value -> value == 2, budget, Duration.ofHours(1));
            Assert.assertEquals(found, Integer.valueOf(2));
            Assert.assertEquals(pauses.size(), 1);
            Assert.assertTrue(pauses.get(0).compareTo(Duration.ZERO) > 0);
            Assert.assertTrue(pauses.get(0).compareTo(budget) <= 0, "The requested pause cannot exceed the remaining budget");
        }
    }

    @Test
    public void wait_for_input_value_retries_until_predicate_matches() {
        SequencedValueUiEngine engine = new SequencedValueUiEngine("", "ready@example.com");
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);

        // Exercise the second observation without using scheduler latency as the success oracle.
        WaitUtils.waitForInputValue(
                "#email",
                "email field",
                value -> value.contains("@"),
                Duration.ofSeconds(5)
        );

        Assert.assertEquals(engine.getValueCalls, 2);
    }

    @Test
    public void wait_for_condition_returns_when_boolean_supplier_eventually_matches() {
        AtomicInteger attempts = new AtomicInteger();

        WaitUtils.waitForCondition(
                "counter reaches two",
                () -> attempts.incrementAndGet() >= 2,
                "Expected counter to reach two"
        );

        Assert.assertEquals(attempts.get(), 2);
    }

    @Test
    public void wait_for_condition_throws_assertion_error_with_custom_message_when_condition_never_matches() {
        AssertionError error = Assert.expectThrows(
                AssertionError.class,
                () -> WaitUtils.waitForCondition(
                        "condition never matches",
                        () -> false,
                        "Expected condition to match",
                        Duration.ofSeconds(1)
                )
        );

        Assert.assertEquals(error.getMessage(), "Expected condition to match");
    }

    @Test
    public void wait_helpers_read_current_runtime_timeout_from_config() {
        TimeoutRecordingUiEngine engine = new TimeoutRecordingUiEngine();
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);

        try (AtfRuntimeConfigSandbox ignored = AtfRuntimeConfigSandbox.open()
                .clearSystemProperty(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY)
                .setConfig(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY, "1")) {

            WaitUtils.waitForVisible("#ready");
            Assert.assertEquals(engine.lastVisibleTimeoutSeconds, 1);

            ConfigManager.set(UiRuntimeOptions.UI_WAIT_TIMEOUT_SECONDS_KEY, "2");
            WaitUtils.waitForUrlContains("/dashboard");
            Assert.assertEquals(engine.lastUrlTimeoutSeconds, 2);
        }
    }

    @Test
    public void pause_preserves_interrupted_status() {
        try {
            Thread.currentThread().interrupt();
            WaitUtils.pause(Duration.ofMillis(1));
            Assert.assertTrue(Thread.currentThread().isInterrupted(),
                    "UI wait pause must preserve interrupted status through the shared sleeper policy.");
        } finally {
            Thread.interrupted();
        }
    }

    @Test(timeOut = 5_000)
    public void contract_support_pause_restores_interrupt_and_exposes_its_cause() {
        boolean initiallyInterrupted = Thread.interrupted();
        try {
            Thread.currentThread().interrupt();
            IllegalStateException failure = Assert.expectThrows(IllegalStateException.class,
                    () -> AtfTestWaiter.pause(Duration.ofMillis(1)));
            Assert.assertTrue(failure.getCause() instanceof InterruptedException,
                    "Contract wait cancellation must retain the actual interruption cause.");
            Assert.assertTrue(Thread.currentThread().isInterrupted(),
                    "Contract support pause must restore the caller's interrupt flag before propagating.");
        } finally {
            Thread.interrupted();
            if (initiallyInterrupted) Thread.currentThread().interrupt();
        }
    }

    @Test(timeOut = 5_000)
    public void contract_support_polling_aborts_after_its_first_attempt_when_interrupted() {
        boolean initiallyInterrupted = Thread.interrupted();
        AtomicInteger attempts = new AtomicInteger();
        try {
            Thread.currentThread().interrupt();
            IllegalStateException failure = Assert.expectThrows(IllegalStateException.class,
                    () -> AtfTestWaiter.awaitTrue(Duration.ofSeconds(30), () -> {
                        attempts.incrementAndGet();
                        return false;
                    }));
            Assert.assertEquals(attempts.get(), 1, "Interrupted polling must not silently keep evaluating the condition.");
            Assert.assertTrue(failure.getCause() instanceof InterruptedException);
            Assert.assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
            if (initiallyInterrupted) Thread.currentThread().interrupt();
        }
    }

    @Test
    public void wait_for_input_value_throws_assertion_error_when_predicate_never_matches() {
        SequencedValueUiEngine engine = new SequencedValueUiEngine("", "");
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);

        AssertionError error = Assert.expectThrows(
                AssertionError.class,
                () -> WaitUtils.waitForInputValue(
                        "#email",
                        "email field",
                        value -> value.contains("@"),
                        Duration.ofMillis(10)
                )
        );

        Assert.assertTrue(
                error.getMessage().contains("Timed out waiting for input value: email field"),
                "Expected failure message to mention the timed out field"
        );
        Assert.assertTrue(engine.getValueCalls >= 1, "Expected at least one value read before timing out");
    }

    private static final class SequencedValueUiEngine extends StubUiEngine {
        private final Deque<String> values = new ArrayDeque<>();
        private String lastValue = "";
        private int getValueCalls;

        private SequencedValueUiEngine(String... values) {
            for (String value : values) {
                this.values.addLast(value);
                this.lastValue = value;
            }
        }

        @Override
        public String getValue(String cssSelector) {
            getValueCalls++;
            if (values.size() > 1) {
                lastValue = values.removeFirst();
                return lastValue;
            }
            if (!values.isEmpty()) {
                lastValue = values.peekFirst();
            }
            return lastValue;
        }

    }

    private static final class TimeoutRecordingUiEngine extends StubUiEngine {
        private int lastVisibleTimeoutSeconds;
        private int lastUrlTimeoutSeconds;

        @Override
        public void waitForVisible(String cssSelector, int seconds) {
            lastVisibleTimeoutSeconds = seconds;
        }

        @Override
        public void waitForUrlContains(String fragment, int seconds) {
            lastUrlTimeoutSeconds = seconds;
        }
    }
}
