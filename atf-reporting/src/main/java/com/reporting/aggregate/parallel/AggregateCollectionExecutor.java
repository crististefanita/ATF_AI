package com.reporting.aggregate.parallel;

@FunctionalInterface
public interface AggregateCollectionExecutor {
    AggregateCollectionResult execute(AggregateCollectionSpec spec) throws Exception;
}
