/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.BasePNetCallStateReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

public final class PNetProvisioningReceiver extends BasePNetCallStateReceiver {

    private static final int PROVISIONING_DATA_INDEX = 9;
    private static final int CALL_TYPE_DATA_INDEX = 1;

    private final IProvisioningProcessor mProvisioningProcessor;
    private final ICpuCommandValidator mValidator;

    public PNetProvisioningReceiver(IProvisioningProcessor listener,
            ICpuCommandValidator validator) {
        mProvisioningProcessor = listener;
        mValidator = validator;
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            byte provisioningData = command.data[PROVISIONING_DATA_INDEX];
            byte callTypeData = command.data[CALL_TYPE_DATA_INDEX];
            boolean provisioningEnabled = getProvisioningFromByte(provisioningData);
            ECallType callType = getCallTypeFromByte(callTypeData);
            mProvisioningProcessor.onProvisioning(provisioningEnabled, callType);
        }
    }
}
