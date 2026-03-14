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

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHISR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * Implementation of AtlHiIvaStatusReceiver for AltHi architecture.
 * Command is: TBM_FD_1.IVA
 *
 * Cmd = 40h SubCMD = 89h (please refer to TBM_FD_1 message)
 * Data bit number is 1 (if start counting from 1)
 */
public final class AtlHiIvaStatusReceiver implements ICpuNotificationReceiver {
    private final static int IVA_NOT_CONNECTED = 0;
    private final static int IVA_CONNECTED = 1;
    private final static int IVA_CONNECTION_ONGOING = 2;
    private final static int IVA_CONNECTION_FAILED = 3;
    private final static int IVA_CMD_POSITION = 0;

    private final IIvaStatusProcessor mListener;
    private final ICpuCommandValidator mValidator;

    public AtlHiIvaStatusReceiver(IIvaStatusProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlHiIvaStatusReceiver " +
                                           "IIvaStatusProcessor argument can't be null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiIvaStatusReceiver " +
                                            "ICpuCommandValidator argument can't be null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            final int bitValue = command.data[IVA_CMD_POSITION];
            switch (bitValue) {
                case IVA_NOT_CONNECTED:
                case IVA_CONNECTION_FAILED:
                    mListener.onIvaStatusChanged(ECallType.TYPE_CALL_NO_CALL);
                    break;
                case IVA_CONNECTED:
                case IVA_CONNECTION_ONGOING:
                    mListener.onIvaStatusChanged(ECallType.TYPE_CALL_IVA);
                    break;
                default:
                    break;
            }
        } else {
            MLog.w(TBM_FUNCTION_ID, AHISR_INVALID_COMMAND);
        }
    }
}
