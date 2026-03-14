package com.siriusxm.emma.platform.connectionstatus;

import com.siriusxm.emma.platform.log.CclLogger;

public enum ConnectionStatus {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                impl.getClass().getCanonicalName().getBytes());
    }

    private native void initNative();
    private native void teardownNative();
    private native void updateNative(long ptr);

    private IConnectionStatus impl = new NullConnectionState();
    public void setImpl(IConnectionStatus connectionState) {
        this.impl = connectionState;
    }

    private static long INVALID_PTR = -1L;
    private long mPtr = -1L;

    public void teardown() {
        mPtr = INVALID_PTR;
        teardownNative();
    }

    public void init() {
        initNative();
    }

    private boolean isValidNative() {
        return mPtr != INVALID_PTR;
    }

    // region jni-called methods
    public long getConnectionState() {
        return impl.getConnectionState().ordinal();
    }

    public long getDisconnectedReason() {
        return impl.getDisconnectedReason().ordinal();
    }

    public long getNetworkType() {
        return impl.getNetworkType().ordinal();
    }

    public long getSignalStrength() {
        return impl.getSignalStrength().ordinal();
    }

    public void setListener(long ptr) {
        mPtr = ptr;

        // Do an initial update when we get our listener
        updateNative(mPtr);
    }
    // endregion

    // Contract is to call this once your implementation updates its knowledge about network state
    public void statusChanged() {
        if (isValidNative()) {
            updateNative(mPtr);
        }
    }
}
