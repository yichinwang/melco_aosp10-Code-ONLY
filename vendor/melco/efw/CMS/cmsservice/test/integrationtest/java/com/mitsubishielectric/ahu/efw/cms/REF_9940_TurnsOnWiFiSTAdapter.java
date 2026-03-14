/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IOffModeCallback;

import org.mockito.ArgumentCaptor;

import java.util.List;

public class REF_9940_TurnsOnWiFiSTAdapter extends BaseOnAppStartIntegrationTest {

    @Override
    protected void setUp() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        super.setUp();
    }

    public void testTurnOnWirelessByDirectCall() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        LockableCmsCallback cb = mock(LockableCmsCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().turnOnWireless(cb);

        verify(cb, timeout(100).times(3)).onFinish(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_ADAPTER_ENABLED));

        assertEquals("true",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOnWirelessByOnAppStart() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        getCmsContext().getLocalService(IWifiManager.class).onAppStart();

        assertEquals("true",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOnWirelessAdapterError() {
        getWifiManagerRepr().setWifiEnabledResult(WifiManager.WIFI_STATE_UNKNOWN);

        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        LockableCmsCallback cb = mock(LockableCmsCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().turnOnWireless(cb);

        verify(cb, timeout(100).times(3)).onFinish(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_ACTION_ERROR));

        assertEquals("true",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOnWirelessApStaEnabled() {
        getWifiManagerRepr().setWifiEnabledResult(WifiManager.WIFI_STATE_UNKNOWN);

        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        LockableCmsCallback cb = mock(LockableCmsCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().turnOnWireless(cb);

        verify(cb, timeout(100).times(3)).onFinish(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_ACTION_ERROR));

    }

    public void testTurnOnWirelessInOffMode() {
        getCmsContext().setSystemProperty("persist.vendor.sta_allowed", "false");

        IOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);

        TestCmsCallback cb = new TestCmsCallback(1);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> capturedResults = cb.getResults(0);
        assertTrue(capturedResults.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        assertEquals("false",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
        assertEquals("enabled",
                getCmsContext().getSharedPreferences().getString(".cms.off_mode.ap.state", ""));
    }

}
