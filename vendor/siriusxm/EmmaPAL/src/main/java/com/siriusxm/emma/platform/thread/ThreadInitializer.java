package com.siriusxm.emma.platform.thread;

import java.util.concurrent.atomic.AtomicBoolean;

public enum ThreadInitializer {
    INSTANCE;

    private static final AtomicBoolean initialized = new AtomicBoolean(false);

    // region Native methods
    private native void nativeInit();
    private native void nativeTeardown();
    // endregion

    public void init() {
        if (initialized.compareAndSet(false, true)) {
            nativeInit();
        }
    }

    public void teardown() {
        if (initialized.compareAndSet(true, false)) {
            nativeTeardown();
        }
    }
}