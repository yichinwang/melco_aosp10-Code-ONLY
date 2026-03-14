package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import android.os.RemoteException;
import com.mitsubishielectric.ahu.efw.lib.cms.IWifiModeCallback;
import org.junit.Before;
import org.junit.Test;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

public class WifiModeCbWrapperTest {

    private TestWifiModeCallback mTestWifiModeCallback;
    private WifiModeCbWrapper mCb;

    @Before
    public void setUp() {
        mTestWifiModeCallback = new TestWifiModeCallback();
        mCb = new WifiModeCbWrapper(mTestWifiModeCallback);
    }

    @Test
    public void testOnApStateChanged() {
        assertTrue(mCb.onApStateChanged(WIFI_AP_ENABLED));
        assertEquals(WIFI_AP_ENABLED, mTestWifiModeCallback.getApState());
    }

    @Test
    public void testOnApStateChangedWithException() throws RemoteException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        mCb = new WifiModeCbWrapper(cb);
        doThrow(new RemoteException()).when(cb).onApStateChanged(anyInt());
        assertFalse(mCb.onApStateChanged(WIFI_AP_ENABLED));
    }

    @Test
    public void testOnStaStateChanged() {
        assertTrue(mCb.onStaStateChanged(WIFI_ADAPTER_ENABLED));
        assertEquals(WIFI_ADAPTER_ENABLED, mTestWifiModeCallback.getStaState());
    }

    @Test
    public void testOnStaStateChangedWithException() throws RemoteException {
        IWifiModeCallback cb = mock(IWifiModeCallback.class);
        mCb = new WifiModeCbWrapper(cb);
        doThrow(new RemoteException()).when(cb).onStaStateChanged(anyInt());
        assertFalse(mCb.onStaStateChanged(WIFI_ADAPTER_ENABLED));
    }

    class TestWifiModeCallback extends IWifiModeCallback.Stub {

        private int apState = -1;
        private int staState = -1;

        @Override
        public void onApStateChanged(int i) {
            apState = i;
        }

        @Override
        public void onStaStateChanged(int i) {
            staState = i;
        }

        public int getApState() {
            return apState;
        }

        public int getStaState() {
            return staState;
        }
    }
}
