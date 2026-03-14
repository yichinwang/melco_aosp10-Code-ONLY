/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doReturn;

import android.net.wifi.WifiManager;

public class REF_22649_WifiStartScan extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private WifiManager mManager;

    @Override
    protected void setUp() {
        super.setUp();
        mManager = getCmsContext().getAndroidService(WifiManager.class);
        mCmsBinder = getCmsBinder();
    }

    public void testStartScanTrue() {
        doReturn(true).when(mManager).startScan();
        assertTrue(mCmsBinder.startScan());
    }

    public void testStartScanFalse() {
        doReturn(false).when(mManager).startScan();
        assertFalse(mCmsBinder.startScan());
    }
}
