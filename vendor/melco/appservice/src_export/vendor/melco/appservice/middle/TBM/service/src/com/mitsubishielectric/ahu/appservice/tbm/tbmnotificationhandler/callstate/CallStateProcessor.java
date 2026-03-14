/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.isminteraction.IsmACallStatusHelper;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva.IIvaStatusProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.CSP_CONTAINS_THIS_LISTENER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_CSP_CHANGE_ECALL_STATUS;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Call state notifications processor implementation. It's responsibility is to provide internal
 * subscription for changes in call state notifications from V-Cpu
 */
public final class CallStateProcessor implements ICallStateProcessor, IIvaStatusProcessor {

    private final List<ICallStateProcessorListener> mListenerList = new ArrayList<>();
    private final EArchitectureType mArchitectureType;
    private ECallStatus mCallStatePrevious = ECallStatus.STATE_CALL_SNA;
    private ECallType mCallTypePrevious = ECallType.TYPE_CALL_SNA;
    private ECallType mIvaCallType = ECallType.TYPE_CALL_SNA;
    private ECallType mCachedAssistCall = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCachedAssistStatus = ECallStatus.STATE_CALL_SNA;

    public CallStateProcessor(EArchitectureType architectureType) {
        mArchitectureType = architectureType;
    }

    @Override
    public synchronized void onCallState(ECallType callType, ECallStatus callState) {
        if (mArchitectureType != EArchitectureType.PNET
                && isAssistCallActive()
                && isECallDialing(callType, callState)) {
            MLog.i(TBM_FUNCTION_ID, TBM_CSP_CHANGE_ECALL_STATUS);
            callState = ECallStatus.STATE_CALL_CALL_UPGRADE;
        }
        if (callType != mCallTypePrevious || callState != mCallStatePrevious) {
            if (callType == ECallType.TYPE_CALL_NO_CALL) {
                mCachedAssistCall = ECallType.TYPE_CALL_SNA;
                mCachedAssistStatus = ECallStatus.STATE_CALL_SNA;
            }
            if (callType.isAssistCall()) {
                if (callState != ECallStatus.STATE_CALL_IDLE) {
                    mCachedAssistCall = callType;
                    mCachedAssistStatus = callState;
                } else {
                    mCachedAssistCall = ECallType.TYPE_CALL_SNA;
                    mCachedAssistStatus = ECallStatus.STATE_CALL_SNA;
                }
            }
            if (isIvaCallStatusActive(mIvaCallType)
                    && callType == ECallType.TYPE_CALL_NO_CALL) {
                mCallTypePrevious = ECallType.TYPE_CALL_IVA;
            } else {
                mCallTypePrevious = callType;
            }
            mCallStatePrevious = callState;
            notifyListeners(mCallTypePrevious, mCallStatePrevious);
        }
    }

    @Override
    public synchronized void onIvaStatusChanged(ECallType callType) {
        if (isIvaCallStatusActive(callType)) {
            if (callType != mIvaCallType && mCallTypePrevious != ECallType.TYPE_CALL_ECALL) {
                mIvaCallType = callType;
                onCallState(mIvaCallType, mCallStatePrevious);
            }
        } else {
            if (callType != mIvaCallType) {
                mIvaCallType = ECallType.TYPE_CALL_NO_CALL;
                if (isIvaCallStatusActive(mCallTypePrevious)) {
                    onCallState(mIvaCallType, mCallStatePrevious);
                }
            }
        }
    }

    /**
     * Subscribe to get notified when call state or call type changes
     * @param listener callback to be subscribed to notifications
     */
    public void subscribe(ICallStateProcessorListener listener) {
        Objects.requireNonNull(listener, "TBM.CallStateProcessor: callback provided in" +
                " subscription method is null");
        if (!mListenerList.contains(listener)) {
            mListenerList.add(listener);
            listener.onCallStateChanged(mCallTypePrevious, mCallStatePrevious);
        } else {
            MLog.w(TBM_FUNCTION_ID, CSP_CONTAINS_THIS_LISTENER);
        }
    }

    private boolean isIvaCallStatusActive(ECallType callType) {
        return callType == ECallType.TYPE_CALL_IVA;
    }

    private boolean isAssistCallActive() {
        boolean status;
        if (mCachedAssistCall.isAssistCall()) {
            status = mCachedAssistStatus != ECallStatus.STATE_CALL_IDLE
                    && mCachedAssistStatus != ECallStatus.STATE_CALL_SNA;
        } else {
            status = isIvaCallStatusActive(mIvaCallType);
        }
        return status;
    }

    private boolean isECallDialing(ECallType callType, ECallStatus callStatus) {
        return isEmergencyCall(callType) && callStatus == ECallStatus.STATE_CALL_DIALING;
    }

    private boolean isEmergencyCall(ECallType callType) {
        return callType == ECallType.TYPE_CALL_ECALL || callType == ECallType.TYPE_CALL_ACNCALL;
    }

    private void notifyListeners(ECallType callType, ECallStatus callStatus) {
        for (ICallStateProcessorListener listener : mListenerList) {
            listener.onCallStateChanged(callType, callStatus);
        }
    }
}
