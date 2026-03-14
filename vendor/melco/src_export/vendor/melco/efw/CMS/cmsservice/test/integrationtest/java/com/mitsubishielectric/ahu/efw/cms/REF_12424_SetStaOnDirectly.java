/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue.SWITCH_STATE_ERROR;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_STA_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ACCESS_MELCO_CMS_WIFI;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_STA;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import org.mockito.ArgumentCaptor;

import java.util.List;

public class REF_12424_SetStaOnDirectly extends BaseOnAppStartIntegrationTest {

    public void testTurnOnWireless() throws RemoteException {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onStaStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(SWITCH_STATE_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessPropertyOff() throws RemoteException {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, 0, FLAG_WIFI_STA, FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onStaStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(SWITCH_STATE_ERROR));

        assertEquals("false", getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessNoAction() throws RemoteException {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        SystemPropertyListener listener = mock(SystemPropertyListener.class);
        getCmsContext().subscribeSystemProperties(listener);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, 0, 0, FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(listener, timeout(100).times(1))
                .onChanged(PERSIST_VENDOR_STA_ALLOWED, "false", null);
        assertEquals("false", getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        getCmsContext().unsubscribeSystemProperties(listener);
    }

    public void testTurnOnWirelessAlreadyEnabled() throws RemoteException {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        getWifiManagerRepr().setWifiState(WifiManager.WIFI_STATE_ENABLED);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onStaStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(SWITCH_STATE_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessError() throws RemoteException {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        getWifiManagerRepr().setStaSequenceFail(true);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onStaStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(SWITCH_STATE_ERROR));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testTurnOnWirelessInActiveOffMode() throws RemoteException {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA);
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();

        getCmsBinder().requestSwitchWifiAdapters(info, cb);

        verify(cb, timeout(100)).onStaStateChanged(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
    }

    public void testTurnOnWirelessWhenPermissionIsDenied() {
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_STA, FLAG_WIFI_STA, FLAG_WIFI_STA,
                FLAG_WIFI_STA);
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class, () -> getCmsBinder().requestSwitchWifiAdapters(info,
                mock(IWifiModeCallback.class)));
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
        super.tearDown();
    }
}
