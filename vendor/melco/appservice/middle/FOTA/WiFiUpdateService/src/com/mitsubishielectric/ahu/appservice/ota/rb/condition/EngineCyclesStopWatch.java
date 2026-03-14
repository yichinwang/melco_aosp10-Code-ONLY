/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

/**
 * Helper class to measure prev and cumulated ign elapsed time.
 */
public class EngineCyclesStopWatch extends StopWatch {

    private long mPrevIgnitionTime = 0L;
    private long mCumulatedTime = 0L;

    public void stop() {
        if (isRunning) {
            super.stop();
            mCumulatedTime += getElapsedTime();
            mPrevIgnitionTime = mCumulatedTime;
        }
    }

    public long getCumulatedTime() {
        if (isRunning) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE, "EngineCyclesStopWatch: getCumulatedTime() called. " +
                    "isRunning = true, returning the current cumulated time");
        } else {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_GENERAL_MESSAGE, "EngineCyclesStopWatch: getCumulatedTime() called. " +
                    "isRunning = false, returning the saved cumulated time");
        }
        return isRunning ? mCumulatedTime + getElapsedTime() : mPrevIgnitionTime;
    }

    public void resetCumulatedTime() {
        mCumulatedTime = 0L;
    }

    public long getPrevIgnitionTime() {
        return mPrevIgnitionTime;
    }

    public void resetPrevIgnitionTime() {
        mPrevIgnitionTime = 0L;
    }
}
