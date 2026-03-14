package com.siriusxm.emma.platform.clock;

import androidx.annotation.NonNull;

import com.siriusxm.emma.platform.log.CclLogger;

public enum ClockService implements IClockService {
    INSTANCE;

    public void printImpl(String tag) {
        CclLogger.INSTANCE.log(CclLogger.PRIORITY_INFO,
                "PAL".getBytes(),
                tag.getBytes(),
                "printImpl".getBytes(),
                -1,
                clockServiceImpl.getClass().getCanonicalName().getBytes());
    }

    native void initNative();
    native void teardownNative();

    public void init() {
        initNative();
    }

    public void teardown() {
        teardownNative();
    }

    private IClockService clockServiceImpl = new NullClockServiceImpl();

    public void setClockServiceImpl(@NonNull IClockService clockServiceImpl) {
        this.clockServiceImpl = clockServiceImpl;
    }

    // region JNI Methods
    public long currentUpTimeTickCount() {
        return clockServiceImpl.currentUpTimeTickCount();
    }

    public long currentWallTimeTickCount() {
        return clockServiceImpl.currentWallTimeTickCount();
    }

    @Override
    public long convertESTTimeToUTC(long estTime) {
        return clockServiceImpl.convertESTTimeToUTC(estTime);
    }

    @Override
    public long getMidnightEpochEST() {
        return clockServiceImpl.getMidnightEpochEST();
    }
    // endregion
}
