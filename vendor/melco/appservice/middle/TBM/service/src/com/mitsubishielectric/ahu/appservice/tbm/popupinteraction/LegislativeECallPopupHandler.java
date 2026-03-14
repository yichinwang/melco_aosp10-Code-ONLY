/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.popupinteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.HFP_CALL_STATE_CHANGED;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.popupinteraction.InternalPopupNames.ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START;

import android.telephony.PhoneStateListener;
import android.telephony.TelephonyManager;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public class LegislativeECallPopupHandler extends PhoneStateListener implements
        ISosCallStateProcessorListener,
        ICallStateProcessorListener {

    private final ITbmPopupManager mTbmPopupManager;
    private int mHfpCallState;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;
    private SOSCallType mSosCallType = SOSCallType.TYPE_SOSCALL_SNA;

    public LegislativeECallPopupHandler(int initialHfpState, ITbmPopupManager tbmPopupManager) {
        mHfpCallState = initialHfpState;
        mTbmPopupManager = tbmPopupManager;
    }

    @Override
    public void onCallStateChanged(int state, String incomingNumber) {
        MLog.i(TBM_FUNCTION_ID, HFP_CALL_STATE_CHANGED, state);
        mHfpCallState = state;
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callStatus) {
        mCallType = callType;
        mCallStatus = callStatus;
    }

    @Override
    public void onSosCallStateChanged(SOSCallType type, SOSCallStatus status) {
        mSosCallType = type;
        triggerLegislativeECallPopupIfNeeded();
    }

    private void triggerLegislativeECallPopupIfNeeded() {
        if (isLegislativeECallTypeActive() && isAssistCallTypeActive()) {
            boolean popupRequired = false;
            switch (mCallStatus) {
                case STATE_CALL_DIALING:
                case STATE_CALL_CALL_ESTABLISHED:
                    popupRequired = true;
                    break;
                case STATE_CALL_LOADING:
                    popupRequired = !isHfpCallOngoing();
                    break;
                default:
                    break;
            }
            if (popupRequired) {
                mTbmPopupManager.show(ASSIST_ENDED_UPON_LEGISLATIVE_SOS_START);
            }
        }
    }

    private boolean isLegislativeECallTypeActive() {
        return mSosCallType == SOSCallType.TYPE_SOSCALL_MANUAL_SOS_CALL
                || mSosCallType == SOSCallType.TYPE_SOSCALL_AUTOMATIC_SOS_CALL
                || mSosCallType == SOSCallType.TYPE_SOSCALL_CALLBACK_SOS_CALL;
    }

    private boolean isAssistCallTypeActive() {
        return mCallType.isAssistCall() || mCallType == ECallType.TYPE_CALL_IVA;
    }

    private boolean isHfpCallOngoing() {
        return mHfpCallState != TelephonyManager.CALL_STATE_IDLE;
    }
}
