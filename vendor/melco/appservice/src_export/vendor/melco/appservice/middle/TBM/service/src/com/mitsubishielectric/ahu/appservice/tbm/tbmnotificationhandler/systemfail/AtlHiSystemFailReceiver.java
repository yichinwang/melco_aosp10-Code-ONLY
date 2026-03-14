/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.systemfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHSYSFR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command system fail parameters into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiSystemFailReceiver implements ICpuNotificationReceiver {
    private static final int HI_SYSTEM_FAIL_POSITION = 29;
    private final ICpuCommandValidator mValidator;
    private final ISystemFailProcessor mListener;

    public AtlHiSystemFailReceiver(ISystemFailProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM.AtlHiSystemFailReceiver " +
                "ISystemFailProcessor argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiSystemFailReceiver " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EFailStatus eFailStatus = failStatusFromBinary(command.data[HI_SYSTEM_FAIL_POSITION]);
            mListener.onSystemFail(eFailStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHSYSFR_INVALID_COMMAND);
        }
    }

    private EFailStatus failStatusFromBinary(byte in) {
        EFailStatus eFailStatus;
        switch (in) {
            case 0x0:
                eFailStatus = EFailStatus.FAIL_STATUS_NOT_PRESENT;
                break;
            case 0x1:
                eFailStatus = EFailStatus.FAIL_STATUS_PRESENT;
                break;
            case -1:
            default:
                eFailStatus = EFailStatus.DEFAULT;
                break;
        }
        return eFailStatus;
    }
}
