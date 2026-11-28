package com.reporting.contract.failurefixtures;

import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfTestGroups;
import com.support.config.ConfigManagerFileContractTest;
import com.reporting.contract.adapters.ExtentAdapterTest;
import com.reporting.contract.regression.overview.ExtentPublishedOverviewInspectorContractTest;
import com.reporting.listener.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@Listeners(TestListener.class)
public final class LongReferenceFailureSignatureFixture {
    public static final String ACTIONABLE_REASON = FailureFixtureReferencePaths.ACTIONABLE_REASON;
    public static final String FIRST_REFERENCE_TITLE = FailureFixtureReferencePaths.FIRST_REFERENCE_TITLE;
    public static final String REPEATED_SOURCE_PREFIX = FailureFixtureReferencePaths.REPEATED_SOURCE_PREFIX;
    public static final String DIAGNOSTIC_SHELL_REFERENCE = FailureFixtureReferencePaths.DIAGNOSTIC_SHELL_REFERENCE;

    private static final String LONG_REFERENCE_ERROR =
            ACTIONABLE_REASON
                    + "to contract-narratives.yml via refs; real ATF test refs=["
                    + FailureFixtureReferencePaths.refs(
                            FailureFixtureReferencePaths.ref(ConfigManagerFileContractTest.class,
                                    AtfContractRef.class),
                            FailureFixtureReferencePaths.ref(ConfigManagerFileContractTest.class,
                                    AtfContractSuiteRef.class),
                            FailureFixtureReferencePaths.ref("com.api.contract.ApiCoreExecutionArchitectureContractTest",
                                    AtfContractRef.class),
                            FailureFixtureReferencePaths.ref("com.api.contract.ApiCoreExecutionArchitectureContractTest",
                                    AtfContractSuiteRef.class),
                            FailureFixtureReferencePaths.ref(ExtentAdapterTest.class, AtfContractRef.class),
                            FailureFixtureReferencePaths.ref(ExtentAdapterTest.class, AtfContractSuiteRef.class),
                            FailureFixtureReferencePaths.ref(ExtentPublishedOverviewInspectorContractTest.class,
                                    AtfContractRef.class))
                    + "]";

    public static String errorMessage() {
        return LONG_REFERENCE_ERROR;
    }

    @Test(groups = AtfTestGroups.CONTROLLED_FAILURE_FIXTURE)
    public void long_reference_failure_signature_is_compacted_in_extent_triage() {
        if (!FailureFixtureSwitch.isEnabled()) {
            return;
        }
        Assert.fail(errorMessage());
    }
}
