/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/*
 * This class is for static generation of WiFi SSID Get VCPU Command
 * As this is the 'get' command it contains no payload
 */
public class WiFiSsidGettingRequest {

    private static final int TBM_CMD_ID = 0x40;
    private static final int TBM_SUBCMD_ID = 0x0A;

    private WiFiSsidGettingRequest() {
    }

    public static CpuCommand getWiFiSSIDGetCommand() {
        CpuCommand ssidCommand = new CpuCommand();
        ssidCommand.cmd = TBM_CMD_ID;
        ssidCommand.subCmd = TBM_SUBCMD_ID;
        return ssidCommand;
    }
}
