package com.mitsubishielectric.ahu.efw.ddcontrol.ddctest;

import static android.os.SystemClock.uptimeMillis;

import android.app.Activity;
import android.widget.TextView;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import java.util.ArrayList;
import java.util.List;

public class CpuComClient implements CpuComUpdatedInterface, TimerTickProcessorInterface {
    private static final String TAG = "ddctest.CpuComClient";
    private static final int DDC_CMD = 0xF9;
    private static final int VEHICLE_SPEED_NOTIFICATION = 0x80;
    private static final int PARKING_BREAK_NOTIFICATION = 0x84;
    private static final int SHIFT_LEVER_POSITION_NOTIFICATION = 0x86;
    private Activity mActivity;
    private CpuComManager mCpuComManager;
    private CpuComListener mListener;
    private long mTicks = Long.MAX_VALUE;
    private long mStamp = Long.MAX_VALUE;
    // private Handler mHandler = new Handler();

    public CpuComClient(CpuComManager cpuComManager, Activity activity) {
        mActivity = activity;
        mCpuComManager = cpuComManager;
        mListener = new CpuComListener(this);
        List<CpuCommand> commandList = createCommandList();
        mCpuComManager.subscribeCB(commandList.get(0), mListener);
        mCpuComManager.subscribeCB(commandList.get(1), mListener);
        mCpuComManager.subscribeCB(commandList.get(2), mListener);
        mStamp = uptimeMillis();
    }

    @Override
    public void onSpeedUpdated(int speed) {
        TextView speedText = mActivity.findViewById(R.id.speedState);
        speedText.setText("speed: " + speed);
        mStamp = mTicks;
    }

    @Override
    public void onShiftLeverUpdated(String shiftLeverPosition) {
        TextView shiftText = mActivity.findViewById(R.id.gearShiftState);
        shiftText.setText("Gear Shift state: " + shiftLeverPosition);
        mStamp = mTicks;
    }

    @Override
    public void onParkingBrakeUpdated(String parkingBrakeState) {
        TextView parkText = mActivity.findViewById(R.id.parkingBrakeState);
        parkText.setText("Parking brake: " + parkingBrakeState);
        mStamp = mTicks;
    }

    private List<CpuCommand> createCommandList() {
        List<CpuCommand> commandList = new ArrayList<>();
        CpuCommand speedCmd = new CpuCommand();
        speedCmd.cmd = DDC_CMD;
        speedCmd.subCmd = VEHICLE_SPEED_NOTIFICATION;
        speedCmd.data = new byte[1];

        CpuCommand parkingCmd = new CpuCommand();
        parkingCmd.cmd = DDC_CMD;
        parkingCmd.subCmd = PARKING_BREAK_NOTIFICATION;
        parkingCmd.data = new byte[1];

        CpuCommand gearShiftCmd = new CpuCommand();
        gearShiftCmd.cmd = DDC_CMD;
        gearShiftCmd.subCmd = SHIFT_LEVER_POSITION_NOTIFICATION;
        gearShiftCmd.data = new byte[1];

        commandList.add(speedCmd);
        commandList.add(parkingCmd);
        commandList.add(gearShiftCmd);
        return commandList;
    }

    @Override
    public void onTimerTick(long ticks) {
        mTicks = ticks;
        if (ticks - mStamp > 3000) {
            mActivity.runOnUiThread(
                    new Runnable() {
                        public void run() {
                            TextView cpuText = mActivity.findViewById(R.id.CpuComBound);
                            cpuText.setText("Cpu Com notification timeout (3s) expired!");
                        }
                    });
        }
    }
}
