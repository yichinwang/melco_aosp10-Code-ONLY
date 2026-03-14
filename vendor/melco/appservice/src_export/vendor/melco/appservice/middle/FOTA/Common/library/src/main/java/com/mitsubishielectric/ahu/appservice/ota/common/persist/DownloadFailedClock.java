/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.common.persist;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;

import java.util.concurrent.TimeUnit;


/**
 * DownloadFailedClock countdowns day from download failed.
 */
public class DownloadFailedClock  {
    private static final long CLOCK_MAX_ELAPSED_TIME_DAY = 7;
    private final PersistentStore mPersistentStore;
    private final long mMaxElapsedTime;
    private final TimeUnit mTimeUnit;
    private final long DEFAULT_CLOCK_VALUE = 0L;

    public DownloadFailedClock(@NonNull PersistentStore persistentStore) {
        mPersistentStore = persistentStore;
        mTimeUnit = TimeUnit.DAYS;
        // Convert maxElapsedTime  parameter to milliseconds
        mMaxElapsedTime = TimeUnit.MILLISECONDS.convert(CLOCK_MAX_ELAPSED_TIME_DAY, mTimeUnit);
    }

    public void startClock(String key) {
        CommonLog.d(LibOtaCommonLog.LogID.PC_START_CLOCK);
        mPersistentStore.writeLong(key, System.currentTimeMillis());
    }


    public void startClockIfNotStarted(String key) {
        if (isClockStarted(key) == DEFAULT_CLOCK_VALUE) {
            startClock(key);
        }
    }

    public boolean isTimePassed(String key) {
        boolean result = false;

        long currentTime = System.currentTimeMillis();
        long startTime = mPersistentStore.readLong(key, currentTime);
        if (currentTime - startTime > mMaxElapsedTime) {
            result = true;
        }
        CommonLog.d(LibOtaCommonLog.LogID.PC_IS_TIME_PASSED, result ? "true" : "false");

        return result;
    }

    public void stopClock(String key) {
        CommonLog.d(LibOtaCommonLog.LogID.PC_STOP_CLOCK);
        mPersistentStore.remove(key);
    }

    public long isClockStarted(String key) {
        long currValue =  mPersistentStore.readLong(key, DEFAULT_CLOCK_VALUE);
        return mTimeUnit.convert(currValue, TimeUnit.MILLISECONDS);
    }
}
