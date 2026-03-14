/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.gpsfail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class is responsible for convert CPU command to TBM Service internal format.
 * This class is for Atlantis Mid CAN architecture.
 */
public final class AtlMiGpsFailReceiver implements ICpuNotificationReceiver {

    private final int GPS_FAIL_STATUS_INDEX = 5 - 1; // Index in document starts form 1

    private final IGpsFailProcessor mProcessor;
    private final ICpuCommandValidator mValidator;

    public  AtlMiGpsFailReceiver(IGpsFailProcessor processor, ICpuCommandValidator validator) {
        mProcessor = Objects.requireNonNull(processor, "TBM.AtlMiGpsFailReceiver: " +
                "IGpsFailProcessor argument is null");

        mValidator = Objects.requireNonNull(validator, "TBM.AtlMiGpsFailReceiver: " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EFailStatus status = failStatusFromBinary(command.data);

            mProcessor.onGpsFail(status);
        }
    }

    private EFailStatus failStatusFromBinary(byte[] data) {
        switch (data[GPS_FAIL_STATUS_INDEX]) {
            case 0x00:
                return EFailStatus.FAIL_STATUS_NOT_PRESENT;
            case 0x01:
                return EFailStatus.FAIL_STATUS_PRESENT;
            case (byte)0xff:
            default:
                return EFailStatus.DEFAULT;
        }
    }
}
