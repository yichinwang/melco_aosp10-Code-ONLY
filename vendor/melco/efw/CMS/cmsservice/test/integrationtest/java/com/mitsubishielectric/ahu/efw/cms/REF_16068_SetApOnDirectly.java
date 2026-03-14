/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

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
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_AP_ON_DURING_WIRED_PROJECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.content.SharedPreferences;
import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

import org.mockito.ArgumentCaptor;

import java.util.List;

public class REF_16068_SetApOnDirectly extends BaseOnAppStartIntegrationTest {

    private final IWifiModeCallback mCb = mock(IWifiModeCallback.class);
    private final ArgumentCaptor<Integer> mCaptor = ArgumentCaptor.forClass(Integer.class);
    private final WifiModeInfo mInfo =
            new WifiModeInfo(FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP, FLAG_WIFI_AP);

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
    }

    public void testTurnOnWireless() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOnWirelessPropertyOff() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);

        SystemPropertyListener listener = mock(SystemPropertyListener.class);
        getCmsContext().subscribeSystemProperties(listener);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, 0, FLAG_WIFI_AP, FLAG_WIFI_AP);

        getCmsBinder().requestSwitchWifiAdapters(info, mCb);

        // Because we forbid to switch Wi-Fi AP, no response is returned.

        verify(listener, timeout(100).times(1))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, "false", "true");
        assertEquals("false", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        getCmsContext().unsubscribeSystemProperties(listener);
    }

    public void testTurnOnWirelessNoAction() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        SystemPropertyListener listener = mock(SystemPropertyListener.class);
        getCmsContext().subscribeSystemProperties(listener);
        WifiModeInfo info = new WifiModeInfo(FLAG_WIFI_AP, 0, 0, FLAG_WIFI_AP);

        getCmsBinder().requestSwitchWifiAdapters(info, mCb);

        verify(listener, timeout(100).times(1))
                .onChanged(PERSIST_VENDOR_AP_ALLOWED, "false", "true");

        assertEquals("false", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
        getCmsContext().unsubscribeSystemProperties(listener);
    }

    public void testTurnOnWirelessAlreadyEnabled() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        getWifiManagerRepr().setWifiState(WifiManager.WIFI_STATE_ENABLED);

        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_ENABLED));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOnWirelessError() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        getWifiManagerRepr().setApSequenceFail(true);

        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_AP_ACTION_ERROR));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOnWirelessInActiveOffMode() throws RemoteException {
        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();

        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
    }

    public void testTurnOnInActiveOffModeAndRestoreByForceWirelessEnable() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));

        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
    }

    public void testTurnOnWirelessActiveWiredCapability() throws RemoteException {
        getCmsBinder().createDevice().setCapability(CAP_WIFI_CARPLAY);
        getCmsBinder().createDevice().setCapabilityState(CAP_CARPLAY, ACTIVE);

        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(REJECT_AP_ON_DURING_WIRED_PROJECTION));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOnWirelessNoWirelessDevice() throws RemoteException {
        getCmsBinder().requestSwitchWifiAdapters(mInfo, mCb);

        verify(mCb, timeout(100)).onApStateChanged(mCaptor.capture());
        List<Integer> capturedResults = mCaptor.getAllValues();
        assertTrue(capturedResults.contains(REJECT_AP_ON_DUE_TO_NO_WIRELESS_CAPABILITY));

        assertEquals("true", getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED));
    }

    public void testTurnOnWirelessWhenPermissionIsDenied() {
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, false);

        assertThrows(SecurityException.class, () -> getCmsBinder().requestSwitchWifiAdapters(mInfo,
                mock(IWifiModeCallback.class)));
    }

    @Override
    protected void tearDown() throws Exception {
        getCmsContext().setAccessPermission(ACCESS_MELCO_CMS_WIFI, true);
        super.tearDown();
    }
}
