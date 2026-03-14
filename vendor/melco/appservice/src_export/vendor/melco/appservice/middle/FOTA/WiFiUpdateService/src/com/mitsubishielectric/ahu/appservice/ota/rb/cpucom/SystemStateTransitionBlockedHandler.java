/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */
package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.IBinder;

import com.mitsubishielectric.ahu.appservice.ota.common.CommonLog;
import com.mitsubishielectric.ahu.appservice.ota.common.LibOtaCommonLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

import java.util.Arrays;

/**
 * Handle VPCU notifications about blocked system state transitions.
 * This notification [0x85 0x92] doesnt require request command.
 * TODO This class must extends GenericHandler in order to unify all handlers
 */
public class SystemStateTransitionBlockedHandler extends ICpuComServiceListener.Stub {
    private static final int CMD = 0x85;
    private static final int NOTIFICATION_SUBCMD = 0x92;
    private static final int DATA_SIZE = 2;

    private IGenericVCPUNotificationListener mNotificationListener;

    private byte[] mLastNotificationData;

    public SystemStateTransitionBlockedHandler(IGenericVCPUNotificationListener listener) {
        mNotificationListener = listener;
        mLastNotificationData = null;
        IBinder cpucomBinder = ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE);
        CpuComManager.setBinder(cpucomBinder);
        CpuComManager cpuComManager = CpuComManager.getInstance();
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD;
        cpuComManager.subscribeCB(cpuCommand, this);
    }

    /**
     * Get raw byte array from the last notification command.
     * Can return <code>null</code> if first notification still didnt come.
     */
    public byte[] getLastNotificationData() {
        return mLastNotificationData;
    }

    private boolean matchNotification(final CpuCommand notification) {
        return notification.cmd == CMD
                && notification.subCmd == NOTIFICATION_SUBCMD
                && notification.data.length == DATA_SIZE;
    }

    @Override
    public void onReceiveCmd(CpuCommand notification) {
        if (matchNotification(notification)) {
            OtaLog.d(OtaWifiRBUpdateLog.LogID.WIFI_GENERAL, "Got blocked state transition: " + Arrays.toString(notification.data));
            mNotificationListener.onVCPUNotificationReceived(notification.data);
        }
    }
}
