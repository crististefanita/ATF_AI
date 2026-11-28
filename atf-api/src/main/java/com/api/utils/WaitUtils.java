package com.api.utils;

import com.support.config.ConfigManager;

import java.time.Duration;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * API module has no UI waits; provided to keep a consistent contract with cross-cutting requirements.
 */
public final class WaitUtils {

    private static final String API_WAIT_TIMEOUT_SECONDS_KEY = "api.wait.timeout.seconds";
    private static final String LEGACY_WAIT_TIMEOUT_SECONDS_KEY = "explicit.wait.seconds";

    private WaitUtils() {
    }

    private static int getExplicitWait() {
        String key = ConfigManager.get(API_WAIT_TIMEOUT_SECONDS_KEY, null) == null
                ? LEGACY_WAIT_TIMEOUT_SECONDS_KEY : API_WAIT_TIMEOUT_SECONDS_KEY;
        String value = ConfigManager.get(
                API_WAIT_TIMEOUT_SECONDS_KEY,
                ConfigManager.get(LEGACY_WAIT_TIMEOUT_SECONDS_KEY, "10")
        );
        try {
            int seconds = Integer.parseInt(value);
            if (seconds <= 0) throw new NumberFormatException("Expected a positive timeout");
            return seconds;
        } catch (Exception e) {
            throw new IllegalStateException(
                    "Invalid positive integer config key: " + key + "=" + value, e
            );
        }
    }

    public static <T> T waitUntil(Supplier<T> supplier,
                                  java.util.function.Predicate<T> condition,
                                  Duration pollInterval) {

        Objects.requireNonNull(supplier, "supplier");
        Objects.requireNonNull(condition, "condition");
        Objects.requireNonNull(pollInterval, "pollInterval");
        if (pollInterval.isNegative() || pollInterval.isZero()) {
            throw new IllegalArgumentException("pollInterval must be positive: " + pollInterval);
        }
        long budget = Duration.ofSeconds(getExplicitWait()).toNanos();
        long started = System.nanoTime();
        while (true) {
            T value = supplier.get();
            if (condition.test(value)) {
                return value;
            }
            long remaining = budget - (System.nanoTime() - started);
            if (remaining <= 0) return value;
            Duration available = Duration.ofNanos(remaining);
            sleep(pollInterval.compareTo(available) > 0 ? available : pollInterval);
        }
    }

    private static void sleep(Duration d) {
        ApiSleeper.sleep(d, "Interrupted while waiting for API condition");
    }
}
