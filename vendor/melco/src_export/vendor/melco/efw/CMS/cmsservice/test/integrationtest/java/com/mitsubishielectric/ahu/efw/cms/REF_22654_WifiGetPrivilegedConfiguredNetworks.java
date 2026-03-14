/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.Mockito.doReturn;

import android.net.wifi.WifiConfiguration;
import android.net.wifi.WifiManager;

import java.util.ArrayList;
import java.util.List;

public class REF_22654_WifiGetPrivilegedConfiguredNetworks extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private WifiManager mManager;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mManager = getCmsContext().getAndroidService(WifiManager.class);
    }

    public void testPrivilegedGetConfiguredNetworks() {
        List<WifiConfiguration> wifiConfigurationList = generateConfigurations(3);
        doReturn(wifiConfigurationList).when(mManager).getPrivilegedConfiguredNetworks();
        assertSame(wifiConfigurationList, mCmsBinder.getPrivilegedConfiguredNetworks());
    }

    public void testGetPrivilegedConfiguredNetworksEmptyList() {
        List<WifiConfiguration> wifiConfigurationList = generateConfigurations(0);
        doReturn(wifiConfigurationList).when(mManager).getPrivilegedConfiguredNetworks();
        assertSame(wifiConfigurationList, mCmsBinder.getPrivilegedConfiguredNetworks());
    }

    private List<WifiConfiguration> generateConfigurations(int count) {
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            wifiConfigurationList.add(new WifiConfiguration());
        }
        return wifiConfigurationList;
    }
}
