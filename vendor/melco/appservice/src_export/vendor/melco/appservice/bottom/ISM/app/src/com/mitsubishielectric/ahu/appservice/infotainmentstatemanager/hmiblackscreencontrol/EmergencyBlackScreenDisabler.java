/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EBSD_EMERGENCY_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on Emergency state (black screen
 * hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature status (the
 * reasons for Black screen activation)
 */
public final class EmergencyBlackScreenDisabler
        implements IBlackScreenHideCondition, IEmergencyStateListener {
    private IBlackScreenHideNotificationListener mBlackScreenHideNotificationListener;
    private boolean mEmergencyState;
    private final Object mLock = new Object();

    public EmergencyBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mBlackScreenHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "EmergencyBlackScreenDisabler. IBlackScreenHideNotificationListener is null.");
    }

    @Override
    public void onEmergencyStateChanged(boolean emergencyState) {
        if (mEmergencyState != emergencyState) {
            synchronized (mLock) {
                MLog.i(
                        ISM_FUNCTION_ID,
                        EBSD_EMERGENCY_STATE_CHANGED,
                        Boolean.toString(emergencyState));
                mEmergencyState = emergencyState;
            }
            mBlackScreenHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public boolean isBlackScreenDisabled(boolean userOff, boolean screenOff, boolean abnormal) {
        boolean isDisabled;
        synchronized (mLock) {
            isDisabled = (!abnormal && mEmergencyState);
        }
        if (isDisabled) {
            MLog.i(ISM_FUNCTION_ID, EBSD_BLACK_SCREEN_DISABLED);
        }
        return isDisabled;
    }
}
