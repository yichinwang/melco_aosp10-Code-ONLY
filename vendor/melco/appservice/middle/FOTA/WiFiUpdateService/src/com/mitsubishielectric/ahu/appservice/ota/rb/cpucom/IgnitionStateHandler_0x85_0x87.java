/*
 * COPYRIGHT (C) 2018, 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * {@link IgnitionStateHandler_0x85_0x87} realizes {@link ICpuComServiceListener} for Ignition state and calls
 * {@link IIgnitionStateListener}, when state was changed.
 */
public final class IgnitionStateHandler_0x85_0x87 extends ICpuComServiceListener.Stub {
    // Change of state      Change of the following data
    // Frequency            15 seconds cycle if there is no data change
    // Notice demand        INTERACTION status request
    private static final int CMD = 0x85;
    private static final int REQUEST_SUBCMD = 0x07;
    private static final int NOTIFICATION_SUBCMD = 0x87;
    private static final int DATA_SIZE = 5;
    private static final int STATE_POSITION = 0;
    private int mCurrentState = IIgnitionStateListener.IGNITION_INITIAL;
    private IIgnitionStateListener mIgnitionListener;

    public IgnitionStateHandler_0x85_0x87(IIgnitionStateListener listener) {
        mIgnitionListener = listener;
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(cpucomBinder);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        CpuCommand cpuCommand = new CpuCommand();
        // Subscribe for BH_BCM1 status notification[85,87]
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD;
        cpuComManager.subscribeCB(cpuCommand, this);
        cpuCommand.subCmd = REQUEST_SUBCMD;
        cpuComManager.sendCmd(cpuCommand);
    }

    private boolean matchResponse(final CpuCommand response) {
        return response.cmd == CMD
                && response.subCmd == NOTIFICATION_SUBCMD
                && response.data.length == DATA_SIZE;
    }

    public synchronized void onReceiveCmd(CpuCommand response) {
        if (matchResponse(response)) {
            final int newState = response.data[STATE_POSITION];
            if (mCurrentState != newState ) {
                mCurrentState = newState;
                mIgnitionListener.onIgnition(mCurrentState);
                OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "IgnitionStateHandler: onReceiveCmd: [85,87] newState: " + newState);
            }
        }
    }
}
