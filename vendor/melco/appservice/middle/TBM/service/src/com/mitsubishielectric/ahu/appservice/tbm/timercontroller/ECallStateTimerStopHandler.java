/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessorListener;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECST_STOP_TIMER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class cancels timers when E-Call status changes
 */
public final class ECallStateTimerStopHandler implements ICallStateProcessorListener {
    private final ITimerCancelTrigger mTimerController;

    public ECallStateTimerStopHandler(ITimerCancelTrigger timerController) {
        mTimerController = Objects.requireNonNull(timerController, "TBM. " +
                "ECallStateTimerStopHandler. TimerController is null");
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (callType == ECallType.TYPE_CALL_ECALL) {
            switch (callstate) {
                case STATE_CALL_LOADING:
                    mTimerController.onCallStatusLoading();
                    MLog.i(TBM_FUNCTION_ID, ECST_STOP_TIMER, callstate.toString());
                    break;
                case STATE_CALL_DIALING:
                    mTimerController.onCallStatusDialing();
                    MLog.i(TBM_FUNCTION_ID, ECST_STOP_TIMER, callstate.toString());
                    break;
                case STATE_CALL_CALL_ENDED:
                    mTimerController.onCallStatusEnded();
                    MLog.i(TBM_FUNCTION_ID, ECST_STOP_TIMER, callstate.toString());
                    break;
                case STATE_CALL_CALL_ESTABLISHED:
                    mTimerController.onCallStatusEstablished();
                    MLog.i(TBM_FUNCTION_ID, ECST_STOP_TIMER, callstate.toString());
                    break;
                case STATE_CALL_IDLE:
                    mTimerController.onCallStatusIdle();
                    MLog.i(TBM_FUNCTION_ID, ECST_STOP_TIMER, callstate.toString());
                    break;
                default:
                    break;
            }
        }
    }
}
