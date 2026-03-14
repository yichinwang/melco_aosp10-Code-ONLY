package com.siriusxm.emma.platform.fault;


import androidx.annotation.NonNull;

import com.siriusxm.emma.platform.log.CclLogger;

public enum FaultCoordinator implements IFaultCoordinator {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                faultCoordinator.getClass().getCanonicalName().getBytes());
    }

    public static final String TAG = FaultCoordinator.class.getSimpleName();

    // Native methods
    private native void initNative();
    private native void teardownNative();

    // The default coordinator is the null impl
    private IFaultCoordinator faultCoordinator = new NullFaultCoordinator();

    // region Setup
    public void init() {
        initNative();
    }

    public void teardown() {
        teardownNative();
    }

    public void setFaultCoordinator(@NonNull IFaultCoordinator faultCoordinator) {
        this.faultCoordinator = faultCoordinator;
    }
    // endregion

    // PAL interface methods (called from JNI)
    @SuppressWarnings("unused")
    public boolean willHandleFault(int fault) {
        return faultCoordinator.willHandleFault(fault);
    }
}
