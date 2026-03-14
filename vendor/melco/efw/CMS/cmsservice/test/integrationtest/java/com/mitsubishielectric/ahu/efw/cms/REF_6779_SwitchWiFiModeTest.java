/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ACCESS_MELCO_CMS_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_NONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_WIFI_STA;

import static org.junit.jupiter.api.Assertions.assertThrows;

import android.content.SharedPreferences;
import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class REF_6779_SwitchWiFiModeTest extends BaseOnAppStartIntegrationTest {
    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testSwitchWiFiAdaptersEnableWithAutoTrue() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_ALL.getMask(), true);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_ENABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiAdaptersDisableWithAutoTrue() {
        boolean result = getCmsBinder().switchWifiMode(MODE_NONE.getMask(), true);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_DISABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiApAdapterEnableWithAutoTrue() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_AP.getMask(), true);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_DISABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiStaAdapterEnableWithAutoTrue() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_STA.getMask(), true);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_ENABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiAdaptersEnableWithAutoFalse() {
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_ALL.getMask(), false);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_DISABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiAdaptersInActiveOffMode() {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_ALL.getMask(), true);
        assertFalse(result);
    }

    public void testSwitchWiFiAdaptersEnableWithAutoTrueAlexaRejected() {
        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_ALL.getMask(), true);
        assertTrue(result);
        assertEquals(WifiManager.WIFI_STATE_ENABLED, getWifiManagerRepr().getWifiState());
        assertEquals(WifiManager.WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testSwitchWiFiApInActiveOffModeAndRestoreByForceWirelessEnable() {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));

        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_AP.getMask(), true);
        assertFalse(result);

        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_STA));
    }

    public void testSwitchWiFiStaInActiveOffModeAndRestoreByForceWirelessEnable() {
        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));

        boolean result = getCmsBinder().switchWifiMode(MODE_WIFI_STA.getMask(), true);
        assertFalse(result);

        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
    }

    public void testSwitchWiFiAdaptersWhenPermissionIsDenied() {
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class,
                () -> getCmsBinder().switchWifiMode(MODE_WIFI_ALL.getMask(), true));
    }

    @Override
    protected void tearDown() throws Exception {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
        super.tearDown();
    }
}
