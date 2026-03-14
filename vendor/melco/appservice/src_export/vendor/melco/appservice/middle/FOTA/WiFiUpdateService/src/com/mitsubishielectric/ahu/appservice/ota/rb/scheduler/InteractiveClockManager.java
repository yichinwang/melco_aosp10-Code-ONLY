/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.OutsideRTCListener;

import java.nio.ByteBuffer;
import java.util.GregorianCalendar;

/**
 * Class for resolving current time. Depend on V-CPU reply about current RTC.
 * Time going to be used for schedule update calculation tasks as follows:
 * 1) RTC return correct time (State PLAUSIBLE or NEW) RTC time used
 * 2) Otherwise current Android time will be used.
 */
public class InteractiveClockManager {
    private final OutsideRTCListener mRtcListener;

    public InteractiveClockManager(OutsideRTCListener rtcListener) {
        mRtcListener = rtcListener;
    }

    public InteractiveClock getCurrentTime(GregorianCalendar defaultCalendar) {
        InteractiveClock interactiveClock;
        byte[] rtcData = mRtcListener.getCurrentRTCTime().data;
        if (rtcData[OutsideRTCListener.STATE_POSITION] == OutsideRTCListener.STATE_PLAUSIBLE
                || rtcData[OutsideRTCListener.STATE_POSITION] == OutsideRTCListener.STATE_NEW) {
            interactiveClock = new InteractiveClock(convertRtcDate(rtcData), true);
        } else {
            interactiveClock = new InteractiveClock(defaultCalendar, false);
        }
        return interactiveClock;
    }

    public static GregorianCalendar convertRtcDate(byte[] data) {
        GregorianCalendar calendar = (GregorianCalendar) GregorianCalendar.getInstance();
        byte[] yearBytes = {data[0], data[1]};
        int year = (int) ByteBuffer.wrap(yearBytes).getShort();
        int month = data[2]-1;
        int day = data[3];
        int hour = data[4];
        int minute = data[5];
        calendar.set(year, month, day, hour, minute);
        return calendar;
    }
}
