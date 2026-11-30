package com.ui.tests.component;

import com.ui.contract.support.StubUiEngine;
import com.ui.contract.support.UiEngineThreadLocalTestSupport;
import com.reporting.StepLogger;
import com.ui.support.actions.AccountInvoiceActions;
import com.ui.support.model.AccountInvoiceContext;
import com.ui.support.model.AccountInvoiceDetailsContext;
import com.ui.support.model.AdminOrderStatusContext;
import com.ui.support.pages.AccountPage;
import com.ui.support.validation.AdminOrderStatusValidation;
import com.ui.support.validation.contract.InvoiceContractValidation;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

public class InvoiceEvidenceContractTest {
    private final InvoiceContractValidation verify = new InvoiceContractValidation();
    private String previousTimeout;
    private final InvoiceEngine engine = new InvoiceEngine();

    @BeforeMethod
    public void installEngine() {
        previousTimeout = System.getProperty("ui.wait.timeout.seconds");
        System.setProperty("ui.wait.timeout.seconds", "1");
        engine.url = "";
        engine.rowText = "";
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);
    }

    @AfterMethod(alwaysRun = true)
    public void restoreEngine() {
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null);
        if (previousTimeout == null) System.clearProperty("ui.wait.timeout.seconds");
        else System.setProperty("ui.wait.timeout.seconds", previousTimeout);
        StepLogger.clear();
    }

    @Test
    public void listEvidenceComesFromObservedInvoiceRow() {
        engine.rowText = "INV-123  Pliers  19.95  COMPLETED";
        String observed = new AccountInvoiceActions().openInvoiceListAndReadRow("INV-123");
        verify.listObservation(observed, engine.rowText, engine.url);
    }

    @Test
    public void knownCreationIdCannotReplaceMissingCustomerListEvidence() {
        engine.rowText = "";
        AccountInvoiceContext invoice = new AccountInvoiceContext(
                null, "Pliers", "19.95", "Cash on Delivery", "INV-123", "known-id");
        AssertionError failure = verify.rejection(
                () -> new AccountInvoiceActions().openInvoiceDetails(invoice));
        verify.missingRow(failure);
        verify.noDetailsBypass(engine.url);
    }

    @Test
    public void unrelatedInvoiceDoesNotSatisfyCustomerListEvidence() {
        engine.rowText = "INV-999  Pliers  19.95  COMPLETED";
        AssertionError failure = verify.rejection(
                () -> new AccountInvoiceActions().openInvoiceListAndReadRow("INV-123"));
        verify.missingRow(failure);
    }

    @Test
    public void invoiceNumberPrefixCannotProveAnotherInvoiceExists() {
        engine.rowText = "INV-1234  Pliers  19.95  COMPLETED";
        AssertionError failure = verify.rejection(
                () -> new AccountInvoiceActions().openInvoiceListAndReadRow("INV-123"));
        verify.missingRow(failure);
    }

    @Test
    public void persistedStatusMustMatchSelectedValueAfterReopen() {
        AdminOrderStatusContext context = statusContext("NEW", "INV-123 COMPLETED");
        AssertionError failure = verify.rejection(
                () -> new AdminOrderStatusValidation().assertAdminStatusTransitionIsSaved(context));
        verify.staleStatus(failure);
    }

    @Test
    public void statusOnUnrelatedOrderCannotProveTransition() {
        AdminOrderStatusContext context = statusContext("COMPLETED", "INV-999 COMPLETED");
        AssertionError failure = verify.rejection(
                () -> new AdminOrderStatusValidation().assertAdminStatusTransitionIsSaved(context));
        verify.unrelatedOrder(failure);
    }

    @Test
    public void matchingReopenedStatusAndOrderRowProveTransition() {
        new AdminOrderStatusValidation().assertAdminStatusTransitionIsSaved(
                statusContext("COMPLETED", "INV-123 COMPLETED"));
    }

    @Test
    public void statusLabelAndPersistedValueRemainSeparateEvidence() {
        AdminOrderStatusContext baseline = statusContext("COMPLETED", "INV-123 COMPLETED");
        AdminOrderStatusContext context = new AdminOrderStatusContext(
                baseline.getInvoiceDetails(), "awaiting-fulfillment", baseline.getAdminListBodyBefore(),
                baseline.getAdminEditBodyBefore(), "Awaiting Fulfillment", "INV-123 Awaiting Fulfillment",
                "INV-123 Awaiting Fulfillment", baseline.getCustomerListBodyAfter(),
                baseline.getCustomerDetailsBodyAfter(), baseline.getAdminEditUrl(), baseline.getCustomerDetailsUrl(),
                "awaiting-fulfillment", "Awaiting Fulfillment");
        new AdminOrderStatusValidation().assertAdminStatusTransitionIsSaved(context);
        new AdminOrderStatusValidation().assertAdminReloginKeepsUpdatedStatus(context);
    }

    private AdminOrderStatusContext statusContext(String selectedStatus, String row) {
        AccountInvoiceContext invoice = new AccountInvoiceContext(
                null, "Pliers", "19.95", "Cash on Delivery", "INV-123", "known-id");
        AccountInvoiceDetailsContext details = new AccountInvoiceDetailsContext(
                invoice, "INV-123 19.95", "Pliers 19.95", "/account/invoices/known-id");
        return new AdminOrderStatusContext(details, "COMPLETED", "INV-123 NEW",
                "Status NEW COMPLETED", "Status NEW COMPLETED", row, row,
                details.getInvoiceListBody(), details.getDetailsBody(),
                "/admin/orders/edit/known-id", details.getDetailsUrl(), selectedStatus, "COMPLETED");
    }

    private static final class InvoiceEngine extends StubUiEngine {
        private String url = "";
        private String rowText = "";

        @Override public void open(String value) { url = value; }
        @Override public String getCurrentUrl() { return url; }
        @Override public boolean isVisible(String selector) { return !rowText.isBlank(); }
        @Override public String getText(String selector) { return rowText; }
    }
}
