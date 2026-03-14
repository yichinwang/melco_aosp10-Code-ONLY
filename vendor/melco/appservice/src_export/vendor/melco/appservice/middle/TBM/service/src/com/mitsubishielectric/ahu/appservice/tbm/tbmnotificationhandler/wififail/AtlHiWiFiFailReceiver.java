/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.wififail;

import com.mitsubishielectric.ahu.appservice.tbm.EFailStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class is responsible for convert CPU command to TBM Service internal format.
 * This class is for Atlantis High CAN architecture.
 */
public final class AtlHiWiFiFailReceiver implements ICpuNotificationReceiver {

    private final int WIFI_FAIL_STATUS_INDEX = 32 - 1; // Index in document starts form 1

    private final IWiFiFailProcessor mProcessor;
    private final ICpuCommandValidator mValidator;

    public  AtlHiWiFiFailReceiver(IWiFiFailProcessor processor, ICpuCommandValidator validator) {
        mProcessor = Objects.requireNonNull(processor, "TBM.AtlHiWiFiFailReceiver: " +
                "IWiFiFailProcessor argument is null");

        mValidator = Objects.requireNonNull(validator, "TBM.AtlHiWiFiFailReceiver: " +
                "ICpuCommandValidator argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            EFailStatus status = failStatusFromBinary(command.data);

            mProcessor.onWiFiFail(status);
        }
    }

    private EFailStatus failStatusFromBinary(byte[] data) {
        switch (data[WIFI_FAIL_STATUS_INDEX]) {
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
