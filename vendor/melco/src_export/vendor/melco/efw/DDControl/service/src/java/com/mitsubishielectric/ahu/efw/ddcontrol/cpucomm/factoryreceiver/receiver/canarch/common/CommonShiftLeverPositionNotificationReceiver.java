/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SIZE_OF_SHIFT_LEVER_CMD_DATA;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.INVALID_SHIFT_LEVER_CMD_DATA_LENGTH;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.EParkingState;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.util.Objects;

/**
 * This class receives CpuCommand 0xF986 parses it and calls receiver passed to it at constructor.
 * 0xF986 layout: Cmd: 0xF9 SubCmd: 0x86 Code bit: 0xXX Data[0]: GearPositionSts Data[1]:
 * ShiftModeSts (unused in DDC)
 */
public class CommonShiftLeverPositionNotificationReceiver implements CpuNotificationReceiver {
    private final JudgmentNotificationReceiverInterface mReceiver;

    public CommonShiftLeverPositionNotificationReceiver(
            JudgmentNotificationReceiverInterface receiver) {
        mReceiver =
                Objects.requireNonNull(
                        receiver,
                        "DDC.ShiftLeverPositionNotificationReceiver"
                                + "(): JudgmentNotificationReceiverInterface in NULL.");
    }

    @Override
    public void notify(CpuCommand command) {
        if (isDataLengthValid(command)) {
            final EParkingState parkingState = getParkingState(command);
            mReceiver.onParkingStateChanged(parkingState);
        } else {
            MLog.w(
                    DDC_SRV_FUNCTION_ID,
                    INVALID_SHIFT_LEVER_CMD_DATA_LENGTH,
                    command.data.length,
                    SIZE_OF_SHIFT_LEVER_CMD_DATA);
        }
    }

    private boolean isDataLengthValid(CpuCommand command) {
        return command.data.length == SIZE_OF_SHIFT_LEVER_CMD_DATA;
    }

    private EParkingState getParkingState(CpuCommand command) {
        if (!isValidShiftLeverPosition(command)) {
            throw new IllegalArgumentException(
                    "DDC. ShiftLeverPositionNotificationReceiver: "
                            + "Shift lever position command data[0] out of range (0x00 - 0x09, 0xFF): "
                            + command.data[0]);
        }

        return command.data[0] == 0x01
                ? EParkingState.PARKING_STATE_ON
                : EParkingState.PARKING_STATE_OFF;
    }

    private boolean isValidShiftLeverPosition(CpuCommand command) {
        byte data = command.data[0];
        return (data >= 0x00 && data <= 0x09) || data == (byte) 0xFF;
    }
}
