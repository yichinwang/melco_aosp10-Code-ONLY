/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ACCESS_MELCO_CMS_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import org.mockito.ArgumentCaptor;

import java.util.List;

public class REF_16070_SetApOffDirectly extends BaseOnAppStartIntegrationTest {

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
    }

    public void testTurnOffWireless() throws RemoteException {

        getWifiManagerRepr().notifyWifiApState(WIFI_AP_STATE_ENABLED);
        getWifiManagerRepr().setWifiApState(WIFI_AP_STATE_ENABLED);

        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, 0);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onApStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_DISABLED));

        assertEquals("true",
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOffWirelessPropertyOff() throws RemoteException {

        getWifiManagerRepr().notifyWifiApState(WIFI_AP_STATE_ENABLED);
        getWifiManagerRepr().setWifiApState(WIFI_AP_STATE_ENABLED);

        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, 0, FLAG_WIFI_AP, 0);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onApStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_DISABLED));

        assertEquals("false",
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOffWirelessNoAction() throws RemoteException {
        turnOnWifiAp();
        SystemPropertyListener listener = mock(SystemPropertyListener.class);
        getCmsContext().subscribeSystemProperties(listener);

        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, 0, 0, 0);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(listener, timeout(100).times(1))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, "false", "true");
        assertEquals("false",
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));

        getCmsContext().unsubscribeSystemProperties(listener);
    }

    public void testTurnOffWirelessAlreadyDisabled() throws RemoteException {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, 0, FLAG_WIFI_AP, 0);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(1000).times(1)).onApStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_DISABLED));

        assertEquals("false",
                getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOffWirelessInActiveOffMode() throws RemoteException {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, 0);

        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onApStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
    }

    public void testTurnOffWirelessWhenPermissionIsDenied() {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, 0);
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class, () -> getCmsBinder().requestSwitchWifiAdapters(info,
                mock(IWifiModeCallback.class)));
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
        super.tearDown();
    }

    private void turnOnWifiAp() throws RemoteException {
        DeviceInformation dev = getCmsBinder().createDevice();
        dev.setCapability(DeviceCapability.CAP_WIFI_CARPLAY);

        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().turnOnWireless(callback);

        verify(callback, timeout(500)).onFinish(eq(WIFI_AP_ENABLED));
        getCmsBinder().removeDevice(dev.getId());
    }
}
