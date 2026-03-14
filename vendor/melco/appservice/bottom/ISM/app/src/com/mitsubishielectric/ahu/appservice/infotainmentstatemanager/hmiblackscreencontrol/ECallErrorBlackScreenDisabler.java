/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EEBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EEBSD_ECALL_ERROR_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.EEBSD_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.processor.IECallErrorStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on E-Call Error status (black
 * screen hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature status
 * (the reasons for Black screen activation)
 */
public final class ECallErrorBlackScreenDisabler
        implements IBlackScreenHideCondition,
                IECallErrorStatusProcessorListener,
                ISystemStateProcessorListener {
    private IBlackScreenHideNotificationListener mHideNotificationListener;
    private EECallErrorStatus mECallErrorStatus = EECallErrorStatus.OFF;
    private boolean mSystemStateIdle;
    private final Object mLock = new Object();

    public ECallErrorBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "ECallErrorBlackScreenDisabler. IBlackScreenHideNotificationListener is null");
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        boolean systemStateIdle =
                (systemState == ESystemState.IDLE || systemState == ESystemState.STANDBY);
        if (mSystemStateIdle != systemStateIdle) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, EEBSD_SYSTEM_STATE_CHANGED, systemState.toString());
                mSystemStateIdle = systemStateIdle;
            }
        }
    }

    @Override
    public void onECallErrorStatusChanged(EECallErrorStatus status) {
        if (mECallErrorStatus != status) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, EEBSD_ECALL_ERROR_STATUS_CHANGED, status.toString());
                mECallErrorStatus = status;
            }
            mHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public boolean isBlackScreenDisabled(boolean userOff, boolean screenOff, boolean abnormal) {
        boolean disabled;
        synchronized (mLock) {
            disabled =
                    (!screenOff
                            && !abnormal
                            && mSystemStateIdle
                            && mECallErrorStatus == EECallErrorStatus.ON);
        }
        if (disabled) {
            MLog.i(ISM_FUNCTION_ID, EEBSD_BLACK_SCREEN_DISABLED);
        }
        return disabled;
    }
}
