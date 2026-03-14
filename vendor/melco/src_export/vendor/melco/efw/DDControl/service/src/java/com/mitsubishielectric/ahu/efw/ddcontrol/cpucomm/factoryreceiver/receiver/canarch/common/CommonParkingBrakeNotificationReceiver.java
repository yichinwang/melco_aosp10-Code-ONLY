/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.Objects;

public class CommonParkingBrakeNotificationReceiver implements CpuNotificationReceiver {
    private final JudgmentNotificationReceiverInterface mReceiver;

    public CommonParkingBrakeNotificationReceiver(JudgmentNotificationReceiverInterface receiver) {
        mReceiver =
                Objects.requireNonNull(
                        receiver,
                        "DDC. ParkingBrakeNotificationReceiver(): "
                                + "JudgmentNotificationReceiverInterface is NULL.");
    }

    @Override
    public void notify(CpuCommand command) {
        mReceiver.onParkingStateChanged(getParkingState(command));
    }

    private EParkingState getParkingState(CpuCommand command) {
        if (!isValidParkingStateCommand(command)) {
            throw new IllegalArgumentException(
                    "Park Brake status command is outside"
                            + " of the accepted range (0x00 - 0x01): "
                            + command.data[0]);
        }

        return command.data[0] == 0x01
                ? EParkingState.PARKING_STATE_ON
                : EParkingState.PARKING_STATE_OFF;
    }

    private boolean isValidParkingStateCommand(CpuCommand command) {
        byte cmd = command.data[0];
        return cmd == 0 || cmd == 1;
    }
}
