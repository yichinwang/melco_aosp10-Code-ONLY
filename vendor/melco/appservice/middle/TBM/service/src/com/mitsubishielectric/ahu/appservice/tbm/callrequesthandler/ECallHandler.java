/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.callrequesthandler;

import com.mitsubishielectric.ahu.appservice.tbm.hmiinteraction.PhoneIconSwitcher;
import com.mitsubishielectric.ahu.appservice.tbm.timercontroller.ICallActionTimerStartTrigger;
import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECH_CANCEL_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECH_TERM_CALL_ERROR;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class ECallHandler implements IECallHandler, ICallStateProcessorListener {
    private final boolean mEnabled;
    private final IECallMaker mECallMaker;
    private final IECallCanceller mECallCanceller;
    private final IECallTerminator mECallTerminator;
    private final ICallActionTimerStartTrigger mTimerController;
    private final PhoneIconSwitcher mPhoneIconSwitcher;
    private boolean mIsCallInitialized;
    private ECallStatus mCallStatus = ECallStatus.STATE_CALL_SNA;

    public ECallHandler(IECallMaker eCallMaker,
                        IECallCanceller eCallCanceller, IECallTerminator eCallTerminator,
                        ICallActionTimerStartTrigger timerController, boolean enabled,
            PhoneIconSwitcher phoneIconSwitcher) {
        mEnabled = enabled;
        mTimerController = Objects.requireNonNull(timerController,
                                                  "TimerController can't be null");

        mECallMaker = Objects.requireNonNull(eCallMaker, "ECallMaker can't be null");
        mECallCanceller = Objects.requireNonNull(eCallCanceller, "ECallCanceller can't be null");
        mECallTerminator = Objects.requireNonNull(eCallTerminator, "ECallTerminator can't be null");
        mPhoneIconSwitcher = phoneIconSwitcher;
    }

    @Override
    public synchronized boolean makeECall() {
        boolean result = mEnabled && mECallMaker.makeECall();
        if (result) {
            mPhoneIconSwitcher.switchToSosIconByRequest();
            mTimerController.onCallActionMake();
        }
        return result;
    }

    @Override
    public synchronized boolean cancelECall() {
        if (!mEnabled) {
            MLog.w(TBM_FUNCTION_ID, ECH_CANCEL_CALL_ERROR);
            return false;
        }

        final boolean isCallCancelPossible = (mCallStatus == ECallStatus.STATE_CALL_LOADING
                || mCallStatus == ECallStatus.STATE_CALL_DIALING);
        if (!isCallCancelPossible) {
            MLog.w(TBM_FUNCTION_ID, ECH_CANCEL_CALL_ERROR);
            return false;
        }

        final boolean result = mECallCanceller.cancelECall();
        if (result) {
            mTimerController.onCallActionCancel();
        }
        return result;
    }

    @Override
    public synchronized boolean terminateECall() {
        if (!mEnabled) {
            return false;
        }

        if (!mIsCallInitialized) {
            MLog.w(TBM_FUNCTION_ID, ECH_TERM_CALL_ERROR);
            return false;
        }

        final boolean result = mECallTerminator.terminateECall();
        if (result) {
            mPhoneIconSwitcher.switchToDefaultIconByRequest();
            mTimerController.onCallActionTerminate();
        }
        return result;
    }

    @Override
    public synchronized void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (isEmergencyCall(callType)) {
            mCallStatus = callstate;
            switch (callstate) {
                case STATE_CALL_IDLE:
                    mIsCallInitialized = false;
                    break;
                case STATE_CALL_LOADING:    // fallthrough
                case STATE_CALL_DIALING:
                case STATE_CALL_INCOMING_CALL:
                    mIsCallInitialized = true;
                    break;
                default:
                    break;
            }
        }
        if (callType == ECallType.TYPE_CALL_NO_CALL && callstate == ECallStatus.STATE_CALL_IDLE) {
            mIsCallInitialized = false;
        }
    }

    private boolean isEmergencyCall(ECallType callType) {
        return callType == ECallType.TYPE_CALL_ECALL || callType == ECallType.TYPE_CALL_ACNCALL;
    }
}
