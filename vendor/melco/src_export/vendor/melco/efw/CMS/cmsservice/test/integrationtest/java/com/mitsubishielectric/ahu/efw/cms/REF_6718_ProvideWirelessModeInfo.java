/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import java.util.List;

import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.*;

public class REF_6718_ProvideWirelessModeInfo extends
        BaseOnAppStartIntegrationTest{

    public void testBluetoothStatesAndPermissions() {
        boolean result = getCmsBinder().switchBtMode(MODE_BT_ALL.getMask(), true);
        assertTrue(result);
        WirelessModeInfo info = getCmsBinder().getWirelessMode();
        int isEnabled = info.getEnabled();
        int permissions = info.getPermissions();
        List<WirelessModeInfo.WirelessMode> modeList =
                WirelessModeInfo.WirelessMode.getModes(isEnabled);
        assertTrue(modeList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));
        List<WirelessModeInfo.WirelessMode> permissionsList =
                WirelessModeInfo.WirelessMode.getModes(permissions);
        assertTrue(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));

    }

    public void testWifiApStatesAndPermissions() {
        getCmsBinder().createDevice().setCapability(
                DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_AP.getMask(), true);
        assertTrue(result);
        WirelessModeInfo info = getCmsBinder().getWirelessMode();
        int isEnabled = info.getEnabled();
        int permissions = info.getPermissions();
        List<WirelessModeInfo.WirelessMode> modeList =
                WirelessModeInfo.WirelessMode.getModes(isEnabled);
        assertTrue(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));
        List<WirelessModeInfo.WirelessMode> permissionsList =
                WirelessModeInfo.WirelessMode.getModes(permissions);
        assertTrue(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));
    }

    public void testWifiStaStatesAndPermissions() {
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_STA.getMask(), true);
        assertTrue(result);
        WirelessModeInfo info = getCmsBinder().getWirelessMode();
        int isEnabled = info.getEnabled();
        int permissions = info.getPermissions();
        List<WirelessModeInfo.WirelessMode> modeList =
                WirelessModeInfo.WirelessMode.getModes(isEnabled);
        assertTrue(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(modeList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
        List<WirelessModeInfo.WirelessMode> permissionsList =
                WirelessModeInfo.WirelessMode.getModes(permissions);
        assertTrue(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_STA));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_BT_ALL));
        assertFalse(permissionsList.contains(WirelessModeInfo.WirelessMode.MODE_WIFI_AP));
    }
}
