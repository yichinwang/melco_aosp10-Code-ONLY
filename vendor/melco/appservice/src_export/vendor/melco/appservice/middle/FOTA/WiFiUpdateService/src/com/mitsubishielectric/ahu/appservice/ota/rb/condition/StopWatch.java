/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import android.os.SystemClock;

/**
 * Helper class to measure elapsed time.
 */
public class StopWatch {
    private long mStartTime   = 0L;
    private long mStopTime    = 0L;
    protected boolean isRunning = false;

    public void start() {
        if (!isRunning) {
            mStartTime = SystemClock.uptimeMillis();
            isRunning = true;
        }
    }

    public void stop() {
        if (isRunning) {
            mStopTime = SystemClock.uptimeMillis();
            isRunning = false;
        }
    }

    public long getElapsedTime() {
        long result = 0;

        if (isRunning) {
            result = SystemClock.uptimeMillis() - mStartTime;
        } else {
            result = mStopTime - mStartTime;
        }

        return result;
    }
}
