package com.siriusxm.emma.platform.dlstatus;

import com.siriusxm.emma.platform.log.CclLogger;

public enum DLStatus {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                impl.getClass().getCanonicalName().getBytes());
    }

    native void initNative();
    native void teardownNative();
    native void updateNative(long ptr, long event);

    private IDLStatus impl = new NullDLStatusImpl();
    public void setImpl(IDLStatus impl) {
        this.impl = impl;
    }

    private static long INVALID_PTR = -1L;
    private long ptr;

    public void init() {
        initNative();
    }

    public void teardown() {
        ptr = INVALID_PTR;
        teardownNative();
    }

    private boolean isValidNative() {
        return ptr != INVALID_PTR;
    }

    void setDLStatusListener(long ptr) {
        this.ptr = ptr;
        if(!isValidNative()) {
            cleanup();
        }
    }
    public void update(com.siriusxm.emma.generated.IDLStatus.DLStatusEvent event) {
        if(isValidNative()) {
            updateNative(ptr, event.swigValue());
        }
    }

    // Interface methods
    void beginModuleShutdownPeriod() {
        this.impl.beginModuleShutdownPeriod();
    }
    void notifyModuleTemperature(long moduleTemperature) {
        this.impl.notifyModuleTemperature(com.siriusxm.emma.generated.IDLStatus.ModuleTemperature.swigToEnum((int) moduleTemperature));
    }
    void cleanup() {
        impl.cleanup();
    }
}
