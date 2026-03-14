/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import java.util.concurrent.TimeUnit;

/**
 * This class is responsible for storing data
 * that used in {@link TimerController} class
 */
public final class TimerProperties {

    private long mPeriod;
    private TimeUnit mUnit;

    public TimerProperties(long period, TimeUnit unit) {
        mPeriod = period;
        mUnit = unit;
    }

    /**
     * @return time period for timer
     */
    public long period() {
        return mPeriod;
    }

    /**
     * @return time units for timer
     */
    public TimeUnit timeUnit() {
        return mUnit;
    }
}
