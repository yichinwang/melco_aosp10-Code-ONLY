/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RSBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.RSBSD_SPLASH_STATUS_CHANGED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmievent.HmiEventListenerStub;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on startup animation status
 * (black screen hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature
 * status (the reasons for Black screen activation)
 */
public class ResumeSplashBlackScreenDisabler extends HmiEventListenerStub
        implements IBlackScreenHideCondition, IResumeSplashBlackScreenDisabler {
    private IBlackScreenHideNotificationListener mHideNotificationListener;
    private boolean mSplashState;

    public ResumeSplashBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "ResumeSplashBlackScreenDisabler. IBlackScreenHideNotificationListener is null");
    }

    @Override
    public void splashScreenStatusChanged(boolean isSplashActive) {
        MLog.i(ISM_FUNCTION_ID, RSBSD_SPLASH_STATUS_CHANGED, Boolean.toString(isSplashActive));
        mSplashState = isSplashActive;
        if (mSplashState) {
            mHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public synchronized boolean isBlackScreenDisabled(
            boolean userOff, boolean screenOff, boolean abnormal) {
        boolean disabled = (!screenOff && !abnormal && mSplashState);
        if (disabled) {
            MLog.i(ISM_FUNCTION_ID, RSBSD_BLACK_SCREEN_DISABLED);
        }
        return disabled;
    }
}
