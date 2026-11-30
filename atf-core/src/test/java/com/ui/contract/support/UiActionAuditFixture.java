package com.ui.contract.support;

import com.reporting.ReportLogger;
import com.reporting.ReportingManager;
import com.reporting.StepLogger;
import com.ui.engine.UIEngine;
import com.ui.runtime.UiInteractionTracker;
import com.ui.support.actions.UIActions;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.nullable;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** Owns audit bindings for one test invocation; assertions remain in the validation helper. */
public final class UiActionAuditFixture implements AutoCloseable {
    private ReportLogger previousLogger;
    private final List<String> events = new ArrayList<>();
    private final AtomicReference<String> typedValue = new AtomicReference<>();
    private UIEngine engine;
    private boolean bound;
    private boolean closed;

    public void givenInput(boolean autoWait, RuntimeException failure) {
        if (closed) throw new IllegalStateException("An audit fixture cannot be reused after close");
        if (!bound) previousLogger = ReportingManager.tryGetLogger();
        bound = true;
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null);
        UiInteractionTracker.clear();
        StepLogger.clear();
        events.clear();
        typedValue.set(null);
        engine = mock(UIEngine.class);
        when(engine.supportsAutoWait()).thenReturn(autoWait);
        doAnswer(invocation -> { events.add("engine:wait"); return null; })
                .when(engine).waitForVisible(anyString(), anyInt());
        doAnswer(invocation -> {
            typedValue.set(invocation.getArgument(1));
            events.add("engine:type");
            if (failure != null) throw failure;
            return null;
        }).when(engine).type(anyString(), nullable(String.class));
        UiEngineThreadLocalTestSupport.setEngineForCurrentThread(engine);
        StepLogger.setDelegate(recordingReport());
    }

    public void type(String selector, String description, String value) {
        StepLogger.withConsoleMuted(() -> UIActions.type(selector, description, value));
    }

    /** Return the recording delegate before result listeners run, even when validation fails. */
    public void validate(Runnable assertions) {
        try {
            assertions.run();
        } finally {
            StepLogger.setDelegate(previousLogger);
        }
    }

    public List<String> events() { return List.copyOf(events); }
    public String typedValue() { return typedValue.get(); }
    public UIEngine engine() { return engine; }

    /** Seal a validated synthetic rejection before listeners derive a final report verdict. */
    public void finishExpectedRejection() { close(); }

    private ReportLogger recordingReport() {
        ReportLogger report = mock(ReportLogger.class);
        doAnswer(invocation -> { events.add("step:" + invocation.getArgument(0)); return null; })
                .when(report).startStep(anyString());
        doAnswer(invocation -> { events.add("detail:" + invocation.getArgument(0)); return null; })
                .when(report).logDetail(anyString());
        doAnswer(invocation -> { events.add("pass:" + invocation.getArgument(0)); return null; })
                .when(report).pass(anyString());
        doAnswer(invocation -> { events.add("fail:" + invocation.getArgument(0)); return null; })
                .when(report).fail(anyString(), anyString());
        return report;
    }

    @Override
    public void close() {
        if (closed) return;
        closed = true;
        if (!bound) return;
        Throwable first = null;
        for (Runnable release : List.<Runnable>of(
                () -> UiEngineThreadLocalTestSupport.setEngineForCurrentThread(null),
                UiInteractionTracker::clear, StepLogger::clear,
                () -> StepLogger.setDelegate(previousLogger))) {
            try { release.run(); }
            catch (RuntimeException | Error failure) {
                if (first == null) first = failure;
                else if (first != failure) first.addSuppressed(failure);
            }
        }
        if (first instanceof Error) throw (Error) first;
        if (first instanceof RuntimeException) throw (RuntimeException) first;
    }
}
