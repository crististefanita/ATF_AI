package com.ui.contract.support;

import com.reporting.StepLogger;
import com.reporting.ReportLogger;
import com.reporting.ReportingManager;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

public class UiActionAuditFixtureTest {
    private UiActionAuditFixture fixture;
    private ReportLogger previousOverride;

    @BeforeMethod(alwaysRun = true)
    public void prepareFixture() {
        previousOverride = ReportingManager.testLoggerForTests();
        fixture = new UiActionAuditFixture();
    }

    @AfterMethod(alwaysRun = true)
    public void releaseFixture() {
        try {
            if (fixture != null) fixture.close();
        } finally {
            ReportingManager.setLoggerForTests(previousOverride);
            StepLogger.clear();
        }
    }

    @Test
    public void closeClearsFailureStateAfterARejectedActionAndIsIdempotent() {
        ReportLogger invocationLogger = mock(ReportLogger.class);
        ReportingManager.setLoggerForTests(invocationLogger);
        fixture.givenInput(false, new IllegalStateException("Expected audit fixture failure"));
        Assert.expectThrows(AssertionError.class, () -> fixture.type("#password", "Password", "sentinel"));
        Assert.assertTrue(StepLogger.testHasFailed());
        AssertionError original = new AssertionError("Expected validation failure");
        AssertionError observed = Assert.expectThrows(AssertionError.class,
                () -> fixture.validate(() -> { throw original; }));
        Assert.assertSame(observed, original, "Returning the recorder must retain the original oracle failure");
        StepLogger.withConsoleMuted(() -> {
            StepLogger.startStep("Restored invocation logger");
            StepLogger.pass("Restored");
        });
        verify(invocationLogger).startStep("Restored invocation logger");
        verify(invocationLogger).pass("Restored");
        fixture.close();
        Assert.assertFalse(StepLogger.testHasFailed(), "The next invocation must not inherit an action failure");
        fixture.close();
        Assert.assertFalse(StepLogger.testHasFailed());
    }

    @Test
    public void unusedFixtureCanCloseAndCannotBeReboundAfterClose() {
        fixture.close();
        fixture.close();
        Assert.expectThrows(IllegalStateException.class, () -> fixture.givenInput(false, null));
    }
}
