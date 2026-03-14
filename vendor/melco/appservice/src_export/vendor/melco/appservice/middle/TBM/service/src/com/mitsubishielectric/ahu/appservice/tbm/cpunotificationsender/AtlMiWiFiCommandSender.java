/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.appservice.tbm.cpucominteraction.ICpuComSender;
import com.mitsubishielectric.ahu.efw.lib.logdogcommonclasslib.MLog;

import java.util.Objects;

import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.TBM_FUNCTION_ID;
import static com.mitsubishielectric.ahu.appservice.tbm.TbmLogMsg.WFCS_SETWIFIONOFF;

/**
 * Implementation of setWifiOnOff sender for AtlMi architecture
 */
public final class AtlMiWiFiCommandSender implements IWiFiCommandSender {
    private final ICpuComSender mCpuComSender;

    public AtlMiWiFiCommandSender(ICpuComSender cpuComSender) {
        mCpuComSender = Objects.requireNonNull(cpuComSender, "CpuComSender can't be null");
    }

    @Override
    public boolean setWifiOnOff(boolean on) {
        MLog.i(TBM_FUNCTION_ID, WFCS_SETWIFIONOFF,
               "AtlMiWiFiCommandSender: Invoke setWifiOnOff to " + on);
        mCpuComSender.sendCommand(new SetWiFiOnOffMiCommand(on));

        return true;
    }
}
