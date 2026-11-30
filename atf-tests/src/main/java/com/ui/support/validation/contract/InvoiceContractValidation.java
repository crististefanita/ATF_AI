package com.ui.support.validation.contract;
import com.ui.support.pages.AccountPage;
import org.testng.Assert;

/** Invoice acceptance and rejection evidence, independent of navigation and reporting output. */
public final class InvoiceContractValidation {
    public AssertionError rejection(Runnable action) { return Assert.expectThrows(AssertionError.class, action::run); }
    public void listObservation(String observed, String expected, String url) {
        Assert.assertEquals(observed, expected);
        Assert.assertTrue(url.endsWith(AccountPage.INVOICES_PATH));
    }
    public void missingRow(AssertionError failure) {
        Assert.assertEquals(failure.getMessage(), "Expected customer invoice list to contain INV-123.",
                "Repair hint: retain exact missing/unrelated/prefix row evidence; a navigation error is a different failure.");
    }
    public void noDetailsBypass(String url) {
        Assert.assertFalse(url.contains("known-id"), "Details navigation must not bypass the missing customer invoice row.");
    }
    public void staleStatus(AssertionError failure) {
        Assert.assertTrue(failure.getMessage().startsWith("Expected the selected status to persist after reopening the order."),
                "Repair hint: an unrelated failure cannot prove rejection of the stale reopened status");
    }
    public void unrelatedOrder(AssertionError failure) {
        Assert.assertTrue(failure.getMessage().startsWith("Expected the matching admin order row to contain the updated status."),
                "Repair hint: the selected value must pass before the unrelated invoice row is rejected");
    }
}
