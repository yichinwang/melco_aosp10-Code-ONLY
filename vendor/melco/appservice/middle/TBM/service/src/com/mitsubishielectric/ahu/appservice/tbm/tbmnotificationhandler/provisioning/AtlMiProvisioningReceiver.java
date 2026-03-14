/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.provisioning;

import com.mitsubishielectric.ahu.appservice.tbm.ECallType;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.AbstractAtlMiReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AMP_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class is intended to convert V-CPU command parameter "provisioning" into TBM
 * Service's internal format. This class is for Atlantis Mid CAN architecture.
 */
public final class AtlMiProvisioningReceiver extends AbstractAtlMiReceiver {
    private final static int PROVISIONING_POSITION = 9;
    private static final int CALL_TYPE_POSITION = 3;
    private final ICpuCommandValidator mValidator;
    private final IProvisioningProcessor mListener;

    public AtlMiProvisioningReceiver(IProvisioningProcessor listener,
                                     ICpuCommandValidator validator) {
        mListener = Objects.requireNonNull(listener, "TBM."
                                           + this.getClass().getSimpleName() + " "
                                           + IProvisioningProcessorListener.class.getSimpleName()
                                           + " argument is null");
        mValidator = Objects.requireNonNull(validator, "TBM."
                                            + this.getClass().getSimpleName() + " "
                                            + ICpuCommandValidator.class.getSimpleName()
                                            + " argument is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mValidator.validate(command)) {
            boolean provisioningStatus = provisioningFromBinary(command.data[PROVISIONING_POSITION]);
            ECallType callType = callTypeFromBinary(command.data[CALL_TYPE_POSITION]);

            mListener.onProvisioning(provisioningStatus, callType);
        } else {
            MLog.w(TBM_FUNCTION_ID, AMP_INVALID_COMMAND);
        }
    }


}