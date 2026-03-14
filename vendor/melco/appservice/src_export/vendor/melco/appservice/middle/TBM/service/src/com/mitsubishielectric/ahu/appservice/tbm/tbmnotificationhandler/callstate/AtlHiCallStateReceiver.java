/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.callstate;

import com.mitsubishielectric.ahu.appservice.tbm.ECallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.AbstractAtlHiReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHCSR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameters call type and call state into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiCallStateReceiver extends AbstractAtlHiReceiver {
    private static final int CALL_STS_POSITION = 1;
    private static final int CALL_TYPE_POSITION = 2;
    private final ICpuCommandValidator mValidator;
    private final ICallStateProcessor mListener;

    public AtlHiCallStateReceiver(ICallStateProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlMiCallStateReceiver " +
                "ICallStateProcessor argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlMiCallStateReceiver " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            ECallStatus callState = callStateFromBinary(command.data[CALL_STS_POSITION]);
            ECallType callType = callTypeFromBinary(command.data[CALL_TYPE_POSITION]);
            mListener.onCallState(callType, callState);
        } else {
            //TODO: log error
            MLog.w(TBM_FUNCTION_ID, AHCSR_INVALID_COMMAND);
        }
    }

}
