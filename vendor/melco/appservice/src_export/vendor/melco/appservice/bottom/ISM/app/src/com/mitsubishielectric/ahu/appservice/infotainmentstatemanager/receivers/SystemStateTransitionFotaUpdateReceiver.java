/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionFotaUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class receives command about blocking transition to new SystemState from VCPU, validates
 * that received command's cause equals to FOTA Update and calls corresponding processor.
 */
public class SystemStateTransitionFotaUpdateReceiver implements ICpuNotificationReceiver {
    private static final int CAUSE_POWER_BUTTON_PRESSED_DURING_FOTA_UPDATE = 2;
    private static final int DATA_VALUE_POWER_BUTTON_PRESSED_DURING_FOTA_UPDATE = 1;
    private ISystemStateTransitionFotaUpdateNotificationProcessor mProcessor;

    public SystemStateTransitionFotaUpdateReceiver(
            ISystemStateTransitionFotaUpdateNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor,
                        "ISM. " + "SystemStateTransitionFotaUpdateReceiver(): processor is NULL");
    }

    @Override
    public void notify(CpuCommand command) throws InvalidObjectException {
        validateCommand(command);

        final byte causeValue = command.data[0];
        final byte dataValue = command.data[1];

        if (isFotaUpdateActive(causeValue)) {
            if (isDataValueValid(dataValue)) {
                mProcessor.notifyPowerButtonPressedFotaUpdate();
            } else {
                throw new InvalidObjectException(
                        "ISM. SystemStateTransitionFotaUpdateReceiver: "
                                + "CPU command data value is not correct: "
                                + dataValue);
            }
        }
    }

    private boolean isDataValueValid(byte value) throws InvalidObjectException {
        return value == DATA_VALUE_POWER_BUTTON_PRESSED_DURING_FOTA_UPDATE;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionFotaUpdateReceiver: " + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionFotaUpdateReceiver: " + "cpuCommand has no data");
        }

        if (command.data.length != 2) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionFotaUpdateReceiver: "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }

    /**
     * Verifies that cause value equals to FOTA update (0x02)
     *
     * @param value - containing cause value
     * @return boolean
     */
    private boolean isFotaUpdateActive(byte value) {
        return value == CAUSE_POWER_BUTTON_PRESSED_DURING_FOTA_UPDATE;
    }
}
