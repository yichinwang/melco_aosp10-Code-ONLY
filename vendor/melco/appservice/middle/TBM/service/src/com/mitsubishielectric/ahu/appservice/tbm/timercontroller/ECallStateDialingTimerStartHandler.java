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

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.ECSDT_START_TIMER;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class starts timer when E-Call status changes to Dialing
 */
public final class ECallStateDialingTimerStartHandler implements ICallStateProcessorListener {
    private final ICommonAppEnablerTimerStartTrigger mTimerController;

    public ECallStateDialingTimerStartHandler(ICommonAppEnablerTimerStartTrigger timerController) {
        mTimerController = Objects.requireNonNull(timerController, "TBM. " +
                "ECallStateDialingTimerStartHandler. TimerController is null");
    }

    @Override
    public void onCallStateChanged(ECallType callType, ECallStatus callstate) {
        if (callType == ECallType.TYPE_CALL_ECALL && callstate == ECallStatus.STATE_CALL_DIALING) {
            MLog.i(TBM_FUNCTION_ID, ECSDT_START_TIMER);
            mTimerController.onCallActionDialing();
        }
    }
}
