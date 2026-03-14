/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import org.junit.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class TimerPropertiesTest {

    private final long mTimerPeriod = 100;
    private final TimeUnit mTimeUnit = TimeUnit.HOURS;

    private final TimerProperties tp = new TimerProperties(mTimerPeriod, mTimeUnit);

    @Test
    public void period() {
        assertEquals(tp.period(), mTimerPeriod);
    }

    @Test
    public void timeUnit() {
        assertEquals(tp.timeUnit(), mTimeUnit);
    }
}