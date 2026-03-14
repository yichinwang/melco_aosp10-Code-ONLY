/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.sm;

import java.util.concurrent.TimeUnit;

public class TimeOutHandler {
    private FOTAStateMachine mFOTAStateMachine;
    private final long mMaxElapsedTime;
    private Runnable cancelSendReport;

    public TimeOutHandler(FOTAStateMachine sm, long maxElapsedTime, TimeUnit timeUnit) {
        mFOTAStateMachine = sm;
        // Convert maxElapsedTime  parameter to milliseconds
        mMaxElapsedTime = TimeUnit.MILLISECONDS.convert(maxElapsedTime, timeUnit);
        cancelSendReport = new Runnable() {
            @Override
            public void run() {
                onTimeOut();
            }
        };
    }

    protected FOTAStateMachine getStateMachine() {
        return mFOTAStateMachine;
    }

    public void start() {
        mFOTAStateMachine.getHandler().postDelayed(cancelSendReport, mMaxElapsedTime);
    }

    public void stop() {
        mFOTAStateMachine.getHandler().removeCallbacks(cancelSendReport);
    }

    public void onTimeOut() {}
}
