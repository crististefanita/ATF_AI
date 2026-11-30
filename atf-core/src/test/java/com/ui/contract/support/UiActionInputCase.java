package com.ui.contract.support;

/** Immutable input and expectation for one existing audit data row. */
public final class UiActionInputCase {
    public final String id;
    public final String selector;
    public final String description;
    public final String value;
    public final boolean sensitive;
    public final boolean autoWait;

    public UiActionInputCase(String id, String selector, String description, String valueKind,
                             boolean sensitive, boolean autoWait) {
        this.id = id;
        this.selector = selector;
        this.description = description;
        this.value = "NULL".equals(valueKind) ? null : "EMPTY".equals(valueKind) ? "" : "audit-input-sentinel";
        this.sensitive = sensitive;
        this.autoWait = autoWait;
    }
}
