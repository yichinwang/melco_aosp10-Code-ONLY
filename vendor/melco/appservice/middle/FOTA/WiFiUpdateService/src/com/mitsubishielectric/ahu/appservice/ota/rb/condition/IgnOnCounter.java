/*
 * COPYRIGHT (C) 2018, 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.condition;
import com.mitsubishielectric.ahu.appservice.ota.common.persist.*;

import android.annotation.NonNull;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IgnitionStateHandler_0x85_0x80;
import com.mitsubishielectric.ahu.appservice.ota.rb.cpucom.IIgnitionStateListener;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;

/**
 * Counts total number of IGN ON events happened
 */
public class IgnOnCounter extends PersistentCounter {
    private static final String IGNON_COUNTER_KEY = "ignon_count";
    private static final int IGNON_INITIAL_VALUE = 0;
    // Max IGN_ON events number if new update availability already confirmed
    private static final int UPDATE_AWARE_MAX_IGNON_VALUE = 60;
    // Max IGN_ON events number if new update availability was not confirmed
    private static final int UPDATE_NOT_AWARE_MAX_IGNON_VALUE = 360;

    public final IgnitionStateListener mIgnitionStateListener;
    private final IgnitionStateHandler_0x85_0x80 mIgnitionStateHandler0x850x80;

    public IgnOnCounter(@NonNull PersistentStore persistentStore) {
            super(persistentStore, IGNON_COUNTER_KEY, IGNON_INITIAL_VALUE);
            mIgnitionStateListener = new IgnitionStateListener();
            mIgnitionStateHandler0x850x80 = new IgnitionStateHandler_0x85_0x80(mIgnitionStateListener);
        };

    /**
     * Return <code>true</code> if max allowed IGN_ON events reached
     *
     * @param updateAVailable <code>true</code> if new update is available on server
     */
    public boolean isMaxIgnOnEventsReached(boolean updateAvailable) {
        int counter = getCount();
        boolean conditionMet = false;

        if (updateAvailable) {
            conditionMet = counter > UPDATE_AWARE_MAX_IGNON_VALUE
                || !MelcoPL.getConditionCheck();
        } else {
            conditionMet = counter > UPDATE_NOT_AWARE_MAX_IGNON_VALUE
                || !MelcoPL.getConditionCheck();
        }
        OtaLog.d(OtaWifiRBUpdateLog.LogID.CC_CHECK_IGNITION_COUNTER,
               counter,
               "update is" + (updateAvailable ? " " : " not ") + "available on server. Condition is" +
               (conditionMet ? " " : " not ") + "reached");
        return conditionMet;
    }

    public class IgnitionStateListener implements IIgnitionStateListener {
        public void onIgnition(final int state) {
            if (state == IIgnitionStateListener.IGNITION_ON_ENG_ON) {
                addCount();
            }
        }
    }
}