package com.api.client;

import com.support.config.ConfigManager;

import java.time.Duration;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.Accessors;

import static com.support.config.ConfigManager.require;

@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
@Accessors(fluent = true)
public final class ApiRuntimeOptions {
    private static final int DEFAULT_MAX_RATE_LIMIT_RETRIES = 2;
    private static final long DEFAULT_RATE_LIMIT_DELAY_SECONDS = 5L;
    private static final long DEFAULT_MAX_RATE_LIMIT_DELAY_SECONDS = 65L;

    private final int maxRateLimitRetries;
    private final Duration defaultRateLimitDelay;
    private final Duration maxRateLimitDelay;
    private final boolean consoleDetailsEnabled;

    public static ApiRuntimeOptions load() {
        return new ApiRuntimeOptions(
                configuredInt(ApiConfigKeys.MAX_RATE_LIMIT_RETRIES, DEFAULT_MAX_RATE_LIMIT_RETRIES),
                configuredDuration(
                        ApiConfigKeys.DEFAULT_RATE_LIMIT_DELAY_SECONDS,
                        DEFAULT_RATE_LIMIT_DELAY_SECONDS
                ),
                configuredDuration(
                        ApiConfigKeys.MAX_RATE_LIMIT_DELAY_SECONDS,
                        DEFAULT_MAX_RATE_LIMIT_DELAY_SECONDS
                ),
                configuredBoolean(ApiConfigKeys.CONSOLE_DETAILS_ENABLED)
        );
    }

    public static ApiRuntimeOptions of(
            int maxRateLimitRetries,
            Duration defaultRateLimitDelay,
            Duration maxRateLimitDelay,
            boolean consoleDetailsEnabled
    ) {
        if (maxRateLimitRetries < 0) {
            throw new IllegalArgumentException("maxRateLimitRetries must be >= 0: " + maxRateLimitRetries);
        }
        validateDuration("defaultRateLimitDelay", defaultRateLimitDelay);
        validateDuration("maxRateLimitDelay", maxRateLimitDelay);
        return new ApiRuntimeOptions(
                maxRateLimitRetries,
                defaultRateLimitDelay,
                maxRateLimitDelay,
                consoleDetailsEnabled
        );
    }

    private static void validateDuration(String name, Duration value) {
        if (value == null || value.isNegative()) {
            throw new IllegalArgumentException(name + " must be non-null and nonnegative: " + value);
        }
    }

    private static boolean configuredBoolean(String key) {
        String value = require(key);
        if ("true".equalsIgnoreCase(value)) return true;
        if ("false".equalsIgnoreCase(value)) return false;
        throw new IllegalStateException("Invalid boolean config key: " + key + "=" + value + "; expected true or false");
    }

    private static int configuredInt(String key, int defaultValue) {
        String value = ConfigManager.get(key, Integer.toString(defaultValue));
        try {
            int parsed = Integer.parseInt(value);
            if (parsed < 0) {
                throw new IllegalStateException("Config key must be >= 0: " + key + "=" + value);
            }
            return parsed;
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid integer config key: " + key + "=" + value, e);
        }
    }

    private static Duration configuredDuration(String key, long defaultSeconds) {
        String value = ConfigManager.get(key, Long.toString(defaultSeconds));
        try {
            long parsed = Long.parseLong(value);
            if (parsed <= 0) {
                throw new IllegalStateException("Config key must be > 0: " + key + "=" + value);
            }
            return Duration.ofSeconds(parsed);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("Invalid duration config key: " + key + "=" + value, e);
        }
    }
}
