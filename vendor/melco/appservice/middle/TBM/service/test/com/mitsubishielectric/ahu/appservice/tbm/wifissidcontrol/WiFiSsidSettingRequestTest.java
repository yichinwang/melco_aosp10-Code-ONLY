/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.wifissidcontrol;

import com.mitsubishielectric.ahu.appservice.tbm.configprovider.EArchitectureType;
import com.mitsubishielectric.ahu.efw.lib.cpucomservice.CpuCommand;

import org.junit.Test;

import static org.junit.Assert.*;

public class WiFiSsidSettingRequestTest {

    private static final int TBM_CMD_ID = 0x40;
    private static final int TBM_SUBCMD_ID_ATL_MI = 0x0B;
    private static final int TBM_SUBCMD_ID_ATL_HI = 0x0C;
    private static final int ATL_HI_SSID_FRAME_SIZE = 54;
    private static final String NULL_SSID = "";
    private static final String SHORT_SSID = "Ucon-123";
    private static final String LONG_SSID = "Uconnect12345678";
    private static final byte[] NULL_SSID_DATA = {'\1', '\0', '\0', '\0', '\0', '\0', '\0', '\0'};
    private static final byte[] SHORT_SSID_DATA = {'\2', 'U', 'c', 'o', 'n', '-', '1', '2', '3',
            '\0', '\0', '\0', '\0', '\0', '\0'};
    private static final byte[] LONG_SSID_DATA_ATL_MI = {
            '\3', 'U', 'c', 'o', 'n', 'n', 'e', 'c', 't',
            '1', '2', '3', '4', '5', '6', '7', '8', '\0', '\0', '\0', '\0', '\0'};
    private static final byte[] LONG_SSID_DATA_ATL_HI = {
            'U', 'c', 'o', 'n', 'n', 'e', 'c', 't',
            '1', '2', '3', '4', '5', '6', '7', '8',
            '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0',
            '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0',
            '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0',
            '\0', '\0', '\0', '\0', '\0', '\0', '\0', '\0',
            '\0', '\0', '\0', '\0', '\0', '\0'};

    @Test
    public void getWiFishortSSIDSetCommandAtlMi() {
        CpuCommand shortSsidCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                SHORT_SSID, EArchitectureType.ATL_MI);
        assertEquals(TBM_CMD_ID, shortSsidCommand.cmd);
        assertEquals(TBM_SUBCMD_ID_ATL_MI, shortSsidCommand.subCmd);
        assertArrayEquals(SHORT_SSID_DATA, shortSsidCommand.data);
    }

    @Test
    public void getWiFiLongSSIDSetCommandAtlMi() {
        CpuCommand longSsidCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                LONG_SSID, EArchitectureType.ATL_MI);
        assertEquals(TBM_CMD_ID, longSsidCommand.cmd);
        assertEquals(TBM_SUBCMD_ID_ATL_MI, longSsidCommand.subCmd);
        assertArrayEquals(LONG_SSID_DATA_ATL_MI, longSsidCommand.data);
    }

    @Test
    public void getWiFiNullSSIDSetCommandAtlMi() {
        CpuCommand nullSsidCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                NULL_SSID, EArchitectureType.ATL_MI);
        assertEquals(TBM_CMD_ID, nullSsidCommand.cmd);
        assertEquals(TBM_SUBCMD_ID_ATL_MI, nullSsidCommand.subCmd);
        assertArrayEquals(NULL_SSID_DATA, nullSsidCommand.data);
    }

    @Test
    public void getWifiSsidSetCommandAtlHi() {
        CpuCommand ssidCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                LONG_SSID, EArchitectureType.ATL_HI);
        assertEquals(TBM_CMD_ID, ssidCommand.cmd);
        assertEquals(TBM_SUBCMD_ID_ATL_HI, ssidCommand.subCmd);
        assertEquals(ATL_HI_SSID_FRAME_SIZE, ssidCommand.data.length);
        assertArrayEquals(LONG_SSID_DATA_ATL_HI, ssidCommand.data);
    }

    @Test
    public void getWifiSsidSetCommandAtlHiEmptySsid() {
        CpuCommand ssidCommand = WiFiSsidSettingRequest.getWiFiSSIDSetCommand(
                NULL_SSID, EArchitectureType.ATL_HI);
        byte[] expected = new byte[ATL_HI_SSID_FRAME_SIZE];
        assertEquals(TBM_CMD_ID, ssidCommand.cmd);
        assertEquals(TBM_SUBCMD_ID_ATL_HI, ssidCommand.subCmd);
        assertEquals(ATL_HI_SSID_FRAME_SIZE, ssidCommand.data.length);
        assertArrayEquals(expected, ssidCommand.data);
    }

    @Test(expected = IllegalArgumentException.class)
    public void getWifiSsidSetCommandInvalidArchitecture() {
        WiFiSsidSettingRequest.getWiFiSSIDSetCommand(LONG_SSID, EArchitectureType.ATL_LO);
    }
}
