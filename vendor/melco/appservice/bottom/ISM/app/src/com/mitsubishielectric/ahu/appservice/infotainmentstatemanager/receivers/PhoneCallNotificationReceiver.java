/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.ACTIVE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.NOT_ACTIVE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.PHONE_CALL_INFO_TYPE;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneCallState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.IPhoneCallStateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;

/**
 * Calls corresponding processor when receiving command from V-CPU, which contains phone call info
 */
public final class PhoneCallNotificationReceiver implements ICpuNotificationReceiver {
    private final IPhoneCallStateNotificationProcessor mProcessor;

    public PhoneCallNotificationReceiver(IPhoneCallStateNotificationProcessor processor) {
        mProcessor = processor;
    }

    @Override
    public void notify(CpuCommand command) throws InvalidObjectException {
        validateCpuCommand(command);

        if (command.data[0] == PHONE_CALL_INFO_TYPE) {
            int value = (command.data[1] & 0xFF) << 8 | (command.data[2] & 0xFF);
            EPhoneCallState phoneCallState = EPhoneCallState.UNKNOWN;
            switch (value) {
                case NOT_ACTIVE:
                    phoneCallState = EPhoneCallState.NOT_ACTIVE;
                    break;
                case ACTIVE:
                    phoneCallState = EPhoneCallState.ACTIVE;
                    break;
                default:
                    throw new InvalidObjectException(
                            "ISM. PhoneCallNotificationReceiver. "
                                    + "Incorrect CPU command data: "
                                    + value);
            }

            mProcessor.onPhoneCallStateNotification(phoneCallState);
        }
    }

    private void validateCpuCommand(CpuCommand cpuCommand) throws InvalidObjectException {
        if (cpuCommand.data == null) {
            throw new InvalidObjectException(
                    "ISM. PhoneCallNotificationReceiver. " + "CPU command data is null");
        }

        if (cpuCommand.data.length != 3) {
            throw new InvalidObjectException(
                    "ISM. PhoneCallNotificationReceiver. "
                            + "CPU command has invalid length: "
                            + cpuCommand.data.length);
        }
    }
}
