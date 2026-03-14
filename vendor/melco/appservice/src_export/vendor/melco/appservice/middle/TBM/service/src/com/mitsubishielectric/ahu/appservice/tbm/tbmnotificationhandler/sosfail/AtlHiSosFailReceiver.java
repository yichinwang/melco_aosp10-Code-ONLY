/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.sosfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHSFR_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameter SOS fail status into TBM
 * Service's internal format. This class is for Atlantis High CAN architecture.
 */
public final class AtlHiSosFailReceiver implements ICpuNotificationReceiver {
    private static final int SOS_FAIL_STS_POSITION = 28;
    private final ICpuCommandValidator mValidator;
    private final ISosFailProcessor mListener;

    public AtlHiSosFailReceiver(ISosFailProcessor listener, ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM. AtlHiSosFailReceiver. " +
                "ISosFailProcessor argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM. AtlHiSosFailReceiver. " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EFailStatus status = statusFromBinary(command.data[SOS_FAIL_STS_POSITION]);
            mListener.onSosFail(status);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHSFR_INVALID_COMMAND);
        }
    }

    private EFailStatus statusFromBinary(byte in) {
        EFailStatus status;
        switch (in) {
            case 0x0:
                status = EFailStatus.FAIL_STATUS_NOT_PRESENT;
                break;
            case 0x1:
                status = EFailStatus.FAIL_STATUS_PRESENT;
                break;
            case -1:
            default:
                status = EFailStatus.DEFAULT;
                break;
        }
        return status;
    }
}
