/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import java.util.GregorianCalendar;

/**
 * Class to aggregate 2 independent entity:
 * 1) GregorianCalendar value
 * 2) boolean flag is this GregorianCalendar based on RTC value
 */
public class InteractiveClock {
    private final boolean mIsValidRtcReply;
    private final GregorianCalendar mCalendar;

    public InteractiveClock(GregorianCalendar calendar, boolean issValidRtcReply) {
        mCalendar = calendar;
        mIsValidRtcReply = issValidRtcReply;
    }

    public GregorianCalendar getCurrentTime() {
        return mCalendar;
    }

    public boolean isIsValidRtcReply() {
        return mIsValidRtcReply;
    }
}
