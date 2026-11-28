package com.reporting.contract.regression;

import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.AtfContractRef;
import com.reporting.listener.TestListener;
import com.reporting.listener.internal.runtime.model.ExtentRuntimeInvocation;
import com.reporting.listener.internal.runtime.audit.model.RuntimeAuditSnapshot;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.EXTENT_RUNTIME_AUDIT_VALUE_OBJECT_CONTRACT_TEST_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.EXTENT_RUNTIME_AUDIT_VALUE_OBJECT_CONTRACT_TEST_CLASS)
@Listeners(TestListener.class)
public class ExtentRuntimeAuditValueObjectContractTest {

    @Test
    public void runtimeInvocationNormalizesNullableTextFields() throws Exception {
        ExtentRuntimeInvocation invocation = new ExtentRuntimeInvocation(
                " PASSED ",
                " com.example.Test ",
                " shouldPass ",
                123L,
                null,
                null
        );

        Assert.assertEquals(invocation.status(), "PASSED");
        Assert.assertEquals(invocation.className(), "com.example.Test");
        Assert.assertEquals(invocation.methodName(), "shouldPass");
        Assert.assertEquals(invocation.failureDetail(), "");
        Assert.assertEquals(invocation.annotationTags(), List.of());
        var method = com.reporting.adapters.extent.synthetic.SyntheticRuntimeInvocation.class
                .getDeclaredMethod("annotationTagsWithPackageTags", String.class, List.class);
        method.setAccessible(true);
        String[][] subjects = {
                {"com.ui.tests.ProductCase", "ATF_UI"}, {"com.ui.contract.WaitCase", "ATF_UI"},
                {"com.ui.engine.selenium.ProviderCase", "ATF_UI"}, {"com.ui.engine.playwright.ProviderCase", "ATF_UI"},
                {"com.ui.runtime.BaseCase", "ATF_UI"}, {"com.ui.reporting.EvidenceCase", "ATF_UI"},
                {"com.api.tests.ProductCase", "ATF_API"}, {"com.api.contract.ReuseCase", "ATF_API"},
                {"com.reporting.contract.PublishCase", "ATF_REPORTING"}, {"com.support.config.ConfigCase", "ATF_CORE"},
                {"com.atf.support.LegacyCase", "ATF_CORE"}, {"com.atf.reporting.LegacyCase", "ATF_REPORTING"},
                {"com.atf.ui.LegacyCase", "ATF_UI"}, {"com.atf.api.LegacyCase", "ATF_API"},
                {"com.atf.governance.SourceCase", ""}, {"com.atf.governance.ui.BoundaryCase", ""},
                {"com.ui.tested.Unrelated", ""}, {"external.com.api.tests.Unrelated", ""},
                {"com.api.contractExtra.Unrelated", ""}, {"com.reportingExtra.Unrelated", ""},
                {"com.supportExtra.Unrelated", ""}
        };
        for (String[] subject : subjects) {
            List<String> expected = subject[1].isEmpty() ? List.of() : List.of(subject[1]);
            Assert.assertEquals(com.reporting.listener.internal.runtime.model.ExtentRuntimeTags.from(
                    org.testng.internal.TestResult.newEmptyTestResult(), null, subject[0]), expected, subject[0]);
            Assert.assertEquals(method.invoke(null, subject[0], List.of()), expected, subject[0]);
        }
    }

    @Test
    public void runtimeInvocationDoesNotRetainMutableAnnotationTags() {
        List<String> tags = new ArrayList<>();
        tags.add("@Smoke");

        ExtentRuntimeInvocation invocation = new ExtentRuntimeInvocation(
                "FAILED",
                "com.example.Test",
                "shouldFail",
                456L,
                "boom",
                tags
        );

        tags.add("@LateMutation");

        Assert.assertEquals(invocation.annotationTags(), List.of("@Smoke"));
        Assert.expectThrows(
                UnsupportedOperationException.class,
                () -> invocation.annotationTags().add("@CannotMutate")
        );
    }

    @Test
    public void runtimeAuditSnapshotSortsAndDetachesFromMutableSource() {
        List<ExtentRuntimeInvocation> source = Collections.synchronizedList(new ArrayList<>());
        source.add(new ExtentRuntimeInvocation("PASSED", "b.Test", "second", 20L, "", List.of()));
        source.add(new ExtentRuntimeInvocation("FAILED", "a.Test", "first", 10L, "boom", List.of("@Smoke")));

        List<ExtentRuntimeInvocation> snapshot = RuntimeAuditSnapshot.sortedCopy(source);
        source.clear();

        Assert.assertEquals(snapshot.size(), 2);
        Assert.assertEquals(snapshot.get(0).line(), "FAILED | a.Test#first");
        Assert.assertEquals(snapshot.get(1).line(), "PASSED | b.Test#second");
    }
}
