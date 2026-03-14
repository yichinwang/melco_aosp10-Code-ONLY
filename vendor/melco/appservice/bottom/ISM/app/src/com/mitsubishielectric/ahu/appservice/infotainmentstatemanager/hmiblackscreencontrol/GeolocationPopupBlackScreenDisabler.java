/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GPBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GPBSD_GEOLOCATION_POPUP_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.GPBSD_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EGeolocationPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.geolocationpopup.IGeolocationPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on geolocation popup status
 * (black screen hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature
 * status (the reasons for Black screen activation)
 */
public final class GeolocationPopupBlackScreenDisabler
        implements IBlackScreenHideCondition,
                IGeolocationPopupStatusProcessorListener,
                ISystemStateProcessorListener {
    private static final List<ESystemState> USER_ON_SYSTEM_STATES =
            new ArrayList<>(
                    Arrays.asList(ESystemState.FULL, ESystemState.BENCH, ESystemState.TIMED));
    private IBlackScreenHideNotificationListener mHideNotificationListener;
    private EGeolocationPopupStatus mGeolocationPopupStatus = EGeolocationPopupStatus.HIDE;
    private boolean mSystemStateIdle;
    private final Object mLock = new Object();

    public GeolocationPopupBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "GeolocationPopupBlackScreenDisabler. IBlackScreenHideNotificationListener is null");
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        boolean systemStateIdle = (systemState == ESystemState.IDLE);
        if (mSystemStateIdle != systemStateIdle) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, GPBSD_SYSTEM_STATE_CHANGED, systemState.toString());
                mSystemStateIdle = systemStateIdle;
            }
        }
        if (mGeolocationPopupStatus == EGeolocationPopupStatus.SHOW) {
            notifyBlackScreenConditionIfUserOffState(systemState);
        }
    }

    private void notifyBlackScreenConditionIfUserOffState(ESystemState systemState) {
        boolean userOnState = USER_ON_SYSTEM_STATES.contains(systemState);
        if (!userOnState) {
            mHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public void onGeolocationPopupStatusChanged(EGeolocationPopupStatus status) {
        if (mGeolocationPopupStatus != status) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, GPBSD_GEOLOCATION_POPUP_STATUS_CHANGED, status.toString());
                mGeolocationPopupStatus = status;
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
                            && mGeolocationPopupStatus == EGeolocationPopupStatus.SHOW);
        }
        if (disabled) {
            MLog.i(ISM_FUNCTION_ID, GPBSD_BLACK_SCREEN_DISABLED);
        }
        return disabled;
    }
}
