/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */


package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;

import android.content.Intent;
import android.net.wifi.WifiManager;
import android.os.Handler;

import com.mitsubishielectric.ahu.efw.cms.common.wireless.AdapterState;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.ISwitchPerformer;
import com.mitsubishielectric.ahu.efw.cms.common.wireless.SwitcherQueue;

import junit.framework.TestCase;

public class WifiEventListenerTest extends TestCase {

    private SwitcherQueue mQueue;
    private WifiManager mWifiManager;
    private WifiEventListener mWifiEventListener;

    public void testOnAppStart() {
        mWifiManager.setWifiEnabled(true);
        doAnswer(i -> WifiManager.WIFI_STATE_ENABLED).when(mWifiManager).getWifiState();
        mWifiEventListener.onAppStart();
        assertEquals(AdapterState.ENABLED, mQueue.getState());
    }

    public void testOnEvent() {
        Intent intent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, WifiManager.WIFI_STATE_DISABLED);
        mWifiEventListener.onEvent(intent);
        assertEquals(AdapterState.DISABLED, mQueue.getState());
    }

    public void testOnEventInvalidAction() {
        Intent intent = new Intent(WifiManager.WIFI_STATE_CHANGED_ACTION);
        intent.putExtra(WifiManager.EXTRA_WIFI_STATE, -1);
        mWifiEventListener.onEvent(intent);
        assertEquals(AdapterState.ERROR, mQueue.getState());
    }

    @Override
    protected void setUp() throws Exception {
        mQueue = new SwitcherQueue(mock(ISwitchPerformer.class), mock(Handler.class));
        mWifiManager = mock(WifiManager.class);
        mWifiEventListener = new WifiEventListener(mWifiManager, mQueue);
    }
}
