/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static android.net.wifi.WifiManager.WIFI_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_STATE_DISABLING;
import static android.net.wifi.WifiManager.WIFI_STATE_ENABLED;
import static android.net.wifi.WifiManager.WIFI_STATE_ENABLING;
import static android.net.wifi.WifiManager.WIFI_STATE_UNKNOWN;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;

import junit.framework.TestCase;

public class WifiStaAdapterConsumerTest extends TestCase {
    private WifiStaAdapterConsumer mWifiStaAdapterConsumer;
    private SwitcherQueue mSwitcherQueue;

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mSwitcherQueue = mock(SwitcherQueue.class);
        mWifiStaAdapterConsumer = new WifiStaAdapterConsumer(mSwitcherQueue);
    }

    public void testAccept() {
        mWifiStaAdapterConsumer.accept(WIFI_STATE_ENABLED);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.ENABLED);

        mWifiStaAdapterConsumer.accept(WIFI_STATE_ENABLING);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.ENABLING);

        mWifiStaAdapterConsumer.accept(WIFI_STATE_DISABLED);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.DISABLED);

        mWifiStaAdapterConsumer.accept(WIFI_STATE_DISABLING);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.DISABLING);

        mWifiStaAdapterConsumer.accept(WIFI_STATE_UNKNOWN);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.ERROR);
    }

    public void testAcceptUnknownState() {
        mWifiStaAdapterConsumer.accept(-1);
        verify(mSwitcherQueue).notifyStateChanged(AdapterState.ERROR);
    }

}
