/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.bubfail;

import com.mitsubishielectric.ahu.appservice.tbm.EBUBFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class is responsible for convert CPU command to TBM Service internal format.
 * This class is for Atlantis High CAN architecture.
 */
public final class AtlHiBubFailReceiver implements ICpuNotificationReceiver {

    private final int BUB_FAIL_STATUS_INDEX = 0; // 1 - 1. Index in document starts form 1

    private final IBubFailProcessor mProcessor;
    private final ICpuCommandValidator mValidator;

    public AtlHiBubFailReceiver(IBubFailProcessor processor, ICpuCommandValidator validator) {
        mProcessor = Objects.requireNonNull(processor, "TBM.AtlHiBubFailReceiver: " +
                "IBubFailProcessor argument is null");

        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiBubFailReceiver: " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EBUBFailStatus status = failStatusFromBinary(command.data);

            mProcessor.onBubFail(status);
        }
    }

    private EBUBFailStatus failStatusFromBinary(byte[] data) {
        switch (data[BUB_FAIL_STATUS_INDEX]) {
            case 0x00:
                return EBUBFailStatus.BUB_FAIL_STATUS_NO_FAIL;
            case 0x01:
                return EBUBFailStatus.BUB_FAIL_STATUS_MAINTENANCE_FAIL;
            case 0x02:
                return EBUBFailStatus.BUB_FAIL_STATUS_DOWN_FAIL;
            case (byte)0xff:
            default:
                return EBUBFailStatus.BUB_FAIL_STATUS_DEFAULT;
        }
    }

}
