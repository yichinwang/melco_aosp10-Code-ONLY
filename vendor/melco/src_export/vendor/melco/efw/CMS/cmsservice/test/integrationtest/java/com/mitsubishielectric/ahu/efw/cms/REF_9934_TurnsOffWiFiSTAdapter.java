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
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

import org.mockito.ArgumentCaptor;

import java.util.List;

public class REF_9934_TurnsOffWiFiSTAdapter extends BaseOnAppStartIntegrationTest {

    @Override
    protected void setUp() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_START_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        super.setUp();
    }

    public void testTurnOffWirelessByDirectCall() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        LockableCmsCallback cb = mock(LockableCmsCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().turnOffWireless(cb);

        verify(cb, timeout(100).times(3)).onFinish(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_ADAPTER_DISABLED));

        assertEquals("false",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOffWirelessByOnAppStop() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        getCmsContext().getLocalService(IWifiManager.class).onAppStop();

        assertEquals("false",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOffWirelessAdapterError() {
        getWifiManagerRepr().setWifiEnabledResult(WifiManager.WIFI_STATE_UNKNOWN);

        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        LockableCmsCallback cb = mock(LockableCmsCallback.class);
        ArgumentCaptor<Integer> captor = ArgumentCaptor.forClass(Integer.class);

        getCmsBinder().turnOffWireless(cb);

        verify(cb, timeout(500).times(3)).onFinish(captor.capture());
        List<Integer> capturedResults = captor.getAllValues();
        assertTrue(capturedResults.contains(WIFI_ACTION_ERROR));

        assertEquals("false",
                getCmsContext().getSystemProperty("persist.vendor.sta_allowed"));
    }

    public void testTurnOffWirelessWhenOffModeEnabled() throws RemoteException {
        IConnectionManagementServiceCallback callback =
                mock(IConnectionManagementServiceCallback.class);

        getCmsBinder().forceWirelessDisable(new TestOffModeCallback());
        getCmsBinder().turnOffWireless(callback);

        verify(callback, timeout(10)).onFinish(STATUS_ONHOLD_DUE_TO_OFF_MODE);
        assertEquals("disabled",
                getCmsContext().getSharedPreferences().getString(".cms.off_mode.sta.state", ""));
    }

}
