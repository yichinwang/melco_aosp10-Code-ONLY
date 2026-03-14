/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

/**
 * This class validates received CpuCommand and converts Concierge status value received
 * from VCPU to internal enumeration is the command is correct. This class is for Atlantis Mid
 * CAN architecture.
 */
public class AtlMiConciergeReceiver implements ICpuNotificationReceiver {
    private static final int CONCIERGE_STATUS_POSITION = 3; // TBD

    private final IConciergeProcessor mConciergeProcessor;
    private final ICpuCommandValidator mCpuCommandValidator;

    public AtlMiConciergeReceiver(IConciergeProcessor processor, ICpuCommandValidator validator) {
        mConciergeProcessor = Objects.requireNonNull(processor,
                "TBM.AtlMiConciergeReceiver: ConciergeProcessor instance is null");
        mCpuCommandValidator = Objects.requireNonNull(validator,
                "TBM.AtlMiConciergeReceiver: CpuCommandValidator instance is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        /*
         * Call of this function should immediately throw an exception until config
         * for Atlantis Mid for this parameter defined.
         */
        throw new IllegalStateException("No config for Atlantis Mid CAN architecture");
    }
}
