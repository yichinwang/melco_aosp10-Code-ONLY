/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_23168_TurnsOnApBySetCapability extends BaseOnAppStartIntegrationTest {

    public void testTurnOnWirelessBySetWifiCarplayCapability() {
        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
        DeviceInformation dev = getCmsBinder().createDevice();
        getCmsBinder().setCapability(dev.getId(), DeviceCapability.CAP_WIFI_CARPLAY);

        assertEquals(WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
        String prop = getCmsContext().getSystemProperty("persist.vendor.ap_allowed");
        assertEquals("true", prop);
    }

    public void testTurnOnWirelessBySetWifiAndroidAutoCapability() {
        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
        DeviceInformation dev = getCmsBinder().createDevice();
        getCmsBinder().setCapability(dev.getId(), DeviceCapability.CAP_WIFI_ANDROIDAUTO);

        assertEquals(WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
        String prop = getCmsContext().getSystemProperty("persist.vendor.ap_allowed");
        assertEquals("true", prop);
    }

}
