package com.siriusxm.emma.platform.dbfault;

import com.siriusxm.emma.platform.log.CclLogger;
import java.util.concurrent.atomic.AtomicLong;
import android.util.Log;

public enum DbRestoreStatus {
    INSTANCE;
    private static final String TAG = DbRestoreStatus.class.getSimpleName();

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
    private native void updateNative(long ptr, String service);

    private IDbRestoreStatus impl = new NullDbRestoreStatus();

    public void setImpl(IDbRestoreStatus dbRestoreState) {
        this.impl = dbRestoreState;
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
    public long getSXeDbStatus(byte[] service) {
        return impl.getSXeDbStatus(service).ordinal();
    }

    public long restoreSXeDb(byte[] service) {
        return impl.restoreSXeDb(service).ordinal();
    }

    public void setListener(long ptr) {
        mPtr = ptr;

        // Do an initial update when we get our listener
        //updateNative(mPtr);
    }
    // endregion

    // Contract is to call this once your implementation updates its knowledge about db restore state
    public void statusChanged(String service) {
        Log.d(TAG,"onStatusChanged: ServiceName: " + service);
        if (isValidNative()) {
            updateNative(mPtr, service);
        }
    }

    public void updateProgress(String service) {
        Log.d(TAG,"updateProgress: ServiceName: " + service);
        if (isValidNative()) {
            updateNative(mPtr, service);
        }
    }
}
