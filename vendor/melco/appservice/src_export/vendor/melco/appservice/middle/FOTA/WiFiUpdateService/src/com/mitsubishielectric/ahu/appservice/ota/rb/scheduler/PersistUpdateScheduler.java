/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.scheduler;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.PersistentStore;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;

import java.text.SimpleDateFormat;
import java.util.GregorianCalendar;

/**
 * PersistUpdateScheduler persistent schedule helper class.
 */
public class PersistUpdateScheduler {
    private static final String SCHEDULE_UPDATE_KEY = "schedule_update_date";
    private static final String SAVED_TIME_BASED_ON_RTC_KEY = "is_saved_time_based_on_rtc";
    private static final long ACCEPTABLE_DIFF_MSEC = 129_600_000L; // 36 hours
    private final PersistentStore mPersistentStore;
    private final UpdateScheduler mUpdateScheduler;
    private final InteractiveClockManager mInteractiveClockManager;
    private long mScheduledTimeDiff;
    private GregorianCalendar mLastTimeResolved;

    public PersistUpdateScheduler(PersistentStore persistentStore,InteractiveClockManager interactiveClockManager,
                                  UpdateScheduler updatescheduler) {
        mPersistentStore = persistentStore;
        mInteractiveClockManager = interactiveClockManager;
        mUpdateScheduler = updatescheduler;
    }

    public void scheduleUpdate(InteractiveClock interactiveClock) {
        GregorianCalendar calendar = interactiveClock.getCurrentTime();

        if (interactiveClock.isIsValidRtcReply()) {
            // Save time based on RTC reply + time diff(HMI reply - current android time)
            calendar.setTimeInMillis(calendar.getTimeInMillis() + mScheduledTimeDiff);
            mPersistentStore.writeBoolean(SAVED_TIME_BASED_ON_RTC_KEY, true);
            OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                    "scheduleUpdate: Based on RTC reply: " + MelcoPL.convertToString(calendar));
            mUpdateScheduler.scheduleUpdate(calendar);
        } else {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                    "scheduleUpdate: Based on HMI reply: " + MelcoPL.convertToString(calendar));
            mUpdateScheduler.scheduleUpdate(calendar);
        }
        mPersistentStore.writeLong(SCHEDULE_UPDATE_KEY, calendar.getTimeInMillis());
    }

    public boolean isTimePassed() {
        boolean result;
        GregorianCalendar currentTime = (GregorianCalendar)GregorianCalendar.getInstance();

        mLastTimeResolved = currentTime;
        if (mPersistentStore.readBoolean(SAVED_TIME_BASED_ON_RTC_KEY, false)) {
            InteractiveClock interactiveClock = mInteractiveClockManager.getCurrentTime(currentTime);
            mLastTimeResolved = interactiveClock.getCurrentTime();
            result = (mLastTimeResolved.getTimeInMillis() > getScheduledTimeInMilliseconds());
            if (interactiveClock.isIsValidRtcReply()) {
                OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                        "isTimePassed: Based on RTC time: " + result);
            } else {
                OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                        "isTimePassed: Based on Android time: " + result);
            }
        } else {
            result = (currentTime.getTimeInMillis() > getScheduledTimeInMilliseconds());
            OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                    "isTimePassed: Based on Android time: " + result);
        }

        CommonLog.d(LibOtaCommonLog.LogID.PC_IS_TIME_PASSED, String.valueOf(result));

        return result;
    }

    public boolean isSavedTimeNotAcceptable() {
        // Return true if diff between saved time and current over 36 hours(not acceptable)
        boolean isNotAcceptable;
        // Diff between current time and saved scheduled time.
        // To prevent multiple call to V-CPU to resolve RTC time used mLastTimeResolved value
        // which going to be set before isSavedTimeNotAcceptable() call in isTimePassed()
        long scheduleUpdateDiff = (getScheduledTimeInMilliseconds() - mLastTimeResolved.getTimeInMillis());

        isNotAcceptable = Math.abs(scheduleUpdateDiff) > ACCEPTABLE_DIFF_MSEC;
        OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                "isSavedTimeNotAcceptable: scheduled update diff: " + scheduleUpdateDiff);
        OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER,
                "isSavedTimeNotAcceptable: " + isNotAcceptable);
        return isNotAcceptable;
    }

    public GregorianCalendar readTime() {
        GregorianCalendar calendar = (GregorianCalendar) GregorianCalendar.getInstance();
        calendar.setTimeInMillis(getScheduledTimeInMilliseconds());
        OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER, "Saved scheduled time: " + MelcoPL.convertToString(calendar));

        return calendar;
    }

    public void reset() {
        mPersistentStore.remove(SCHEDULE_UPDATE_KEY);
    }

    public void setScheduledDiff(GregorianCalendar calendar) {
        GregorianCalendar currentTime = (GregorianCalendar) GregorianCalendar.getInstance();
        OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER, "Current Android time: " + MelcoPL.convertToString(currentTime));

        mScheduledTimeDiff = calendar.getTimeInMillis() - currentTime.getTimeInMillis();
        OtaLog.w(OtaWifiRBUpdateLog.LogID.PERSISTENT_SCHEDULER, "Scheduled diff: " + mScheduledTimeDiff);
    }

    private long getScheduledTimeInMilliseconds() {
        return mPersistentStore.readLong(SCHEDULE_UPDATE_KEY, 0);
    }
}
