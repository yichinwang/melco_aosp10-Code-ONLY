/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.CAUSE_SECOND_APP_POPUP_REQUEST;
import static com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers.Const.DATA_VALUE_SECOND_APP_POPUP_REQUEST;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionSecondAppPopupRequestNotificationProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class receives command (8592h) about blocking transition to new SystemState from V-CPU,
 * validates that received command's cause equals to Second App Popup Request and calls
 * corresponding processor.
 */
public final class SystemStateTransitionSecondAppPopupRequestReceiver
        implements ICpuNotificationReceiver {
    private static final String TAG = "ISM. SystemStateTransitionSecondAppPopupRequestReceiver: ";
    private final ISystemStateTransitionSecondAppPopupRequestNotificationProcessor mProcessor;

    public SystemStateTransitionSecondAppPopupRequestReceiver(
            ISystemStateTransitionSecondAppPopupRequestNotificationProcessor processor) {
        mProcessor = Objects.requireNonNull(processor, TAG + "processor is NULL");
    }

    @Override
    public void notify(CpuCommand command) throws InvalidObjectException {
        validateCommand(command);

        final byte causeValue = command.data[0];
        final byte dataValue = command.data[1];

        if (isSecondAppPopupRequestActive(causeValue)) {
            if (isDataValueValid(dataValue)) {
                mProcessor.notifyPowerButtonPressedOrDoorOpenedInTimed();
            } else {
                throw new InvalidObjectException(
                        TAG + "CPU command data value is not correct: " + dataValue);
            }
        }
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(TAG + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(TAG + "cpuCommand has no data");
        }

        if (command.data.length != 2) {
            throw new InvalidObjectException(
                    TAG + "cpuCommand has invalid data length: " + command.data.length);
        }
    }

    /**
     * Verifies that cause value equals to 2nd App Popup Request (0x05)
     *
     * @param value - containing cause value
     * @return boolean
     */
    private boolean isSecondAppPopupRequestActive(byte value) {
        return value == CAUSE_SECOND_APP_POPUP_REQUEST;
    }

    /**
     * Verifies that data value equals to Power Button pressed or Door opened in Timed and 2nd App
     * Popup Request is (Pending || Displayed) - (0x01)
     *
     * @param value - containing data value
     * @return boolean
     */
    private boolean isDataValueValid(byte value) {
        return value == DATA_VALUE_SECOND_APP_POPUP_REQUEST;
    }
}
