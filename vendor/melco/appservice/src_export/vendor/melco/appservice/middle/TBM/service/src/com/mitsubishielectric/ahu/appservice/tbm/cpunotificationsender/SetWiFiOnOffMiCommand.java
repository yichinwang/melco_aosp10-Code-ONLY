/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.cpunotificationsender;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;
import com.mitsubishielectric.ahu.appservice.tbm.ServiceInfoDataStorage;

/**
 * Small class which implements VCPU command for setting WiFi on/off
 */
public final class SetWiFiOnOffMiCommand extends CpuCommand {
    private static final int WIFI_SET_ON_OFF_CMD = 0x40;
    private static final int WIFI_SET_ON_OFF_SUBCMD = 0x02;

    public SetWiFiOnOffMiCommand(boolean on) {
        super(WIFI_SET_ON_OFF_CMD, WIFI_SET_ON_OFF_SUBCMD, new byte[] {
                ServiceInfoDataStorage.getCallRequest().getByte(),
                ServiceInfoDataStorage.getCallAction().getByte(),
                (byte) (on ? 1 : 0)
        });
    }
}
