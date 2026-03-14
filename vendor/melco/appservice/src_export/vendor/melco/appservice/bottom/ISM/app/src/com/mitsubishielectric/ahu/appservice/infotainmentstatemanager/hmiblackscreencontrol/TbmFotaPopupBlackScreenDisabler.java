/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPBSD_BLACK_SCREEN_DISABLED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPBSD_SYSTEM_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.TFPBSD_TBM_FOTA_POPUP_STATUS_CHANGED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ETbmFotaPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.processor.ISystemStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.tbmfotapopup.processor.ITbmFotaPopupStatusProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class judges whether BlackScreen should be hidden depending on TBM FOTA popup status (black
 * screen hiding condition) and current userOff, screenOff and AbnormalDisplayTemperature status
 * (the reasons for Black screen activation)
 */
public final class TbmFotaPopupBlackScreenDisabler
        implements ITbmFotaPopupStatusProcessorListener,
                IBlackScreenHideCondition,
                ISystemStateProcessorListener {
    private ETbmFotaPopupStatus mTbmFotaPopupStatus = ETbmFotaPopupStatus.HIDE;
    private IBlackScreenHideNotificationListener mBlackScreenHideNotificationListener;
    private boolean mSystemStateIdle;
    private final Object mLock = new Object();

    public TbmFotaPopupBlackScreenDisabler(IBlackScreenHideNotificationListener listener) {
        mBlackScreenHideNotificationListener =
                Objects.requireNonNull(
                        listener,
                        "ISM. "
                                + "TbmFotaPopupBlackScreenDisabler. IBlackScreenHideNotificationListener is null.");
    }

    @Override
    public void onTbmFotaPopupStatusNotification(ETbmFotaPopupStatus status) {
        if (status != mTbmFotaPopupStatus) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, TFPBSD_TBM_FOTA_POPUP_STATUS_CHANGED, status.toString());
                mTbmFotaPopupStatus = status;
            }
            mBlackScreenHideNotificationListener.onBlackScreenHidingConditionChanged();
        }
    }

    @Override
    public void onStateChanged(ESystemState systemState) {
        boolean systemStateIdle = (systemState == ESystemState.IDLE);
        if (mSystemStateIdle != systemStateIdle) {
            synchronized (mLock) {
                MLog.i(ISM_FUNCTION_ID, TFPBSD_SYSTEM_STATE_CHANGED, systemState.toString());
                mSystemStateIdle = systemStateIdle;
            }
        }
    }

    @Override
    public boolean isBlackScreenDisabled(boolean userOff, boolean screenOff, boolean abnormal) {
        boolean isDisabled;
        synchronized (mLock) {
            isDisabled =
                    (!screenOff
                            && !abnormal
                            && mSystemStateIdle
                            && mTbmFotaPopupStatus == ETbmFotaPopupStatus.SHOW);
        }
        if (isDisabled) {
            MLog.i(ISM_FUNCTION_ID, TFPBSD_BLACK_SCREEN_DISABLED);
        }
        return isDisabled;
    }
}
