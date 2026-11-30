package com.ui.contract.support;

import com.reporting.StepLogger;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class UiActionAuditFixtureTest {
    private UiActionAuditFixture fixture;

    @BeforeMethod(alwaysRun = true)
    public void prepareFixture() { fixture = new UiActionAuditFixture(); }

    @AfterMethod(alwaysRun = true)
    public void releaseFixture() { if (fixture != null) fixture.close(); }

    @Test
    public void closeClearsFailureStateAfterARejectedActionAndIsIdempotent() {
        fixture.givenInput(false, new IllegalStateException("Expected audit fixture failure"));
        Assert.expectThrows(AssertionError.class, () -> fixture.type("#password", "Password", "sentinel"));
        Assert.assertTrue(StepLogger.testHasFailed());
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
