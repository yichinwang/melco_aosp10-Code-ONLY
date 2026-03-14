/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ltestatus;

import com.mitsubishielectric.ahu.appservice.tbm.ELTEStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class is responsible for convert CPU command to TBM Service internal format.
 * This class is for Atlantis High CAN architecture.
 */
public final class AtlHiLteStatusReceiver implements ICpuNotificationReceiver {

    private final int LTE_STATUS_INDEX = 22 - 1;  // Index in document starts form 1

    private final ILteStatusProcessor mProcessor;
    private final ICpuCommandValidator mValidator;

    public AtlHiLteStatusReceiver(ILteStatusProcessor processor, ICpuCommandValidator validator) {
        mProcessor = Objects.requireNonNull(processor, "TBM.AtlHiLteStatusReceiver: " +
                "ILteStatusProcessor argument is null");

        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiLteStatusReceiver: " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            ELTEStatus status = lteStatusFromBinary(command.data);

            mProcessor.onLteStatus(status);
        }
    }

    private ELTEStatus lteStatusFromBinary(byte[] data) {
        switch (data[LTE_STATUS_INDEX]) {
            case 0x00:
                return ELTEStatus.STATE_LTE_NONE;
            case 0x01:
                return ELTEStatus.STATE_LTE_2G;
            case 0x02:
                return ELTEStatus.STATE_LTE_3G;
            case 0x03:
                return ELTEStatus.STATE_LTE_4G;
            case 0x04:
                return ELTEStatus.STATE_LTE_E;
            case 0x05:
                return ELTEStatus.STATE_LTE_H_PLUS;
            case 0x06:
            default:
                return ELTEStatus.STATE_LTE_UNKNOWN;
        }
    }
}
