/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

import android.net.wifi.WifiManager;
import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.android.WifiManagerRepr;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.List;

public class REF_6986_StopWifiApOneByOne extends BaseOnAppStartIntegrationTest {

    public static final int NUM_THREADS = 10;
    private ConnectionManagementServiceImpl mBinder;
    private IConnectionManagementServiceListener mListener;
    private WifiManagerRepr mWifiManagerRepr;

    protected void setUp() {
        super.setUp();
        mBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        getCmsContext().setSystemProperty("persist.vendor.ap_allowed", "true");
        mBinder.registerListener(mListener);
        mWifiManagerRepr = getWifiManagerRepr();
    }

    public void testStopWifiApOneByOne() throws RemoteException {
        prepareApState(WifiManager.WIFI_AP_STATE_ENABLED);

        List<Thread> threads = new ArrayList<>(NUM_THREADS);

        for (int i = 0; i < NUM_THREADS; i++) {
            threads.add(new Thread(() -> {
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }
                mBinder.stopWifiAp();
            }));
        }

        threads.forEach(Thread::start);
        threads.forEach(thread -> {
            try {
                thread.join();
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        Mockito.verify(mListener, Mockito.timeout(1000)).notifyWifiApInfo(any(),
                eq(WifiManager.WIFI_AP_STATE_DISABLED));
        assertEquals("disabled", getCmsContext()
                .getSharedPreferences().getString(".cms.off_mode.ap.state", "enabled"));
    }

    private void prepareApState(int wifiApState) throws RemoteException {
        mWifiManagerRepr.setWifiApState(wifiApState);
        mWifiManagerRepr.notifyWifiApState(wifiApState);
        Mockito.verify(mListener, Mockito.timeout(100)).notifyWifiApInfo(any(),
                eq(wifiApState));
    }
}
