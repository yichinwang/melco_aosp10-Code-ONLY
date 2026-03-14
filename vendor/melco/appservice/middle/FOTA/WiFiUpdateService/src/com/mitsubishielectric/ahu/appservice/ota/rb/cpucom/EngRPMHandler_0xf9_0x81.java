/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

/**
 * {@link EngRPMHandler_0xf9_0x81} realizes {@link ICpuComServiceListener} for Ignition state and calls
 * {@link IEngineRPMListener}, when state was changed.
 */
public final class EngRPMHandler_0xf9_0x81 extends ICpuComServiceListener.Stub {
    private static final int CMD = 0xf9;
    private static final int NOTIFICATION_SUBCMD = 0x81;
    private static final int DATA_SIZE = 3;
    private static final int HIGH_SPEED_INDEX = 0;
    private static final int LOW_SPEED_INDEX = 1;
    private IEngineRPMListener mIgnitionListener;

    public EngRPMHandler_0xf9_0x81(IEngineRPMListener listener) {
        mIgnitionListener = listener;
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(cpucomBinder);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD;
        cpuComManager.subscribeCB(cpuCommand, this);
    }

    private boolean matchResponse(final CpuCommand response) {
        return response.cmd == CMD
                && response.subCmd == NOTIFICATION_SUBCMD
                && response.data.length == DATA_SIZE;
    }

    public synchronized void onReceiveCmd(CpuCommand response) {
        if (matchResponse(response)) {
            final int newSpeed = (response.data[HIGH_SPEED_INDEX] & 0xFF) << 8
                    | (response.data[LOW_SPEED_INDEX] & 0xff);
            mIgnitionListener.onSpeedChanged(newSpeed);
        }
    }
}
