package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * {@link DoorStateHandler} realizes {@link ICpuComServiceListener} for Door state and calls {@link
 * IDoorStateListener}, when state was changed.
 */
public class DoorStateHandler extends ICpuComServiceListener.Stub {
    // Change of state      Change of the following data
    // Frequency            15 seconds cycle if there is no data change
    // Notice demand        Reply for get request command
    private static final int CMD = 0xF9;
    private static final int REQUEST_SUBCMD = 0x0C;
    private static final int NOTIFICATION_SUBCMD = 0x8C;
    private static final int DATA_SIZE = 2;
    private static final int STATE_POSITION = 0;
    private int mCurrentState = IDoorStateListener.DOOR_DEFAULT;
    private IDoorStateListener mDoorListener;

    public DoorStateHandler(IDoorStateListener listener) {
        mDoorListener = listener;
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(cpucomBinder);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD;
        cpuComManager.subscribeCB(cpuCommand, this);
        cpuCommand.subCmd = REQUEST_SUBCMD;
        cpuComManager.sendCmd(cpuCommand);
    }

    public boolean isDoorOpen() {
        boolean result = (getCurrentState() == IDoorStateListener.DOOR_OPENED);
        CommonLog.d(LibOtaCommonLog.LogID.DOOR_STATE_HANDLER, "Door is " + (result ? "open" :"closed" ));
        return result;
    }

    public int getCurrentState() {
        return mCurrentState;
    }

    private boolean matchResponse(final CpuCommand response) {
        return response.cmd == CMD
                && response.subCmd == NOTIFICATION_SUBCMD
                && response.data.length == DATA_SIZE;
    }

    @Override
    public void onReceiveCmd(CpuCommand response) {
        if (matchResponse(response) && mCurrentState != response.data[STATE_POSITION]) {
            mCurrentState = response.data[STATE_POSITION];
            mDoorListener.onDoorStateChanged(mCurrentState);
        }
    }
}
