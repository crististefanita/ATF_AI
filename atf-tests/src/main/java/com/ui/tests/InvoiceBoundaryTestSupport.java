package com.ui.tests;

import com.ui.support.component.AccountInvoiceBoundaryComponent;
import com.ui.runtime.BaseTestUI;
import com.ui.support.validation.AccountInvoiceBoundaryValidation;

abstract class InvoiceBoundaryTestSupport extends BaseTestUI {
    protected final AccountInvoiceBoundaryComponent invoice = new AccountInvoiceBoundaryComponent();
    protected final AccountInvoiceBoundaryValidation verify = new AccountInvoiceBoundaryValidation();
}
