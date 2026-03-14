/*
 *  COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.ota.rb.cpucom;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.appservice.ota.common.MelcoPL;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComException;
import com.mitsubishielectric.ahu.appservice.ota.common.cpucom.CpuComHelper;
import com.mitsubishielectric.ahu.appservice.ota.common.updater.vcpu.CpuNotificationTask;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.OtaWifiRBUpdateLog;
import com.mitsubishielectric.ahu.appservice.ota.rb.scheduler.InteractiveClockManager;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.FOTAStateMachine;
import com.mitsubishielectric.ahu.appservice.ota.rb.sm.SMMessage;
import com.mitsubishielectric.ahu.efw.lib.common.Const;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuComManager;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.ICpuComServiceListener;
import com.mitsubishielectric.ahu.efw.lib.extendedservicemanager.ExtSrvManager;

public class OutsideRTCListener extends ICpuComServiceListener.Stub {

    public static final int STATE_PLAUSIBLE = 0x02;
    public static final int STATE_NEW = 0x03;
    public static final int STATE_POSITION = 0x07;
    private static final int CMD = 0xA2;
    private static final int NOTIFICATION_SUBCMD_0x80 = 0x80;
    private static final int NOTIFICATION_SUBCMD_0x82 = 0x82;
    private static final int REQUEST_SUBCMD_0x00      = 0x00;

    private FOTAStateMachine mFOTAStateMachine;

    public OutsideRTCListener(FOTAStateMachine stateMachine) {
        mFOTAStateMachine = stateMachine;
        CpuComManager.setBinder(ExtSrvManager.getInstance().getService(Const.CPU_COM_SERVICE));
    }

    public void subscribeOutsideRTCSetResponse() {
        CpuCommand cpuCommand = new CpuCommand();
        cpuCommand.cmd = CMD;
        cpuCommand.subCmd = NOTIFICATION_SUBCMD_0x82;
        CpuComManager.getInstance().subscribeCB(cpuCommand, this);
        OtaLog.w(OtaWifiRBUpdateLog.LogID.US_SCHEDULE_UPDATE_STR, "Subscribe for \"OutSideRTC Set response\" " + cpuCommand.toString());
    }

    public CpuCommand getCurrentRTCTime() {
        CpuCommand result = null;
        CpuComHelper cpuComHelper = new CpuComHelper();
        CpuCommand sendCpuCommand = cpuComHelper.createCpuCommand(CMD, REQUEST_SUBCMD_0x00);
        CpuCommand responseCpuCommand = cpuComHelper.createCpuCommand(CMD, NOTIFICATION_SUBCMD_0x80);
        try {
            CpuNotificationTask task = new CpuNotificationTask(sendCpuCommand, responseCpuCommand);
            result = cpuComHelper.doWithRetry(task, "OutSideRTC Get response", 0, 0);
            OtaLog.w(OtaWifiRBUpdateLog.LogID.US_SCHEDULE_UPDATE_STR,
                    "Current RTC str: " + MelcoPL.byteToHexadecimalSTR(result.data) + ". Date: "
                            + MelcoPL.convertToString(InteractiveClockManager.convertRtcDate(result.data)));
        } catch (CpuComException e) {
            OtaLog.w(OtaWifiRBUpdateLog.LogID.US_CPU_COM_EXCEPTION, e.toString());
        }

        return result;
    }

    @Override
    public void onReceiveCmd(CpuCommand cpuCommand) throws RemoteException {
        if ((cpuCommand.cmd == CMD) && (cpuCommand.subCmd == NOTIFICATION_SUBCMD_0x82)) {
            if (cpuCommand.data[0] == 0x01) {
                mFOTAStateMachine.sendSMMessage(SMMessage.SM_MESSAGE_OUTSIDE_RTC_RESPONSE);
            }
        }
    }
}
