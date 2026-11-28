package com.atf.reporting.aggregate.descriptor;

import com.atf.reporting.aggregate.AtfCoreAggregateArtifacts;
import com.atf.reporting.aggregate.AtfCoreAggregateRunCommands;
import com.atf.reporting.config.AtfCoreAggregateEngine;
import com.reporting.aggregate.AggregateReportDescriptor;

public final class AtfCoreAggregateReportDescriptor {
    private AtfCoreAggregateReportDescriptor() {
    }

    public static AggregateReportDescriptor create() {
        return AggregateReportDescriptor.builder()
                .testTitle("ATF Reporting Aggregate Summary")
                .description("One audit surface for reporting-owned local component cases. "
                        + "Other reactor modules retain separate native results.")
                .scopeLabel(AtfCoreAggregateArtifacts.testNgSweepLabel())
                .fragmentationReason(
                        "Extent runtime reports can be fragmented by adapter-isolation contract tests; "
                                + "this report is generated from TestNG suite results."
                )
                .auditShape(
                        "Every test node publishes TestNG result plus available @AtfContract / "
                                + "@AtfContractSuite metadata."
                )
                .addRunCommand(AtfCoreAggregateRunCommands.aggregateEngine(AtfCoreAggregateEngine.EXTENT))
                .build();
    }
}
