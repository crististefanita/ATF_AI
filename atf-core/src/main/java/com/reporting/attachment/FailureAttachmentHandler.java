package com.reporting.attachment;

public interface FailureAttachmentHandler {

    void onTestFailure();

    default void onTestStart() {
    }
}