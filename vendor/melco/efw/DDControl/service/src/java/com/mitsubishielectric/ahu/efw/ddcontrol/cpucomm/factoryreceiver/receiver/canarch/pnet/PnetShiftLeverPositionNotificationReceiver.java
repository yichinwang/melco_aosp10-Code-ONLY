/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.pnet;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * PnetShiftLeverPositionNotificationReceiver class is a receiver for the automatic transmission
 * position CpuComm command for PNet CAN bus architecture
 */
public final class PnetShiftLeverPositionNotificationReceiver implements CpuNotificationReceiver {
    private final JudgmentNotificationReceiverInterface mReceiver;
    private final Set<Byte> mShiftLeverValidValues;

    private static final byte PARKING_ON = 0x00;

    public PnetShiftLeverPositionNotificationReceiver(
            JudgmentNotificationReceiverInterface receiver) {
        mReceiver =
                Objects.requireNonNull(
                        receiver,
                        "DDC. ShiftLeverPositionNotificationReceiver"
                                + "(): JudgmentNotificationReceiverInterface is NULL.");

        final Byte[] shiftLeverValidValues = {PARKING_ON, 1, 2, 4, 5, 7};
        mShiftLeverValidValues = new HashSet<>(Arrays.asList(shiftLeverValidValues));
    }

    @Override
    public void notify(CpuCommand command) {
        mReceiver.onParkingStateChanged(getParkingState(command));
    }

    private EParkingState getParkingState(CpuCommand command) {
        if (!isValidShiftLeverPosition(command)) {
            throw new IllegalArgumentException(
                    "Shift lever position command data is not one from"
                            + "list of accepted values: "
                            + command.data[0]);
        }

        return command.data[0] == PARKING_ON
                ? EParkingState.PARKING_STATE_ON
                : EParkingState.PARKING_STATE_OFF;
    }

    private boolean isValidShiftLeverPosition(CpuCommand command) {
        return mShiftLeverValidValues.contains(command.data[0]);
    }
}
