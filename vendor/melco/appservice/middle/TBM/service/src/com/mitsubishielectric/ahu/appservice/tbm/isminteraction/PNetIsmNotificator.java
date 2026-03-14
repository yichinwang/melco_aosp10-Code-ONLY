/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMN_ACALL_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ISMN_ECALL_NOTIFICATION;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class PNetIsmNotificator implements ICallStateProcessorListener {

    private final IIsmCallNotification mIsmCallNotification;
    private final NoCallHandler mNoCallHandler;
    private EECallStatus mTentativeECallStatus = EECallStatus.OFF;
    private EACallStatus mTentativeACallStatus = EACallStatus.OFF;
    private boolean mActualECallEnded;
    private boolean mActualACallEnded;

    public PNetIsmNotificator(IIsmCallNotification callNotification, NoCallHandler noCallHandler) {
        mIsmCallNotification = callNotification;
        mNoCallHandler = noCallHandler;
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        mActualECallEnded = false;
        mActualACallEnded = false;
        switch (callType) {
            case TYPE_CALL_ECALL:
            case TYPE_CALL_ACNCALL:
                processECall(callstate);
                break;
            case TYPE_CALL_IVA:
                // Fail-safe: Avoid all possible collisions with IVA-Call placing.
                // fall-through
                if (mTentativeECallStatus == EECallStatus.PRIVATE_ON) {
                    notifyECall(EECallStatus.OFF);
                    mActualECallEnded = false;
                }
            case TYPE_CALL_ASSIST:
            case TYPE_CALL_ASSIST_1:
            case TYPE_CALL_ASSIST_2:
            case TYPE_CALL_ASSIST_3:
            case TYPE_CALL_ASSIST_4:
                processAssistCall(callstate);
                break;
            case TYPE_CALL_NO_CALL:
                processNoCall(callstate);
                break;
            default:
                break;
        }
        if (mActualECallEnded || mActualACallEnded) {
            mNoCallHandler.resetCallRequest();
        }
    }

    private void processECall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_CALL_NOT_AVAILABLE:
            case STATE_CALL_DIALING:
            case STATE_CALL_ATTEMPT_FAIL:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_CALL_FAIL:
            case STATE_CALL_CALL_ENDED:
            case STATE_CALL_CALLBACK_WAIT:
            case STATE_CALL_INCOMING_CALL:
            case STATE_CALL_LOADING:
            case STATE_CALL_MENU:
            case STATE_CALL_CALL_UPGRADE:
                notifyECall(EECallStatus.PRIVATE_ON);
                break;
            case STATE_CALL_IDLE:
            case STATE_CALL_SNA:
                notifyECall(EECallStatus.OFF);
                break;
            default:
                break;
        }
    }

    private void processAssistCall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_CALL_NOT_AVAILABLE:
            case STATE_CALL_DIALING:
            case STATE_CALL_ATTEMPT_FAIL:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_CALL_FAIL:
            case STATE_CALL_CALL_ENDED:
            case STATE_CALL_CALLBACK_WAIT:
            case STATE_CALL_INCOMING_CALL:
            case STATE_CALL_LOADING:
            case STATE_CALL_MENU:
            case STATE_CALL_CALL_UPGRADE:
                notifyACall(EACallStatus.ON);
                break;
            case STATE_CALL_IDLE:
            case STATE_CALL_SNA:
                notifyACall(EACallStatus.OFF);
                break;
            default:
                break;
        }
    }

    private void processNoCall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_IDLE:
            case STATE_CALL_SNA:
                notifyECall(EECallStatus.OFF);
                notifyACall(EACallStatus.OFF);
                break;
            case STATE_CALL_MENU:
                notifyACall(EACallStatus.ON);
                break;
            default:
                break;
        }
    }

    private void notifyECall(EECallStatus callState) {
        MLog.i(TBM_FUNCTION_ID, ISMN_ECALL_NOTIFICATION, callState.name());
        mIsmCallNotification.eCallStateChanged(callState);
        mActualECallEnded = mTentativeECallStatus == EECallStatus.PRIVATE_ON
                && callState == EECallStatus.OFF;
        mTentativeECallStatus = callState;
    }

    private void notifyACall(EACallStatus callState) {
        MLog.i(TBM_FUNCTION_ID, ISMN_ACALL_NOTIFICATION, callState.name());
        mIsmCallNotification.aCallStateChanged(callState);
        mActualACallEnded = mTentativeACallStatus == EACallStatus.ON
                && callState == EACallStatus.OFF;
        mTentativeACallStatus = callState;
    }
}
