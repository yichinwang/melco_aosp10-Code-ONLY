/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doReturn;

import android.net.wifi.ScanResult;
import android.net.wifi.WifiManager;

import java.util.ArrayList;
import java.util.List;

public class REF_22652_WifiGetScanResult extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private WifiManager mWifiManager;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mWifiManager = getCmsContext().getAndroidService(WifiManager.class);
    }

    public void testGetScanResults() {
        List<ScanResult> scanResultList = generateScanResults(3);
        doReturn(scanResultList).when(mWifiManager).getScanResults();
        assertSame(scanResultList, mCmsBinder.getScanResults());
    }

    public void testGetScanResultsEmptyList() {
        List<ScanResult> scanResultList = generateScanResults(0);
        doReturn(scanResultList).when(mWifiManager).getScanResults();
        assertSame(scanResultList, mCmsBinder.getScanResults());
    }

    private List<ScanResult> generateScanResults(int count) {
        List<ScanResult> scanResultList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            scanResultList.add(new ScanResult());
        }
        return scanResultList;
    }
}
