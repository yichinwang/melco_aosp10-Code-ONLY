/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.concierge;

import com.mitsubishielectric.ahu.appservice.tbm.EConciergeStatus;
import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuNotificationReceiver;
import com.mitsubishielectric.ahu.appservice.tbm.tbmnotificationhandler.ICpuCommandValidator;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.AHCP_INVALID_COMMAND;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;

/**
 * This class validates received CpuCommand and converts Concierge status value received
 * from VCPU to internal enumeration is the command is correct. This class is for Atlantis High
 * CAN architecture.
 */
public class AtlHiConciergeReceiver implements ICpuNotificationReceiver {
    private static final int CONCIERGE_STATUS_POSITION = 3;

    private final IConciergeProcessor mConciergeProcessor;
    private final ICpuCommandValidator mCpuCommandValidator;

    public AtlHiConciergeReceiver(IConciergeProcessor processor, ICpuCommandValidator validator) {
        mConciergeProcessor = Objects.requireNonNull(processor,
                "TBM.AtlHiConciergeReceiver: ConciergeProcessor instance is null");
        mCpuCommandValidator = Objects.requireNonNull(validator,
                "TBM.AtlHiConciergeReceiver: CpuCommandValidator instance is null");
    }

    @Override
    public void onCpuCommand(CpuCommand command) {
        if (mCpuCommandValidator.validate(command)) {
            final byte value = command.data[CONCIERGE_STATUS_POSITION];
            final EConciergeStatus conciergeStatus = conciergeStatusFromBinary(value);
            mConciergeProcessor.onConcierge(conciergeStatus);
        } else {
            MLog.w(TBM_FUNCTION_ID, AHCP_INVALID_COMMAND);
        }

    }

    /**
     * Convert binary representation of Concierge status in VCPU command
     * to EConciergeStatus.
     *
     * @param value binary representation of Concierge status
     * @return Concierge status represented as EConciergeStatus
     */
    private EConciergeStatus conciergeStatusFromBinary(byte value) {
        EConciergeStatus conciergeStatus;
        switch (value) {
            case 0x00:
                conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_DISABLE;
                break;
            case 0x01:
                conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_ENABLE;
                break;
            case 0x03:
                conciergeStatus = EConciergeStatus.CONCIERGE_STATUS_SNA;
                break;
            default:
                throw new IllegalArgumentException(
                        String.format("No corresponding Concierge status for value %02x", value));
        }
        return conciergeStatus;
    }
}
