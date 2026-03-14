/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.representation.android.WifiManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

public class REF_6573_StopWifiAp extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;
    private WifiManagerRepr mWifiManagerRepr;
    private CmsContextIntegration mContext;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mContext = getCmsContext();
        mContext.setSystemProperty("persist.vendor.ap_allowed", "true");
        mCmsBinder.registerListener(mListener);
        mWifiManagerRepr = getWifiManagerRepr();
        mContext.setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
    }

    public void testStopWifiApFromEnableState() throws RemoteException {
        assertEquals("enabled",
                mContext.getSharedPreferences().getString(".cms.off_mode.ap.state", "enabled"));
        prepareEnabledAp();

        mCmsBinder.stopWifiAp();
        Mockito.verify(mListener, Mockito.timeout(100)).notifyWifiApInfo(any(),
                eq(WIFI_AP_STATE_DISABLED));
    }

    public void testStopWifiApFromDisabledState() throws RemoteException {
        assertEquals(WIFI_AP_STATE_DISABLED, mWifiManagerRepr.getWifiApState());

        mCmsBinder.stopWifiAp();
        Mockito.verify(mListener, Mockito.timeout(100).times(0)).notifyWifiApInfo(any(),
                eq(WIFI_AP_STATE_DISABLED));
    }

    private void prepareEnabledAp() {
        mContext.setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        mCmsBinder.createDevice().setCapability(CAP_WIFI_CARPLAY);

        TestCmsCallback cb = new TestCmsCallback(3);
        mCmsBinder.turnOnWireless(cb);
        assertTrue(cb.getResults(1000).contains(WIFI_AP_ENABLED));
    }
}
