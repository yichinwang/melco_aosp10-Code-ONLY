/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.soscallstate;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMSCR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

import com.mitsubishielectric.ahu.appservice.tbm.SOSCallStatus;
import com.mitsubishielectric.ahu.appservice.tbm.SOSCallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

/**
 * This class is intended to handle SosCallType notifications from V-CPU
 */
public final class AtlMiSosCallStateReceiver implements ICpuNotificationReceiver {

    private static final int SOS_CALL_STATUS_POSITION = 11;
    private static final int SOS_CALL_TYPE_POSITION = 12;
    private final ISosCallStateProcessor mListener;
    private final ICpuCommandValidator mValidator;

    public AtlMiSosCallStateReceiver(ISosCallStateProcessor listener,
                                    ICpuCommandValidator validator) {
        mListener = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            mListener.onSosCallState(
                    SOSCallType.fromInt(command.data[SOS_CALL_TYPE_POSITION]),
                    SOSCallStatus.fromInt(command.data[SOS_CALL_STATUS_POSITION]));
        } else {
            MLog.w(TBM_FUNCTION_ID, AMSCR_INVALID_COMMAND);
        }
    }
}
