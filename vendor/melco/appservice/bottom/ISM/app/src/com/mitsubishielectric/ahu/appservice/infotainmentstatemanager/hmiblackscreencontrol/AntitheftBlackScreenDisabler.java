/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATBSD_ANTITHEFT_STATUS_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ATBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.antitheft.processor.IAntitheftUserProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on Antitheft state (black screen
 * hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature status (the
 * reasons for Black screen activation)
 */
public final class AntitheftBlackScreenDisabler
        implements IBlackScreenHideCondition, IAntitheftUserProcessorListener {
    private IBlackScreenHideNotificationListener mBlackScreenHideNotificationListener;
    private boolean mAntitheftState;
    private final Object mLock = new Object();

    public AntitheftBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mBlackScreenHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "AntitheftBlackScreenDisabler. IBlackScreenHideNotificationListener is null.");
    }

    @Override
    public void onAntitheftUserOnStateChanged(boolean antitheftState, boolean userState) {
        if (mAntitheftState != antitheftState) {
            MLog.i(
                    ISM_FUNCTION_ID,
                    ATBSD_ANTITHEFT_STATUS_CHANGED,
                    Boolean.toString(antitheftState));
            synchronized (mLock) {
                mAntitheftState = antitheftState;
            }
            mBlackScreenHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public boolean isBlackScreenDisabled(boolean userOff, boolean screenOff, boolean abnormal) {
        boolean isDisabled;
        synchronized (mLock) {
            isDisabled = (!screenOff && !abnormal && mAntitheftState);
        }
        if (isDisabled) {
            MLog.i(ISM_FUNCTION_ID, ATBSD_BLACK_SCREEN_DISABLED);
        }
        return isDisabled;
    }
}
