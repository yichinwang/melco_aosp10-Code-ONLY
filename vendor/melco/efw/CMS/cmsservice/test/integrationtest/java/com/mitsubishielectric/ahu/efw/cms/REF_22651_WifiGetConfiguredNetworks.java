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

public class REF_22651_WifiGetConfiguredNetworks extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private WifiManager mManager;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mManager = getCmsContext().getAndroidService(WifiManager.class);
    }

    public void testGetConfiguredNetworks() {
        List<WifiConfiguration> wifiConfigurationList = generateConfigurations(3);
        doReturn(wifiConfigurationList).when(mManager).getConfiguredNetworks();
        assertSame(wifiConfigurationList, mCmsBinder.getConfiguredNetworks());
    }

    public void testGetConfiguredNetworksEmptyList() {
        List<WifiConfiguration> wifiConfigurationList = generateConfigurations(0);
        doReturn(wifiConfigurationList).when(mManager).getConfiguredNetworks();
        assertSame(wifiConfigurationList, mCmsBinder.getConfiguredNetworks());
    }

    private List<WifiConfiguration> generateConfigurations(int count) {
        List<WifiConfiguration> wifiConfigurationList = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            wifiConfigurationList.add(new WifiConfiguration());
        }
        return wifiConfigurationList;
    }
}
