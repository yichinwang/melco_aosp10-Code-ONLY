package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.receivers;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors.ISystemStateTransitionBlockProcessor;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.io.InvalidObjectException;
import java.util.Objects;

/**
 * This class receives command about blocking transition to new SystemState from VCPU, validates
 * received command, maps command data to ESystemState and calls corresponding processor.
 */
public final class SystemStateTransitionBlockReceiver implements ICpuNotificationReceiver {
    private static final int CAUSE_PHONE_CALL_ACTIVE = 1;
    private ISystemStateTransitionBlockProcessor mSystemStateBlockProcessor;

    public SystemStateTransitionBlockReceiver(
            ISystemStateTransitionBlockProcessor systemStateBlockProcessor) {
        mSystemStateBlockProcessor =
                Objects.requireNonNull(
                        systemStateBlockProcessor, "systemStateBlockProcessor is null");
    }

    @Override
    public void notify(CpuCommand command) throws InvalidObjectException {
        validateCommand(command);

        final byte causeValue = command.data[0];
        final byte dataValue = command.data[1];

        if (isPhoneCallActive(causeValue)) {
            final ESystemState systemState = convertDataValueToESystemState(dataValue);
            mSystemStateBlockProcessor.onSystemStateTransitionBlocked(systemState);
        }
    }

    private ESystemState convertDataValueToESystemState(byte value) throws InvalidObjectException {
        ESystemState state;

        try {
            state = ESystemState.fromInt(value);
        } catch (IllegalArgumentException e) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionBlockReceiver. "
                            + "Incorrect CPU command data"
                            + value);
        }

        return state;
    }

    private void validateCommand(CpuCommand command) throws InvalidObjectException {
        if (command == null) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionBlockReceiver. " + "cpuCommand is null");
        }

        if (command.data == null || command.data.length == 0) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionBlockReceiver. " + "cpuCommand has no data");
        }

        if (command.data.length != 2) {
            throw new InvalidObjectException(
                    "ISM. SystemStateTransitionBlockReceiver. "
                            + "cpuCommand has invalid data length: "
                            + command.data.length);
        }
    }

    /**
     * Verifies that cause value equals to Phone call active (0x01)
     *
     * @param value - containing cause value
     * @return boolean
     */
    private boolean isPhoneCallActive(byte value) {
        return value == CAUSE_PHONE_CALL_ACTIVE;
    }
}
