/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.EDriverDoorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.doorstatus.IDoorStatusNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class is responsible for process external notification from V-CPU about closed, open or
 * default door status.
 */
public final class DoorStatusNotificationReceiver implements ICpuNotificationReceiver {
    private static final int DOOR_STATUS_NOTIFICATION_DATA_LENGTH = 2;
    private final IDoorStatusNotificationProcessor mNotificationProcessor;

    public DoorStatusNotificationReceiver(IDoorStatusNotificationProcessor notificationProcessor) {
        mNotificationProcessor =
                Objects.requireNonNull(
                        notificationProcessor,
                        "ISM."
                                + "DoorStatusNotificationReceiver: DoorStatusNotificationProcessor parameter is null");
    }

    @Override
    public void notify(CpuCommand cpuCommand) throws InvalidObjectException {
        validateCommand(cpuCommand);

        final byte value = cpuCommand.data[0];
        final EDriverDoorStatus doorStatus = convertCommandDataToDoorStatus(value);

        mNotificationProcessor.onDoorStatusNotification(doorStatus);
    }

    private EDriverDoorStatus convertCommandDataToDoorStatus(byte value)
            throws InvalidObjectException {
        EDriverDoorStatus doorStatus;

        switch (value) {
            case 0x00:
                doorStatus = EDriverDoorStatus.CLOSED;
                break;
            case 0x01:
                doorStatus = EDriverDoorStatus.OPEN;
                break;
            case (byte) 0xff:
                doorStatus = EDriverDoorStatus.DEFAULT;
                break;
            default:
                throw new InvalidObjectException(
                        "ISM.DoorStatusNotificationReceiver. "
                                + "Incorrect CPU command data: "
                                + value);
        }

        return doorStatus;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM.DoorStatusNotificationReceiver. cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM.DoorStatusNotificationReceiver. cpuCommand has no data");
        }

        if (command.data.length != DOOR_STATUS_NOTIFICATION_DATA_LENGTH) {
            throw new InvalidObjectException(
                    "ISM.DoorStatusNotificationReceiver. cpuCommand "
                            + "has invalid data length: "
                            + command.data.length);
        }
    }
}
