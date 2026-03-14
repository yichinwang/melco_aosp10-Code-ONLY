/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

/**
 * This class is for static generation of WiFi SSID Set VCPU Command
 *
 * For ATL_MI: It calculates the number of frames (8 bytes each) needed to transfer SSID string,
 * sets it as the first byte in payload, converts the passed SSID to bytes, padding the last frame
 * with zeros if needed.
 *
 * For ATL_HI: The SSID is transferred in 54 byte CAN signal from TBM and V-CPU forward
 * it to M-CPU without any change. The actual SSID size is less than 32 byte and remaining data
 * is padded with NULL.
 */
final class WiFiSsidSettingRequest {

    private static final int TBM_CMD_ID = 0x40;
    private static final int TBM_SUBCMD_ID_ATL_MI = 0x0B;
    private static final int TBM_SUBCMD_ID_ATL_HI = 0x0C;
    private static final int ATL_HI_SET_SSID_FRAME_SIZE = 54;

    private WiFiSsidSettingRequest() {
    }

    static CpuCommand getWiFiSSIDSetCommand(String ssid, EArchitectureType archType) {
        CpuCommand ssidCommand;
        switch (archType) {
            case ATL_MI:
            case PNET:
                ssidCommand = getAtlMiWifiSsidSettingCommand(ssid);
                break;
            case ATL_HI:
                ssidCommand = getAtlHiWifiSsidSettingCommand(ssid);
                break;
            default:
                throw new IllegalArgumentException("Unsupported architecture");
        }
        return ssidCommand;
    }

    private static CpuCommand getAtlMiWifiSsidSettingCommand(String ssid) {
        CpuCommand command = new CpuCommand();
        command.cmd = TBM_CMD_ID;
        command.subCmd = TBM_SUBCMD_ID_ATL_MI;
        int octets = (ssid.length() / 7);
        int framesCount = ssid.length() % 7 == 0 ? octets : octets + 1;
        int dataSize;
        if (ssid.length() != 0) {
            dataSize = framesCount * 7 + 1;
        } else {
            dataSize = 8;
            framesCount = 1;
        }
        command.data = new byte[dataSize];
        command.data[0] = (byte) framesCount;
        for (int i = 1; i < dataSize; i++) {
            command.data[i] = i < ssid.length() + 1 ? (byte) (0xFF & (int) ssid.charAt(i - 1)) : 0;
        }
        return command;
    }

    private static CpuCommand getAtlHiWifiSsidSettingCommand(String ssid) {
        CpuCommand command = new CpuCommand();
        command.cmd = TBM_CMD_ID;
        command.subCmd = TBM_SUBCMD_ID_ATL_HI;
        command.data = new byte[ATL_HI_SET_SSID_FRAME_SIZE];
        byte[] ssidData = ssid.getBytes();
        System.arraycopy(ssidData, 0, command.data, 0, ssidData.length);
        return command;
    }
}
