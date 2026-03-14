/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.timercontroller;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate.ICallStateProcessor;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.SSA_SEND_SNA;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

public final class SendSnaAction implements Runnable {

    private final ICallStateProcessor mCallStateProcessor;

    public SendSnaAction(ICallStateProcessor processor) {
        mCallStateProcessor = Objects.requireNonNull(processor, "CallStateProcessor is null");
    }

    @Override
    public void run() {
        MLog.i(TBM_FUNCTION_ID, SSA_SEND_SNA);
        mCallStateProcessor.onCallState(ECallType.TYPE_CALL_ECALL, ECallStatus.STATE_CALL_SNA);
    }
}
