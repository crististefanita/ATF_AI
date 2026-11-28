package com.atf.reporting.adapters.support;

import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.ui.runtime.BaseTestUI;

/** Metadata-only UI subject preserving the existing UI lifecycle type for report fixtures. */
@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.REGISTRATION_TESTS_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.REGISTRATION_TESTS_CLASS)
public final class UiReportSubject extends BaseTestUI {
}
