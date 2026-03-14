/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.util.concurrent.TimeUnit;

/**
 * Base class for persistent time measurement.
 */
public class PersistentClock {
    private final PersistentStore mPersistentStore;
    private final String mPersistentKey;
    private final long mMaxElapsedTime;
    private final TimeUnit mTimeUnit;
    private final long DEFAULT_CLOCK_VALUE = 0L;

    protected PersistentClock(PersistentStore persistentStore, String key, long maxElapsedTime, TimeUnit timeUnit) {
        mPersistentStore = persistentStore;
        mPersistentKey = key;
        mTimeUnit = timeUnit;
        // Convert maxElapsedTime  parameter to milliseconds
        mMaxElapsedTime = TimeUnit.MILLISECONDS.convert(maxElapsedTime, timeUnit);
    }

    /**
     * Save current real time clock value in milliseconds to the persistent memory.
     * All onwards calls to {@link #isClockStarted} will return <code>true</code>
     * until the next call to the {@link #stopClock}
     */
    public void startClock() {
        CommonLog.d(LibOtaCommonLog.LogID.PC_START_CLOCK);
        mPersistentStore.writeLong(mPersistentKey, System.currentTimeMillis());
    }

    /**
     * Save current real time clock value to the persistent memory
     * if it was not saved before
     */
    public void startClockIfNotStarted() {
        if (isClockStarted() == DEFAULT_CLOCK_VALUE) {
            startClock();
        }
    }

    /**
     * Returns <code>true</code> if max elapsed time value has been reached
     */
    public boolean isTimePassed() {
        boolean result = false;

        long currentTime = System.currentTimeMillis();
        long startTime = mPersistentStore.readLong(mPersistentKey, currentTime);
        if (currentTime - startTime > mMaxElapsedTime) {
            result = true;
        }
        CommonLog.d(LibOtaCommonLog.LogID.PC_IS_TIME_PASSED, result ? "true" : "false");

        return result;
    }

    /**
     * Reset max elapsed time value.
     * All onwards calls to {@link #isClockStarted} will return <code>false</code>
     * until the next call to the {@link #startClock}
     */
    public void stopClock() {
        CommonLog.d(LibOtaCommonLog.LogID.PC_STOP_CLOCK);
        mPersistentStore.remove(mPersistentKey);
    }

    /**
     * Check if clock value has been already saved
     *
     * @return current clock value since clock started using class
     * specific {@link java.util.concurrent.TimeUnit} unit. Zero means clock not started
     */
    public long isClockStarted() {
        long currValue =  mPersistentStore.readLong(mPersistentKey, DEFAULT_CLOCK_VALUE);
        return mTimeUnit.convert(currValue, TimeUnit.MILLISECONDS);
    }
}
