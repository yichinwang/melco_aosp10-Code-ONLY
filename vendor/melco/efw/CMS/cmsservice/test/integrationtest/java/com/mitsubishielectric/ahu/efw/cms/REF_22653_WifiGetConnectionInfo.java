
/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 *  ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doReturn;

import android.net.wifi.WifiInfo;
import android.net.wifi.WifiManager;

public class REF_22653_WifiGetConnectionInfo extends BaseOnAppStartIntegrationTest {

    ConnectionManagementServiceImpl mCmsBinder;
    WifiManager mWifiManager;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mWifiManager = getCmsContext().getAndroidService(WifiManager.class);
    }

    public void testGetConnectionInfo() {
        WifiInfo wifiInfo = new WifiInfo();
        doReturn(wifiInfo).when(mWifiManager).getConnectionInfo();
        assertSame(wifiInfo, mCmsBinder.getConnectionInfo());
    }
}
