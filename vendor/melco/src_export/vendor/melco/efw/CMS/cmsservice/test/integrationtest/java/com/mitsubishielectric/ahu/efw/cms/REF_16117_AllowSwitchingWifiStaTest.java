/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_STA_ALLOWED;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

public class REF_16117_AllowSwitchingWifiStaTest extends BaseOnAppStartIntegrationTest {

    private final SystemPropertyListener mListener = mock(SystemPropertyListener.class);

    @Override
    protected void setUp() {
        super.setUp();
        getCmsContext().subscribeSystemProperties(mListener);
    }

    public void testAllowSwitchingWifiSta() throws RemoteException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        WifiModeInfo info = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA, 0, 0, 0);
        getCmsBinder().requestSwitchWifiAdapters(info, cb);
        verify(mListener, timeout(50).times(1))
                .onChanged(PERSIST_VENDOR_STA_ALLOWED, Boolean.FALSE.toString(), null);
        assertEquals(Boolean.FALSE.toString(),
                getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        info = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA, WifiModeInfo.FLAG_WIFI_STA, 0, 0);
        getCmsBinder().requestSwitchWifiAdapters(info, cb);
        verify(mListener, timeout(50).times(1)).onChanged(PERSIST_VENDOR_STA_ALLOWED,
                Boolean.TRUE.toString(),
                Boolean.FALSE.toString());
        assertEquals(Boolean.TRUE.toString(),
                getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }

    public void testAllowSwitchingWifiStaWithEnabledOffMode() throws RemoteException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        WifiModeInfo info = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA, 0, 0, 0);
        getCmsBinder().requestSwitchWifiAdapters(info, cb);
        verify(mListener, timeout(50).times(1))
                .onChanged(PERSIST_VENDOR_STA_ALLOWED, Boolean.FALSE.toString(), null);
        assertEquals(Boolean.FALSE.toString(),
                getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));

        getCmsContext().getSharedPreferences().edit().putString(OFF_MODE_STATE_PREF,
                OFF_MODE_STATE_VALUE_ENABLED).apply();

        info = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA, WifiModeInfo.FLAG_WIFI_STA, 0, 0);
        getCmsBinder().requestSwitchWifiAdapters(info, cb);
        verify(mListener, timeout(50).times(1))
                .onChanged(PERSIST_VENDOR_STA_ALLOWED, Boolean.FALSE.toString(), null);
        assertEquals(Boolean.FALSE.toString(),
                getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }
}
