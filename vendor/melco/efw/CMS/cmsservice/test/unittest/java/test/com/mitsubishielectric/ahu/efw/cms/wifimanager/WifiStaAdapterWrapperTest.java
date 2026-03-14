/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;

import junit.framework.TestCase;

public class WifiStaAdapterWrapperTest extends TestCase {
    private WifiStaAdapterWrapper mWifiStaAdapterWrapper;
    private WifiManager mWifiManager;
    private ICmsContext mContext;

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mContext = spy(ICmsContext.class);
        mWifiManager = mock(WifiManager.class);
        mWifiStaAdapterWrapper = new WifiStaAdapterWrapper(mWifiManager);

        doAnswer(i -> mWifiManager).when(mContext).getAndroidService(WifiManager.class);
    }

    public void testDoSwitchEnable() {
        mWifiStaAdapterWrapper.doSwitch(true);
        verify(mWifiManager).setWifiEnabled(true);
    }

    public void testDoSwitchDisable() {
        mWifiStaAdapterWrapper.doSwitch(false);
        verify(mWifiManager).setWifiEnabled(false);
    }

    public void testGetState() {
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        assertEquals(AdapterState.ENABLED, mWifiStaAdapterWrapper.getState());
    }
}
