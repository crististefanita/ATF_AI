package com.ui.support.wait;

import com.support.config.UiRuntimeOptions;
import com.reporting.StepLogger;
import com.ui.runtime.DriverManager;
import com.ui.wait.UiSleeper;

import java.time.Duration;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class WaitUtils {

    private static final Duration DEFAULT_POLL_INTERVAL = Duration.ofMillis(250);

    private WaitUtils() {
    }

    private static int explicitWaitSeconds() {
        return UiRuntimeOptions.readWaitTimeoutSeconds();
    }

    public static void waitForVisible(String cssSelector) {
        logDetailIfPossible("Wait for visible: " + cssSelector);
        DriverManager.getEngine().waitForVisible(cssSelector, explicitWaitSeconds());
    }

    public static void waitForUrlContains(String fragment) {
        logDetailIfPossible("Wait for URL contains: " + fragment);
        DriverManager.getEngine().waitForUrlContains(fragment, explicitWaitSeconds());
    }

    public static void waitForCondition(String description,
                                        BooleanSupplier condition,
                                        String failureMessage) {
        waitForCondition(
                description,
                condition,
                failureMessage,
                defaultTimeout()
        );
    }

    public static void waitForCondition(String description,
                                        BooleanSupplier condition,
                                        String failureMessage,
                                        Duration timeout) {
        logDetailIfPossible("Wait for condition: " + description);

        Boolean matched = waitUntil(
                condition::getAsBoolean,
                Boolean.TRUE::equals,
                timeout,
                DEFAULT_POLL_INTERVAL
        );

        if (!Boolean.TRUE.equals(matched)) {
            throw new AssertionError(failureMessage);
        }
    }

    public static void waitForInputValue(String cssSelector,
                                         String description,
                                         Predicate<String> condition) {
        waitForInputValue(cssSelector, description, condition, defaultTimeout());
    }

    public static void waitForInputValue(String cssSelector,
                                         String description,
                                         Predicate<String> condition,
                                         Duration timeout) {
        logDetailIfPossible("Wait for input value: " + description);

        String value = waitUntil(
                () -> DriverManager.getEngine().getValue(cssSelector),
                current -> current != null && condition.test(current),
                timeout,
                DEFAULT_POLL_INTERVAL
        );

        if (value == null || !condition.test(value)) {
            throw new AssertionError("Timed out waiting for input value: "
                    + description + "; last observed value: " + value);
        }
    }

    public static <T> T waitUntil(Supplier<T> supplier,
                                  Predicate<T> condition,
                                  Duration pollInterval) {
        return waitUntil(supplier, condition, defaultTimeout(), pollInterval);
    }

    public static <T> T waitUntil(Supplier<T> supplier,
                                  Predicate<T> condition,
                                  Duration timeout,
                                  Duration pollInterval) {
        Objects.requireNonNull(supplier, "supplier");
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(timeout, "timeout");
        Objects.requireNonNull(pollInterval, "pollInterval");
        if (timeout.isNegative()) {
            throw new IllegalArgumentException("timeout must not be negative: " + timeout);
        }
        if (pollInterval.isNegative() || pollInterval.isZero()) {
            throw new IllegalArgumentException("pollInterval must be positive: " + pollInterval);
        }
        long budget = timeout.toNanos();
        long started = System.nanoTime();
        while (true) {
            T value = supplier.get();
            if (condition.test(value)) {
                return value;
            }
            long remaining = budget - (System.nanoTime() - started);
            if (remaining <= 0) {
                return value;
            }
            Duration available = Duration.ofNanos(remaining);
            sleep(pollInterval.compareTo(available) > 0 ? available : pollInterval);
        }
    }

    public static void pause(Duration duration) {
        sleep(duration);
    }

    private static void logDetailIfPossible(String detail) {
        try {
            StepLogger.logDetail(detail);
        } catch (IllegalStateException ignored) {
        }
    }

    private static Duration defaultTimeout() {
        return Duration.ofSeconds(explicitWaitSeconds());
    }

    private static void sleep(Duration d) {
        UiSleeper.pause(d);
    }
}
