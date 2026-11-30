package com.ui.support.validation.contract;

import com.reporting.ReportLogger;
import com.reporting.ReportingManager;
import com.reporting.StepLogger;
import com.reporting.TestStatus;
import java.util.ArrayList;
import java.util.List;

/** Records subject evidence independently of an HTML backend and restores the invocation reporter. */
public final class ValidationAudit implements ReportLogger, AutoCloseable {
    private final ReportLogger original = ReportingManager.tryGetLogger();
    private final List<String> events = new ArrayList<>();
    private final List<String> details = new ArrayList<>();
    private final List<String> failures = new ArrayList<>();
    private boolean closed;

    public static ValidationAudit record() {
        ValidationAudit audit = new ValidationAudit();
        StepLogger.clear();
        StepLogger.setDelegate(audit);
        return audit;
    }

    private ValidationAudit() { }
    public List<String> events() { return List.copyOf(events); }
    public List<String> details() { return List.copyOf(details); }
    public List<String> failures() { return List.copyOf(failures); }

    /** Keep assertions observable, then return the reporter before result listeners narrate the test. */
    public void verify(Runnable validations) {
        try { validations.run(); }
        finally { close(); }
    }

    @Override public void close() {
        if (closed) return;
        closed = true;
        StepLogger.clear();
        StepLogger.setDelegate(original);
    }

    @Override public void startTest(String name, String description) { }
    @Override public void endTest(TestStatus status) { }
    @Override public void startStep(String title) { events.add("step:" + title); }
    @Override public void logDetail(String detail) { details.add(detail); }
    @Override public void pass(String message) { events.add("pass:" + message); }
    @Override public void fail(String message, String stacktrace) {
        events.add("fail:" + message);
        failures.add(stacktrace);
    }
    @Override public void attachScreenshotBase64(String image, String title) { }
    @Override public void logCodeBlock(String code) { }
    @Override public void flush() { }
}
