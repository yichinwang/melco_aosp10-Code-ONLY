/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_STATUS_DATA_MAX_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.HU_STATUS_DATA_MIN_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.RESET_REASON_DATA_INDEX;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EResetReason;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IHuStatusReplyProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

public class HuStatusReplyReceiver implements ICpuNotificationReceiver {
    private final IHuStatusReplyProcessor mReplyProcessor;

    public HuStatusReplyReceiver(IHuStatusReplyProcessor replyProcessor) {
        mReplyProcessor =
                Objects.requireNonNull(
                        replyProcessor,
                        "ISM."
                                + " HuStatusReplyReceiver: IHuStatusReplyProcessor parameter is null");
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCommand(cpuCommand);
        final int value = cpuCommand.data[RESET_REASON_DATA_INDEX] & 0xFF;

        try {
            final EResetReason state = EResetReason.fromInt(value);
            mReplyProcessor.processResetReason(state);
        } catch (IllegalArgumentException e) {
            throw new InvalidObjectException(
                    "ISM. HuStatusReplyReceiver. " + "Incorrect CPU command data: " + value);
        }
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException("ISM. HuStatusReplyReceiver. cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException("ISM. HuStatusReplyReceiver. cpuCommand has no data");
        }

        if (command.data.length != HU_STATUS_DATA_MIN_SIZE
                && command.data.length != HU_STATUS_DATA_MAX_SIZE) {
            throw new InvalidObjectException(
                    "ISM. HuStatusReplyReceiver. "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }
}
