package com.reporting.contract.adapters.support.subjects;

import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;

/** Metadata-only API subject for reporting components; contains no executable test. */
@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.BASE_API_RUNTIME)
@AtfContractRef(AtfContractNarrativeIds.Contract.BASE_API_RUNTIME_CLASS)
public final class ApiReportSubject {
    private ApiReportSubject() { }
}
