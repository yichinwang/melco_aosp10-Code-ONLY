/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCS_SETWIFIONOFF;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

public final class PNetWiFiCommandSender implements IWiFiCommandSender {

    private final ICpuComSender mCpuComSender;

    public PNetWiFiCommandSender(ICpuComSender cpuComSender) {
        mCpuComSender = cpuComSender;
    }

    @Override
    public boolean setWifiOnOff(boolean on) {
        MLog.i(TBM_FUNCTION_ID, WFCS_SETWIFIONOFF,
                "PNetWiFiCommandSender: Invoke setWifiOnOff to " + on);
        mCpuComSender.sendCommand(new PNetGlobLtmCommand(on));
        return true;
    }
}
