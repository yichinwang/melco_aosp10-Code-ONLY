/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.hwkeyeventhandler;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_ECSPL_ON_FW_RESRART;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * CallStateProcessorListener class used for interception keystrokes for ECall/ACall/IVACall
 * time (when received form TBM box V-CPU command CallType and corresponding CallSts).
 */
final class CallStateProcessorListener implements ICallStateProcessorListener {

    private final IExtInputKeyInterceptor mExtInputKeyInterceptor;
    private AtomicBoolean mIsSubscribed = new AtomicBoolean(false);

    public CallStateProcessorListener(IExtInputKeyInterceptor keyInterceptor) {
        mExtInputKeyInterceptor = Objects.requireNonNull(keyInterceptor,
                "TBM.CallStateProcessorListener: IECallStateInputKeyInterceptor is NULL.");
    }

    /**
     * This method is called when call status (either calltype or callstate) is changed.
     * @param callType type of a call
     * @param callstate state of a call
     */
    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (isEmergencyCall(callType) || isAssistCall(callType)) {
            handleActiveCall(callstate);
        }
        if (callType == ECallType.TYPE_CALL_NO_CALL && callstate == ECallStatus.STATE_CALL_IDLE) {
            if (mIsSubscribed.get()) {
                mExtInputKeyInterceptor.keyInterceptionOff();
                mIsSubscribed.set(false);
            }
        }
    }

    public void resubscribeToExtInpKey() {
        MLog.i(TBM_FUNCTION_ID, TBM_ECSPL_ON_FW_RESRART);
        if (mIsSubscribed.get()) {
            mExtInputKeyInterceptor.keyInterceptionOn();
        }
    }

    private void handleActiveCall(ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_LOADING:
            case STATE_CALL_DIALING:
            case STATE_CALL_CALL_ESTABLISHED:
            case STATE_CALL_CALL_UPGRADE:
            case STATE_CALL_INCOMING_CALL:
                if (!mIsSubscribed.get()) {
                    mExtInputKeyInterceptor.keyInterceptionOn();
                    mIsSubscribed.set(true);
                }
                break;
            default:
                break;
        }
    }

    private boolean isAssistCall(ECallType callType) {
        return callType.isAssistCall() || callType == ECallType.TYPE_CALL_IVA;
    }

    private boolean isEmergencyCall(ECallType callType) {
        return callType == ECallType.TYPE_CALL_ECALL || callType == ECallType.TYPE_CALL_ACNCALL;
    }
}
