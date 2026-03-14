/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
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
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler.NoCallHandler;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate.ISosCallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

/**
 * This class purpose is to perform ISM ECall/ACall notification logic
 */
public final class IsmNotificator implements ICallStateProcessorListener,
        ISosCallStateProcessorListener {

    private final IIsmCallNotification mCallNotification;
    private final NoCallHandler mNoCallHandler;
    private EECallStatus mTentativeECallStatus = EECallStatus.OFF;
    private EACallStatus mTentativeACallStatus = EACallStatus.OFF;
    private boolean mTransitionFromLegislativeToOff;
    private boolean mActualECallEnded;
    private boolean mActualACallEnded;

    public IsmNotificator(IIsmCallNotification callNotification, NoCallHandler noCallHandler) {
        mCallNotification = Objects.requireNonNull(callNotification,
                "TBM.IsmNotificator: IIsmCallNotification parameter is null");
        mNoCallHandler = noCallHandler;
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        mTransitionFromLegislativeToOff = false;
        mActualECallEnded = false;
        mActualACallEnded = false;
        switch (callType) {
            case TYPE_CALL_IVA:
                // Fail-safe: Avoid all possible collisions with IVA-Call placing
                // fall-through
                if (mTentativeECallStatus == EECallStatus.PRIVATE_ON) {
                    notifyECall(EECallStatus.OFF);
                    mActualECallEnded = false;
                }
            case TYPE_CALL_ASSIST:
            case TYPE_CALL_ASSIST_1:
            case TYPE_CALL_ASSIST_2:
            case TYPE_CALL_ASSIST_3:
                processACall(callstate);
                break;
            case TYPE_CALL_ECALL:
            case TYPE_CALL_ACNCALL:
                processECall(callstate);
                break;
            case TYPE_CALL_NO_CALL:
                processNoCall(callstate);
                break;
            default:
                break;
        }
        if (!mTransitionFromLegislativeToOff) {
            if (mActualECallEnded || mActualACallEnded) {
                mNoCallHandler.resetCallRequest();
            }
        }
    }

    @Override
    public void onSosCallStateChanged(SOSCallType type, SOSCallStatus status) {
        mTransitionFromLegislativeToOff = false;
        mActualECallEnded = false;
        switch (type) {
            case TYPE_SOSCALL_INITIALIZATION:
            case TYPE_SOSCALL_NO_ACTIVE_SOS_CALL:
            case TYPE_SOSCALL_CALLBACK_WAIT:
            case TYPE_SOSCALL_SNA:
                if (isActiveLegislativeCallNotified()) {
                    notifyECall(EECallStatus.OFF);
                }
                break;
            case TYPE_SOSCALL_MANUAL_SOS_CALL:
            case TYPE_SOSCALL_AUTOMATIC_SOS_CALL:
            case TYPE_SOSCALL_CALLBACK_SOS_CALL:
                notifyECall(EECallStatus.LEGISLATIVE_ON);
                break;
            default:
                break;
        }
    }

    private void processACall(ECallStatus callState) {
        switch (callState) {
            case STATE_CALL_IDLE:
                notifyACall(EACallStatus.OFF);
                break;
            case STATE_CALL_CALL_NOT_AVAILABLE:
            case STATE_CALL_CALL_FAIL:
            case STATE_CALL_DIALING:
            case STATE_CALL_ATTEMPT_FAIL:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_CALL_ENDED:
            case STATE_CALL_CALLBACK_WAIT:
            case STATE_CALL_INCOMING_CALL:
            case STATE_CALL_LOADING:
            case STATE_CALL_MENU:
            case STATE_CALL_AUTO_BCALL_LOADING:
                notifyACall(EACallStatus.ON);
                break;
            default:
                break;
        }
    }

    private void processECall(ECallStatus callState) {
        switch (callState) {
            case STATE_CALL_IDLE:
                notifyECall(EECallStatus.OFF);
                break;
            case STATE_CALL_CALL_NOT_AVAILABLE:
            case STATE_CALL_CALL_FAIL:
            case STATE_CALL_DIALING:
            case STATE_CALL_ATTEMPT_FAIL:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_CALL_ENDED:
            case STATE_CALL_CALLBACK_WAIT:
            case STATE_CALL_INCOMING_CALL:
            case STATE_CALL_LOADING:
            case STATE_CALL_MENU:
            case STATE_CALL_AUTO_BCALL_LOADING:
                notifyECall(EECallStatus.PRIVATE_ON);
                break;
            default:
                break;
        }
    }

    private void processNoCall(ECallStatus callState) {
        switch (callState) {
            case STATE_CALL_IDLE:
                notifyACall(EACallStatus.OFF);
                if (!isActiveLegislativeCallNotified()) {
                    notifyECall(EECallStatus.OFF);
                }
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
        mCallNotification.eCallStateChanged(callState);
        mTransitionFromLegislativeToOff = isActiveLegislativeCallNotified()
                && callState == EECallStatus.OFF;
        mActualECallEnded = mTentativeECallStatus == EECallStatus.PRIVATE_ON
                && callState == EECallStatus.OFF;
        mTentativeECallStatus = callState;
    }

    private void notifyACall(EACallStatus callState) {
        MLog.i(TBM_FUNCTION_ID, ISMN_ACALL_NOTIFICATION, callState.name());
        mCallNotification.aCallStateChanged(callState);
        mActualACallEnded = mTentativeACallStatus == EACallStatus.ON
                && callState == EACallStatus.OFF;
        mTentativeACallStatus = callState;
    }

    private boolean isActiveLegislativeCallNotified() {
        return mTentativeECallStatus == EECallStatus.LEGISLATIVE_ON;
    }
}
