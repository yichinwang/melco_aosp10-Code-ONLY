/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EMarketArea;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning.IProvisioningProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail.ISosFailProcessorListener;

import java.util.Timer;
import java.util.TimerTask;

public class CallStatePopupProcessor implements ISosFailProcessorListener,
        IProvisioningProcessorListener, ICallStateProcessorListener {

    private static final long PROVISIONING_UPDATE_DELAY_MS = 150L;

    private final ITbmPopupManager mTbmPopupManager;
    private final EMarketArea mMarketArea;

    private int mCurrentPopupSequenceId = TbmPopupConstants.INVALID_SEQUENCE_ID;
    private boolean mProvisioningStatus = false;
    private ECallType mCallType = ECallType.TYPE_CALL_NO_CALL;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_CALL_NOT_AVAILABLE;
    private EFailStatus mFailStatus = EFailStatus.DEFAULT;
    private InternalPopupNames mCurrentPopup;

    public CallStatePopupProcessor(ITbmPopupManager popupManager, EMarketArea marketArea) {
        mTbmPopupManager = popupManager;
        mMarketArea = marketArea;
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (!isAssistCallEndOnECallUpgrade(callType, callstate)) {
            mCallType = callType;
            mCallStatus = callstate;
            processCurrentState();
        }
    }

    @Override
    public void onProvisioningChanged(boolean provisioningStatus, ECallType callType) {
        mProvisioningStatus = provisioningStatus;
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                processCurrentState();
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, PROVISIONING_UPDATE_DELAY_MS);
    }

    @Override
    public void onSosFailChanged(EFailStatus failStatus) {
        mFailStatus = failStatus;
        processCurrentState();
    }

    private synchronized void processCurrentState() {
        CallStateMask stateMask = new CallStateMask(mCallType, mCallStatus,
                mProvisioningStatus, mFailStatus);
        InternalPopupNames popupName = CallStateStorage.getPopupNameByState(stateMask);
        if (mCurrentPopupSequenceId != TbmPopupConstants.INVALID_SEQUENCE_ID
                && popupName != mCurrentPopup) {
            mTbmPopupManager.remove(mCurrentPopupSequenceId, false);
            mCurrentPopupSequenceId = TbmPopupConstants.INVALID_SEQUENCE_ID;
            mCurrentPopup = null;
        }
        if (popupName != null && popupName != mCurrentPopup) {
            boolean marketFilter;
            if (popupName == InternalPopupNames.SOS_CALL_IN_PROGRESS_NATIONAL) {
                popupName = modifyPopup(popupName);
                marketFilter = popupName == InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE;
            } else {
                marketFilter = true;
            }
            if (marketFilter) {
                if (popupName != InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE) {
                    popupName.setIntentData(getCurrentCallAppPackageName());
                }
                mCurrentPopupSequenceId = mTbmPopupManager.show(popupName);
                if (mCurrentPopupSequenceId != TbmPopupConstants.INVALID_SEQUENCE_ID) {
                    mCurrentPopup = popupName;
                }
            }
        }
    }

    private InternalPopupNames modifyPopup(InternalPopupNames popupName) {
        InternalPopupNames result = popupName;
        if (mMarketArea == EMarketArea.EMEA) {
            if (mCallStatus == ECallStatus.STATE_CALL_DIALING
                    || mCallStatus == ECallStatus.STATE_CALL_LOADING
                    || mCallStatus == ECallStatus.STATE_CALL_INCOMING_CALL
                    || mCallStatus == ECallStatus.STATE_CALL_CALL_UPGRADE) {
                result = InternalPopupNames.SOS_CALL_FEATURE_NOT_AVAILABLE;
            }
        }
        return result;
    }

    private String getCurrentCallAppPackageName() {
        String result = "";
        switch (mCallType) {
            case TYPE_CALL_ECALL:
            case TYPE_CALL_ACNCALL:
                result = TbmPopupConstants.SOS_CALL_APP_PACKAGE_NAME;
                break;
            case TYPE_CALL_IVA:
                result = TbmPopupConstants.IVA_CALL_APP_PACKAGE_NAME;
                break;
            case TYPE_CALL_ASSIST:
            case TYPE_CALL_ASSIST_1:
            case TYPE_CALL_ASSIST_2:
            case TYPE_CALL_ASSIST_3:
            case TYPE_CALL_ASSIST_4:
                result = TbmPopupConstants.ASSIST_CALL_APP_PACKAGE_NAME;
                break;
            default:
                break;
        }
        return result;
    }

    private boolean isAssistCallEndOnECallUpgrade(ECallType callType, ECallStatus callStatus) {
        boolean isAssistCallEnd = (callType.isAssistCall() || callType == ECallType.TYPE_CALL_IVA)
                && callStatus == ECallStatus.STATE_CALL_IDLE;
        boolean isECallUpgrade = isEmergencyCall()
                && mCallStatus == ECallStatus.STATE_CALL_CALL_UPGRADE;
        return isAssistCallEnd && isECallUpgrade;
    }

    private boolean isEmergencyCall() {
        return mCallType == ECallType.TYPE_CALL_ECALL || mCallType == ECallType.TYPE_CALL_ACNCALL;
    }
}
