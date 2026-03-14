/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.abnormalstatus.processor;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASPSN_ABNORMAL_REASON_NO_POPUP_INITIATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ASPSN_ABNORMAL_REASON_NO_POPUP_TERMINATE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ABNORMAL_STATUS_ON;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EAbnormalStatusReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EDisplayTempPopupStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.hmiblackscreencontrol.IAbnormalDisplayStatusListener;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.popupcontrol.subscription.IAbnormalStatusPopupProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * AbnormalStatusPopupControl class serves for notifying Statusbar HMI the necessity to show/cancel
 * Popup for corresponding EAbnormalStatusReason
 */
public final class AbnormalStatusPopupControl
        implements IAbnormalStatusNotificationProcessorListener {

    private final IAbnormalDisplayStatusListener mHmiBlackScreenController;
    private final IAbnormalStatusPopupProcessor mPopupStatusProcessor;
    private boolean mIsDisplayOff;

    public AbnormalStatusPopupControl(
            IAbnormalDisplayStatusListener hmiBlackScreenController,
            IAbnormalStatusPopupProcessor popupStatusProcessor) {
        Objects.requireNonNull(hmiBlackScreenController, "BlackScreenController is NULL.");
        Objects.requireNonNull(popupStatusProcessor, "PopupStatusProcessor is NULL.");

        mHmiBlackScreenController = hmiBlackScreenController;
        mPopupStatusProcessor = popupStatusProcessor;
    }

    @Override
    public void onAbnormalStatusChanged(boolean status, EAbnormalStatusReason reason) {
        if (ABNORMAL_STATUS_ON == status) {
            initiateAbnormalStatus(reason);
        } else {
            terminateAbnormalStatus(reason);
        }
    }

    private void initiateAbnormalStatus(EAbnormalStatusReason reason) {
        switch (reason) {
            case DisplayTemperature1:
                mPopupStatusProcessor.displayAbnormalTempPopupStatusChanged(
                        EDisplayTempPopupStatus.SHOW);
                cancelBlackScreen();
                break;
            case DisplayTemperature2:
                mHmiBlackScreenController.onAbnormalDisplayStatusChanged(true);
                mIsDisplayOff = true;
                break;
            default:
                MLog.i(ISM_FUNCTION_ID, ASPSN_ABNORMAL_REASON_NO_POPUP_INITIATE, reason.toString());
        }
    }

    private void terminateAbnormalStatus(EAbnormalStatusReason reason) {
        switch (reason) {
            case DisplayTemperature1:
                mPopupStatusProcessor.displayAbnormalTempPopupStatusChanged(
                        EDisplayTempPopupStatus.HIDE);
                cancelBlackScreen();
                break;
            default:
                MLog.i(
                        ISM_FUNCTION_ID,
                        ASPSN_ABNORMAL_REASON_NO_POPUP_TERMINATE,
                        reason.toString());
        }
    }

    private void cancelBlackScreen() {
        if (mIsDisplayOff) {
            mHmiBlackScreenController.onAbnormalDisplayStatusChanged(false);
            mIsDisplayOff = false;
        }
    }
}
