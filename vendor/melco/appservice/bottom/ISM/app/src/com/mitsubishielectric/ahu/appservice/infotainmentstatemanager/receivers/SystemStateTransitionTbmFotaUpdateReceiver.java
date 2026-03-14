/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionTbmFotaUpdateNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class receives command about blocking transition to new SystemState from VCPU, validates
 * that received command's cause equals to TBM FOTA Update and calls corresponding processor.
 */
public final class SystemStateTransitionTbmFotaUpdateReceiver implements ICpuNotificationReceiver {
    private static final int CAUSE_POWER_BUTTON_PRESSED_DURING_TBM_FOTA_UPDATE = 3;
    private static final int DATA_VALUE_POWER_BUTTON_PRESSED_DURING_TBM_FOTA_UPDATE = 1;
    private final ISystemStateTransitionTbmFotaUpdateNotificationProcessor mProcessor;

    public SystemStateTransitionTbmFotaUpdateReceiver(
            ISystemStateTransitionTbmFotaUpdateNotificationProcessor processor) {
        mProcessor =
                Objects.requireNonNull(
                        processor,
                        "ISM. "
                                + "SystemStateTransitionTbmFotaUpdateReceiver(): processor is NULL");
    }

    @Override
    public void notify(CpuCommand command) throws InvalidObjectException {
        validateCommand(command);

        final byte causeValue = command.data[0];
        final byte dataValue = command.data[1];

        if (isTbmFotaUpdateActive(causeValue)) {
            if (isDataValueValid(dataValue)) {
                mProcessor.notifyPowerButtonPressedTbmFotaUpdate();
            } else {
                throw new InvalidObjectException(
                        "ISM. SystemStateTransitionTbmFotaUpdateReceiver: "
                                + "CPU command data value is not correct: "
                                + dataValue);
            }
        }
    }

    private boolean isDataValueValid(byte value) {
        return value == DATA_VALUE_POWER_BUTTON_PRESSED_DURING_TBM_FOTA_UPDATE;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionTbmFotaUpdateReceiver: " + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionTbmFotaUpdateReceiver: " + "cpuCommand has no data");
        }

        if (command.data.length != 2) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionTbmFotaUpdateReceiver: "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }

    /**
     * Verifies that cause value equals to TBM FOTA update (0x03)
     *
     * @param value - containing cause value
     * @return boolean
     */
    private boolean isTbmFotaUpdateActive(byte value) {
        return value == CAUSE_POWER_BUTTON_PRESSED_DURING_TBM_FOTA_UPDATE;
    }
}
