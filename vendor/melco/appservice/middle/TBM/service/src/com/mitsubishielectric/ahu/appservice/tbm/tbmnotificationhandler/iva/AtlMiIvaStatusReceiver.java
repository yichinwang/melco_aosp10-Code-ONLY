/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.iva;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMISR_IGNORED_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMISR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Implementation of AtlMiIvaStatusReceiver for AltMi architecture.
 * Command is: STATUS_TBM.IVA
 *
 * Cmd = 40h SubCMD = 81h (please refer to STATUS_TBM message)
 * Data bit number is 6 (if start counting from 1)
 */
public final class AtlMiIvaStatusReceiver implements ICpuNotificationReceiver {
    private final static int IVA_NO_CALL = 0;
    private final static int IVA_CALL = 1;
    private final static int IVA_REVERSER = 2;
    private final static int IVA_SNA = 3;
    private final static int IVA_CMD_POSITION = 5;

    private final IIvaStatusProcessor mListener;
    private final ICpuCommandValidator mValidator;

    public AtlMiIvaStatusReceiver(IIvaStatusProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlMiIvaStatusReceiver " +
                                           "IIvaStatusProcessor argument can't be null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlMiIvaStatusReceiver " +
                                            "ICpuCommandValidator argument can't be null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            final int bitValue = command.data[IVA_CMD_POSITION];

            switch (bitValue) {
                case IVA_NO_CALL:
                    mListener.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
                    break;
                case IVA_CALL:
                    mListener.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
                    break;
                case IVA_SNA:
                    mListener.onIvaStatusChanged(ECallType.TYPE_CALL_SNA);
                    break;
                case IVA_REVERSER:
                    MLog.i(TBM_FUNCTION_ID, AMISR_IGNORED_COMMAND);
                    break;
                default:
                    break;
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, AMISR_INVALID_COMMAND);
        }
    }
}
