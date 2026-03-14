/*
 * COPYRIGHT (C) 2018, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.*;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

import java.util.concurrent.TimeUnit;

/**
 * Counts days number since counter initialization for TBM free hardware
 */
public class TBMFreeDaysCounter extends PersistentClock {
    private static final String DAYS_COUNTER_KEY = "days_counter_key";
    // Max days events number if new update availability already confirmed
    private static final int UPDATE_AWARE_MAX_DAYS_VALUE = 30;
    // Max days events number if new update availability was not confirmed
    private static final int UPDATE_NOT_AWARE_MAX_DAYS_VALUE = 180;

    public TBMFreeDaysCounter(@NonNull PersistentStore persistentStore) {
        super(persistentStore, DAYS_COUNTER_KEY, 0, TimeUnit.DAYS);
    }

    @Override
    public boolean isTimePassed() {
        throw new java.lang.IllegalArgumentException("Call to the parent's isTimePassed() is must not be called for TBMFreeDaysCounter child class");
    }

     public boolean isTimePassed(boolean updateAvailable) {
         long counter = isClockStarted();
         boolean conditionMet = false;
         if (updateAvailable) {
             conditionMet = counter > UPDATE_AWARE_MAX_DAYS_VALUE
                 || !MelcoPL.getConditionCheck();
         } else {
             conditionMet = counter > UPDATE_NOT_AWARE_MAX_DAYS_VALUE
                 || !MelcoPL.getConditionCheck();
         }
         OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_CHECK_DAYS_COUNTER,
                 "DAYS counter value is requested " + String.valueOf(counter) + ", update is" + (updateAvailable ? " " : " not ") +
                 "available on server. Condition is" + (conditionMet ? " " : " not ") + "reached");
         return conditionMet;
     }
}