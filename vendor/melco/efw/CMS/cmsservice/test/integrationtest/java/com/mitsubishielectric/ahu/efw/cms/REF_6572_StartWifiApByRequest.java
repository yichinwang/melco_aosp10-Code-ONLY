/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.lib.cms.CmsListenerAdapter;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_6572_StartWifiApByRequest extends BaseOnAppStartIntegrationTest {

    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();
    private DeviceInformation mDevice;
    private CmsListenerAdapter mListener;

    @Override
    protected void setUp() {
        super.setUp();
        mListener = mock(CmsListenerAdapter.class);
        getCmsBinder().registerListener(mListener);
        mDevice = getCmsBinder().createDevice();
        mDevice.setCapability(CAP_WIFI_CARPLAY);
    }

    public void testStartWifiApWithIncorrectCapability() {
        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, "");
        assertEquals(Constants.BAND_IS_NOT_ALLOWED, result);
    }

    public void testStartWifiApWithCarplay5GHz() throws RemoteException {
        getCmsContext().setSystemProperty("persist.vendor.ap_allowed", "true");

        getCmsContext().getSharedPreferences().edit()
                .putString(CmsUtils.WIFI_PRESHARED_KEY, "f6f7961d-7e22-42ef-91e5-5641de250142")
                .apply();

        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(Constants.SUCCESS_STATUS, result);

        int state = getWifiManagerRepr().getWifiApState();
        assertEquals(WifiManager.WIFI_AP_STATE_ENABLED, state);

        verify(mListener, timeout(500))
                .notifyWifiApInfo(any(), eq(WifiManager.WIFI_AP_STATE_ENABLED));

        WifiConfiguration config = getWifiManagerRepr().getWifiApConfig();
        assertEquals(WifiManager.WIFI_FREQUENCY_BAND_5GHZ, config.apBand);
        assertEquals("Uconnect-66366637", config.SSID);
    }

    public void testStartWifiApWithCarplay5GHzIfApIsNotAllowed() throws RemoteException {
        getCmsContext().setSystemProperty("persist.vendor.ap_allowed", null);
        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(Constants.SUCCESS_STATUS, result);

        int state = getWifiManagerRepr().getWifiApState();
        assertEquals(WifiManager.WIFI_AP_STATE_DISABLED, state);

        verify(mListener, never()).notifyWifiApInfo(any(), anyInt());
    }

    public void testSwitchWiFiAdaptersInActiveOffMode() {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(STATUS_ONHOLD_DUE_TO_OFF_MODE, result);
    }

    public void testSwitchWiFiApWiredCarplayActive() {
        getCmsBinder().createDevice().setCapabilityState(CAP_CARPLAY, ACTIVE);
        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(REJECT_AP_ON_DURING_WIRED_PROJECTION, result);
    }

    public void testSwitchWiFiApNoWirelessDevice() {
        getCmsBinder().removeDevice(mDevice.getId());
        int result = getCmsBinder().setupWifiApWithMode(Constants.WIFI_5HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY, result);
    }

    @Override
    protected void tearDown() throws Exception {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
        getCmsBinder().unregisterListener(mListener);
        mListener = null;
        super.tearDown();
    }
}
