package com.ui.contract.support;

import com.reporting.StepLogger;
import org.testng.Assert;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

/** Existing audit oracles separated from fixture setup and the action under test. */
public final class UiActionAuditAssertions {
    private UiActionAuditAssertions() { }

    public static void acceptedInput(UiActionAuditFixture fixture, UiActionInputCase input) {
        Assert.assertTrue(Objects.equals(fixture.typedValue(), input.value),
                "The original input must reach the engine unchanged: " + input.id);
        List<String> expected = new ArrayList<>(List.of(
                "step:Type into element: " + input.description,
                "detail:locator=" + input.selector,
                "detail:value=" + (input.sensitive ? "[REDACTED]" : input.value)));
        if (!input.autoWait) expected.addAll(List.of("detail:Wait for visible: " + input.selector, "engine:wait"));
        expected.addAll(List.of("engine:type", "pass:Typed"));
        Assert.assertEquals(fixture.events(), expected, "Input audit must retain ordered details and one verdict: " + input.id);
        if (input.sensitive && input.value != null && !input.value.isEmpty()) {
            Assert.assertFalse(String.join("\n", fixture.events()).contains(input.value), "Sensitive input must not appear in report events");
        }
        verify(fixture.engine()).supportsAutoWait();
        verify(fixture.engine()).type(anyString(), nullable(String.class));
        if (!input.autoWait) verify(fixture.engine()).waitForVisible(anyString(), anyInt());
        verifyNoMoreInteractions(fixture.engine());
    }

    public static void rejectedInput(UiActionAuditFixture fixture, AssertionError observed, RuntimeException failure) {
        Assert.assertSame(observed.getCause(), failure, "The existing provider failure identity must be preserved");
        Assert.assertTrue("audit-failure-sentinel".equals(fixture.typedValue()), "Failure must follow the original typed input");
        Assert.assertTrue(fixture.events().contains("detail:value=[REDACTED]"));
        Assert.assertEquals(fixture.events().stream().filter(event -> event.startsWith("fail:")).count(), 1L);
        Assert.assertFalse(fixture.events().stream().anyMatch(event -> event.startsWith("pass:")));
        Assert.assertFalse(String.join("\n", fixture.events()).contains("audit-failure-sentinel"));
        Assert.assertTrue(StepLogger.testHasFailed(), "The failed action must retain its failure state");
    }
}
