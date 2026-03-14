/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_MAX_SIZE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.INTERACTION_STATUS_DATA_MIN_SIZE;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;

abstract class AbstractNotificationReceiver implements ICpuNotificationReceiver {
    @Override
    public final void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCpuCommand(cpuCommand);

        notifyProcessor(cpuCommand.data);
    }

    protected abstract void notifyProcessor(byte[] data) throws InvalidObjectException;

    private void validateCpuCommand(CpuCommand cpuCommand) throws InvalidObjectException {
        if (cpuCommand.data == null) {
            throw new InvalidObjectException(
                    "ISM. AbstractNotificationReceiver. " + "CPU command data is null");
        }

        if (cpuCommand.data.length != INTERACTION_STATUS_DATA_MIN_SIZE
                && cpuCommand.data.length != INTERACTION_STATUS_DATA_MAX_SIZE) {
            throw new InvalidObjectException(
                    "ISM. AbstractNotificationReceiver. "
                            + "CPU command has invalid length: "
                            + cpuCommand.data.length);
        }
    }
}
