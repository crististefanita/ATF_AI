package com.reporting.contract.aggregate.command;

import com.reporting.contract.aggregate.AtfCoreAggregateRunCommands;
import com.reporting.contract.config.AtfCoreAggregateEngine;
import com.support.contract.AtfContractRef;
import com.support.contract.AtfContractSuiteRef;
import com.support.contract.ids.AtfContractNarrativeIds;
import com.support.contract.ids.AtfSourcePaths;
import com.support.contract.ids.AtfTestGroups;
import com.reporting.listener.TestListener;
import org.testng.Assert;
import org.testng.annotations.Listeners;
import org.testng.annotations.Test;

@AtfContractSuiteRef(AtfContractNarrativeIds.Suite.ATF_CORE_AGGREGATE_EXTENT_CONTRACT_TEST_SUITE)
@AtfContractRef(AtfContractNarrativeIds.Contract.ATF_CORE_AGGREGATE_EXTENT_CONTRACT_TEST_CLASS)
@Listeners(TestListener.class)
@Test(groups = AtfTestGroups.EXTENT_ONLY)
public class AtfCoreAggregateRunCommandContractTest {
    @Test
    public void aggregate_extent_commands_reset_filters_and_reject_retired_engines() {
        String command = AtfCoreAggregateRunCommands.aggregateEngine(AtfCoreAggregateEngine.EXTENT);
        Assert.assertTrue(command.startsWith("mvn -pl atf-reporting -am test"));
        Assert.assertTrue(command.contains("-Datf.core.aggregate.report.enabled=true"));
        Assert.assertTrue(command.contains(AtfCoreAggregateRunCommands.resetSurefireTestFilterProperty()),
                "The complete Extent sweep must reset stale Surefire class/method filters.");
        Assert.assertTrue(command.contains("-Datf.core.aggregate.report.engine=extent"));
        Assert.assertEquals(AtfCoreAggregateEngine.parse(null), AtfCoreAggregateEngine.EXTENT);
        Assert.assertEquals(AtfCoreAggregateEngine.parse("off"), AtfCoreAggregateEngine.NONE);
        Assert.assertEquals(com.reporting.internal.ReportingEngine.from(" ExTeNt "),
                com.reporting.internal.ReportingEngine.EXTENT);
        for (String missing : new String[]{null, "", "  "}) {
            Assert.expectThrows(IllegalArgumentException.class,
                    () -> com.reporting.internal.ReportingEngine.from(missing));
        }
        for (String retired : new String[]{"allure", "both", "unknown"}) {
            Assert.expectThrows(IllegalArgumentException.class, () -> AtfCoreAggregateEngine.parse(retired));
            IllegalArgumentException invalid = Assert.expectThrows(IllegalArgumentException.class,
                    () -> com.reporting.internal.ReportingEngine.from(retired));
            Assert.assertTrue(invalid.getMessage().contains("reporting.engine"));
            Assert.assertTrue(invalid.getMessage().contains(retired));
        }
    }

    @Test
    public void advertisedSuiteCommandsResolveToMaintainedFiles() {
        Assert.assertTrue(java.nio.file.Files.isRegularFile(AtfSourcePaths.projectPath("atf-reporting").resolve(
                AtfCoreAggregateRunCommands.CORE_SUITE_XML)));
    }
}
