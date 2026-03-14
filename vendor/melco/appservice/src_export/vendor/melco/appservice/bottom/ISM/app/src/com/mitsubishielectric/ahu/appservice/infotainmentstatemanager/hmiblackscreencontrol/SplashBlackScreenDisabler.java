/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SBSD_SPLASH_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.SBSD_SYSTEM_STATE_CHANGED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on startup animation status
 * (black screen hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature
 * status (the reasons for Black screen activation)
 */
public class SplashBlackScreenDisabler extends HmiEventListenerStub
        implements IBlackScreenHideCondition,
                ISplashBlackScreenDisabler,
                ISystemStateProcessorListener {
    private static final List<ESystemState> USER_ON_SYSTEM_STATES =
            new ArrayList<>(
                    Arrays.asList(ESystemState.FULL, ESystemState.BENCH, ESystemState.TIMED));
    private IBlackScreenHideNotificationListener mHideNotificationListener;
    private boolean mSplashState;
    private boolean mSystemStateIdle;

    public SplashBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "SplashBlackScreenDisabler. IBlackScreenHideNotificationListener is null");
    }

    @Override
    public synchronized void onStateChanged(ESystemState systemState) {
        boolean systemStateIdle = (systemState == ESystemState.IDLE);
        if (mSystemStateIdle != systemStateIdle) {
            MLog.i(ISM_FUNCTION_ID, SBSD_SYSTEM_STATE_CHANGED, systemState.toString());
            mSystemStateIdle = systemStateIdle;
            if (mSplashState) {
                notifyBlackScreenConditionIfUserOffState(systemState);
            }
        }
    }

    private void notifyBlackScreenConditionIfUserOffState(ESystemState systemState) {
        boolean userOnState = USER_ON_SYSTEM_STATES.contains(systemState);
        if (!userOnState) {
            mHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public void splashScreenStatusChanged(boolean isSplashActive) {
        MLog.i(ISM_FUNCTION_ID, SBSD_SPLASH_STATUS_CHANGED, Boolean.toString(isSplashActive));
        mSplashState = isSplashActive;
        if (mSplashState) {
            mHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public synchronized boolean isBlackScreenDisabled(
            boolean userOff, boolean screenOff, boolean abnormal) {
        boolean disabled = (!screenOff && !abnormal && mSplashState && mSystemStateIdle);
        if (disabled) {
            MLog.i(ISM_FUNCTION_ID, SBSD_BLACK_SCREEN_DISABLED);
        }
        return disabled;
    }
}
