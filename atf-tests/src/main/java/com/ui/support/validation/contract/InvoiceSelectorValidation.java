package com.ui.support.validation.contract;
import org.testng.Assert;

/** Exact product selector observations; adapters supply values and retain their own lifecycle. */
public final class InvoiceSelectorValidation {
    public void correctProduct(String text) { Assert.assertTrue(text.contains("Correct product")); }
    public void noAdjacentProduct(String text) { Assert.assertFalse(text.contains("Wrong product")); }
    public void detailsOpened(String observed) { Assert.assertEquals(observed, "details 42"); }
    public void editOpened(String observed) { Assert.assertEquals(observed, "edit 42"); }
}
