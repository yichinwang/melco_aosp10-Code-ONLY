package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class CpuComListener extends ICpuComServiceListener.Stub {
    private static final int VEHICLE_SPEED_NOTIFICATION = 0x80;
    private static final int PARKING_BREAK_NOTIFICATION = 0x84;
    private static final int SHIFT_LEVER_POSITION_NOTIFICATION = 0x86;
    private static final String TAG = "ddctest.CpuComListener";
    private CpuComUpdatedInterface mListener;

    public CpuComListener(CpuComUpdatedInterface listener) {
        mListener = listener;
    }

    @Override
    public void onReceiveCmd(CpuCommand command) throws RemoteException {
        // Log.d(TAG, getCpuCommandString(command));
        if (command.subCmd == VEHICLE_SPEED_NOTIFICATION) {
            mListener.onSpeedUpdated(convertBytesToSpeed(command.data));
        } else if (command.subCmd == PARKING_BREAK_NOTIFICATION) {
            String parkingBrakeState = "OFF";
            if (command.data[0] == 0x1) {
                parkingBrakeState = "ON";
            }
            mListener.onParkingBrakeUpdated(parkingBrakeState);
        } else if (command.subCmd == SHIFT_LEVER_POSITION_NOTIFICATION) {
            mListener.onShiftLeverUpdated(decodeShiftLeverPosition(command.data[0]));
        }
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

    private String decodeShiftLeverPosition(byte shiftLeverPos) {
        int shiftLeverPosInt = shiftLeverPos & 0xFF;
        switch (shiftLeverPosInt) {
            case 0:
                return "No_selection_active_or_Available";
            case 1:
                return "P";
            case 2:
                return "R";
            case 3:
                return "N";
            case 4:
                return "D";
            case 5:
                return "L";
            case 6:
                return "TIP_Autostick";
            case 7:
                return "Plus";
            case 8:
                return "Minus";
            case 9:
                return "Sport";
            default:
                return "HZ";
        }
    }
}
