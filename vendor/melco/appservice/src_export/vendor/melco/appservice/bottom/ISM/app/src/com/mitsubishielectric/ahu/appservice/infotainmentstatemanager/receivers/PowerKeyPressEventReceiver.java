/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.ISM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISMLogMsg.PKPER_NOTIFY_CMD;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DATA_LENGTH_KEY_OPERATION_MESSAGE;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.POWER_ON_KEY_PRESSED;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.EPowerKeyOnPressEvent;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.powerkeypressevent.IPowerKeyPressEventProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * Class is responsible for receiving information about press of Power On Key via CpuCommand(1180h)
 */
public final class PowerKeyPressEventReceiver implements ICpuNotificationReceiver {
    private final IPowerKeyPressEventProcessor mProcessor;

    public PowerKeyPressEventReceiver(IPowerKeyPressEventProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor, "ISM. PowerKeyPressEventReceiver: processor is NULL");
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCommand(cpuCommand);

        MLog.i(ISM_FUNCTION_ID, PKPER_NOTIFY_CMD, cpuCommand.cmd, cpuCommand.subCmd);

        final boolean keyPressed =
                (cpuCommand.data[0] & POWER_ON_KEY_PRESSED) == POWER_ON_KEY_PRESSED;
        mProcessor.onPowerKeyPressEvent(convertPressInformationToEPowerKeyOnPressEvent(keyPressed));
    }

    private EPowerKeyOnPressEvent convertPressInformationToEPowerKeyOnPressEvent(boolean status) {
        EPowerKeyOnPressEvent event;

        if (status) {
            event = EPowerKeyOnPressEvent.PRESSED;
        } else {
            event = EPowerKeyOnPressEvent.RELEASED;
        }

        return event;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM. PowerKeyPressEventReceiver. " + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. PowerKeyPressEventReceiver. " + "cpuCommand has no data");
        }

        if (command.data.length != DATA_LENGTH_KEY_OPERATION_MESSAGE) {
            throw new InvalidObjectException(
                    "ISM. PowerKeyPressEventReceiver. "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }
}
