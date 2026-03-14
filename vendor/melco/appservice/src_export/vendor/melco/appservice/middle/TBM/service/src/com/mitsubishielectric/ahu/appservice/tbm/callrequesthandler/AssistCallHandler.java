/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ACH_CANCEL_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ACH_ILLEGAL_CALL_REQUEST;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ACH_START_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ACH_TERM_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import android.os.ConditionVariable;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Timer;
import java.util.TimerTask;

public final class AssistCallHandler implements IAssistCallHandler, ICallStateProcessorListener {

    private static final long MAX_START_ASSIST_CALL_DELAY_MS = 500;

    private final Map<ECallType, ECallRequest> mCallRequestMap = new HashMap<>();
    private final IAssistCallMaker mAssistCallMaker;
    private final IAssistCallStarter mAssistCallStarter;
    private final IAssistCallCanceller mAssistCallCanceller;
    private final IAssistCallTerminator mAssistCallTerminator;
    private final IACallEnableControl mACallEnableControl;
    private final EArchitectureType mArchitectureType;
    private final ConditionVariable mStartAssistCallAllowed = new ConditionVariable(true);

    private ECallRequest mCallRequest = ECallRequest.CALL_REQUEST_NO_CALL;
    private ECallType mCallType = ECallType.TYPE_CALL_SNA;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;

    public AssistCallHandler(IAssistCallMaker assistCallMaker,
                             IAssistCallStarter assistCallStarter,
                             IAssistCallCanceller assistCallCanceller,
                             IAssistCallTerminator assistCallTerminator,
                             IACallEnableControl aCallEnableControl,
                             EArchitectureType architectureType) {
        mAssistCallMaker = Objects.requireNonNull(assistCallMaker, "AssistCallHandler. "
                + "IAssistCallMaker is null");
        mAssistCallStarter = Objects.requireNonNull(assistCallStarter, "AssistCallHandler. "
                + "IAssistCallStarter is null");
        mAssistCallCanceller = Objects.requireNonNull(assistCallCanceller, "AssistCallHandler. "
                + "IAssistCallCanceller is null");
        mAssistCallTerminator = Objects.requireNonNull(assistCallTerminator, "AssistCallHandler. "
                + "IAssistCallTerminator is null");
        mACallEnableControl = Objects.requireNonNull(aCallEnableControl, "AssistCallHandler. "
                + "IACallEnableControl is null");
        mArchitectureType = architectureType;
        mCallRequestMap.put(ECallType.TYPE_CALL_ASSIST, ECallRequest.CALL_REQUEST_B_CALL);
        mCallRequestMap.put(ECallType.TYPE_CALL_ASSIST_1, ECallRequest.CALL_REQUEST_B1_CALL);
        mCallRequestMap.put(ECallType.TYPE_CALL_ASSIST_2, ECallRequest.CALL_REQUEST_B2_CALL);
        mCallRequestMap.put(ECallType.TYPE_CALL_ASSIST_3, ECallRequest.CALL_REQUEST_B3_CALL);
        if (isPNet()) {
            mCallRequestMap.put(ECallType.TYPE_CALL_ASSIST_4, ECallRequest.CALL_REQUEST_B4_CALL);
        }
    }

    @Override
    public synchronized boolean makeAssistCall(ECallType callType) {
        if (!mACallEnableControl.isACallEnabled()) {
            return false;
        }

        if (!mCallRequestMap.containsKey(callType)) {
            MLog.w(TBM_FUNCTION_ID, ACH_ILLEGAL_CALL_REQUEST, callType.toString());
            return false;
        }
        mCallRequest = mCallRequestMap.get(callType);
        boolean result = mAssistCallMaker.makeAssistCall(mCallRequest);
        if (isPNet()) {
            startPNetCallRequestTimer();
        }
        return result;
    }

    @Override
    public synchronized boolean startAssistCall() {
        if (!mACallEnableControl.isACallEnabled()) {
            MLog.w(TBM_FUNCTION_ID, ACH_START_CALL_ERROR);
            return false;
        }

        if (isPNet()) {
            waitForPNetCallRequestTimer();
        }
        return mAssistCallStarter.startAssistCall(mCallRequest);
    }

    @Override
    public synchronized boolean cancelAssistCall() {
        if (!mACallEnableControl.isACallEnabled()) {
            MLog.w(TBM_FUNCTION_ID, ACH_CANCEL_CALL_ERROR);
            return false;
        }

        return mAssistCallCanceller.cancelAssistCall(getAssistCancellationRequest());
    }

    @Override
    public synchronized boolean terminateAssistCall() {
        if (!mACallEnableControl.isACallEnabled()) {
            return false;
        }

        if (mCallRequest != ECallRequest.CALL_REQUEST_NO_CALL) {
            return mAssistCallTerminator.terminateAssistCall(mCallRequest);
        }
        MLog.w(TBM_FUNCTION_ID, ACH_TERM_CALL_ERROR);
        return false;
    }

    @Override
    public synchronized void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        mCallType = callType;
        mCallStatus = callstate;
        if (mCallRequestMap.containsKey(callType)) {
            handleAssistCallStatus(callType, callstate);
        }
        if (callType == ECallType.TYPE_CALL_NO_CALL && callstate == ECallStatus.STATE_CALL_IDLE) {
            mCallRequest = ECallRequest.CALL_REQUEST_NO_CALL;
        }
    }

    private void handleAssistCallStatus(ECallType callType, ECallStatus callStatus) {
        switch (callStatus) {
            case STATE_CALL_LOADING:    // fallthrough
            case STATE_CALL_MENU:
            case STATE_CALL_DIALING:
            case STATE_CALL_INCOMING_CALL:
                mCallRequest = mCallRequestMap.get(callType);
                break;
            default:
                break;
        }
    }

    private ECallRequest getAssistCancellationRequest() {
        ECallRequest callRequest = mCallRequest;
        if (mCallType == ECallType.TYPE_CALL_NO_CALL) {
            if (mCallStatus == ECallStatus.STATE_CALL_IDLE
                    || mCallStatus == ECallStatus.STATE_CALL_MENU) {
                callRequest = ECallRequest.CALL_REQUEST_B_CALL;
            }
        }
        return callRequest;
    }

    private boolean isPNet() {
        return mArchitectureType == EArchitectureType.PNET;
    }

    private void startPNetCallRequestTimer() {
        mStartAssistCallAllowed.close();
        TimerTask timerTask = new TimerTask() {
            @Override
            public void run() {
                mStartAssistCallAllowed.open();
            }
        };
        Timer timer = new Timer();
        timer.schedule(timerTask, MAX_START_ASSIST_CALL_DELAY_MS);
    }

    private void waitForPNetCallRequestTimer() {
        mStartAssistCallAllowed.block(MAX_START_ASSIST_CALL_DELAY_MS);
        mStartAssistCallAllowed.open();
    }
}
