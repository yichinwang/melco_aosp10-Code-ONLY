/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_STA_ALLOWED;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.mocks.SystemPropertyListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;

public class REF_16114_RestrictSwitchingWifiStaTest extends BaseOnAppStartIntegrationTest {

    private final SystemPropertyListener mListener = mock(SystemPropertyListener.class);

    @Override
    protected void setUp() {
        super.setUp();
        getCmsContext().subscribeSystemProperties(mListener);
    }

    public void testRestrictSwitchingWifiSta() throws RemoteException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        WifiModeInfo info = new WifiModeInfo(WifiModeInfo.FLAG_WIFI_STA, 0, 0, 0);
        getCmsBinder().requestSwitchWifiAdapters(info, cb);
        verify(mListener, timeout(50).times(1))
                .onChanged(PERSIST_VENDOR_STA_ALLOWED, Boolean.FALSE.toString(), null);
        assertEquals(Boolean.FALSE.toString(),
                getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED));
    }
}
