/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.factoryreceiver.receiver.canarch.common;

import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.KILOMETERS_IN_MILE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.MAX_VALID_VEHICLE_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.MIN_VALID_VEHICLE_SPEED;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SIZE_OF_SPEED_CMD_DATA;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_UNKNOWN_VALUE;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.SPEED_VSO_SIG_SNA;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.UNIT_OF_VEHICLE_SPEED_KPH;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Const.UNIT_OF_VEHICLE_SPEED_MPH;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.DDC_SRV_FUNCTION_ID;
import static com.mitsubishielectric.ahu.efw.ddcontrol.Log.INVALID_SPEED_CMD_DATA_LENGTH;

import com.mitsubishielectric.ahu.efw.ddcontrol.cpucomm.CpuNotificationReceiver;
import com.mitsubishielectric.ahu.efw.ddcontrol.judgment.JudgmentNotificationReceiverInterface;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Objects;

/**
 * This class receives CpuCommand 0xF980 parses it and calls receiver passed to it at constructor.
 * 0xF980 layout: Cmd: 0xF9 SubCmd: 0x80 Code bit: 0xXX Data[0]: VehicleSpeed(High) Data[1]:
 * VehicleSpeed(Low) Data[2]: Unit of Vehicle speed Data[3]: Vehicle Speed VSO signal fail status
 * (unused in DDC) Data[4]: VehicleSpeedVSOSig(High) (unused in DDC) Data[5]:
 * VehicleSpeedVSOSig(Low) (unused in DDC)
 */
public class CommonSpeedChangeNotificationReceiver implements CpuNotificationReceiver {
    private final JudgmentNotificationReceiverInterface mReceiver;

    public CommonSpeedChangeNotificationReceiver(JudgmentNotificationReceiverInterface receiver) {
        mReceiver =
                Objects.requireNonNull(
                        receiver,
                        "DDC. SpeedChangeNotificationReceiver(): "
                                + "JudgmentNotificationReceiverInterface is NULL.");
    }

    @Override
    public void notify(CpuCommand command) {
        if (isDataLengthValid(command)) {

            int speed = getSpeed(command);

            mReceiver.onSpeedChanged(speed);
        } else {
            MLog.w(
                    DDC_SRV_FUNCTION_ID,
                    INVALID_SPEED_CMD_DATA_LENGTH,
                    command.data.length,
                    SIZE_OF_SPEED_CMD_DATA);
        }
    }

    private boolean isDataLengthValid(CpuCommand command) {
        return command.data.length == SIZE_OF_SPEED_CMD_DATA;
    }

    private int getSpeed(CpuCommand command) {
        int speed = convertBytesToSpeed(command.data);

        if (isInvalidSpeed(speed)) {
            throw new IllegalArgumentException(
                    "DDC. SpeedChangeNotificationReceiver: Speed "
                            + "outside of accepted range ("
                            + MIN_VALID_VEHICLE_SPEED
                            + "-"
                            + MAX_VALID_VEHICLE_SPEED
                            + ", "
                            + SPEED_UNKNOWN_VALUE
                            + "): "
                            + speed);
        }

        if (speed == SPEED_VSO_SIG_SNA) {
            speed = 0;
        } else {
            // Convert from MPH to KPH in case if speed came in MPH
            if (getUnitOfVehicleSpeed(command) == UNIT_OF_VEHICLE_SPEED_MPH) {
                speed = convertMilesToKm(speed);
            }
        }
        return speed;
    }

    private boolean isInvalidSpeed(int speed) {
        return speed > SPEED_UNKNOWN_VALUE;
    }

    private int convertBytesToSpeed(byte[] input) {
        byte[] wrapperArray = new byte[4];
        wrapperArray[0] = 0;
        wrapperArray[1] = 0;
        wrapperArray[2] = input[0];
        wrapperArray[3] = input[1];

        ByteBuffer buffer = ByteBuffer.wrap(wrapperArray);
        buffer.order(ByteOrder.BIG_ENDIAN);
        return buffer.getInt();
    }

    private int convertMilesToKm(int speedInMiles) {
        double acc = (double) speedInMiles * KILOMETERS_IN_MILE;
        return (int) Math.round(acc);
    }

    private int getUnitOfVehicleSpeed(CpuCommand command) {
        switch (command.data[2]) {
            case 1:
                return UNIT_OF_VEHICLE_SPEED_MPH;
            default:
                return UNIT_OF_VEHICLE_SPEED_KPH;
        }
    }
}
