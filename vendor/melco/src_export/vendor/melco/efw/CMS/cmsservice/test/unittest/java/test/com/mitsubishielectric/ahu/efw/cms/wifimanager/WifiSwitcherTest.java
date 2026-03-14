package com.mitsubishielectric.ahu.efw.cms.wifimanager;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.RETRIEVE_WLAN_TIME_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_PATH_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiSwitcher.WLAN_DRIVER_TIMEOUT_KEY;

import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;

import static java.lang.Thread.sleep;

import android.content.Intent;
import android.content.SharedPreferences;
import android.hardware.usb.UsbManager;
import android.net.wifi.WifiManager;
import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import junit.framework.TestCase;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class WifiSwitcherTest extends TestCase {

    private WifiSwitcher mWifiSwitcher;
    private CmsContext mContext;

    public void testReceiveUnexpected() {
        Intent i = new Intent(UsbManager.ACTION_USB_ACCESSORY_ATTACHED);
        try {
            mWifiSwitcher.onEvent(i);
        } catch (Throwable t) {
            fail("No error is expected");
        }
    }

    public void testWaiting() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService cms = spy(IConnectionManagementService.class);
        WifiSwitcher localSwitcher = spy(new WifiSwitcher(mContext));
        String testPath = "test";
        AtomicInteger countCalls = new AtomicInteger(0);

        doAnswer(i ->  {
            countCalls.incrementAndGet();
            return false;
        }).when(localSwitcher).checkDrvWlanExists(testPath);
        doAnswer(i -> cms).when(mContext).getLocalService(IConnectionManagementService.class);
        doAnswer(i -> {
            localSwitcher.waitWlanDrvStateStarted();
            return 0;
        }).when(cms).setupWifiApWithMode(anyInt(), anyString());

        localSwitcher.switchApMode(true, cb);

        assertEquals(1, countCalls.get());
    }

    public void testExceptionWaitWlanDrvStateStarted() throws InterruptedException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService cms = spy(IConnectionManagementService.class);
        WifiSwitcher localSwitcher = spy(new WifiSwitcher(mContext));
        String testPath = "test";
        AtomicInteger countCalls = new AtomicInteger(0);
        doAnswer(i ->  {
            countCalls.incrementAndGet();
            return false;
        }).when(localSwitcher).checkDrvWlanExists(testPath);
        doAnswer(i -> cms).when(mContext).getLocalService(IConnectionManagementService.class);
        try {
            doAnswer(i -> {
                localSwitcher.waitWlanDrvStateStarted();
                return 0;
            }).when(cms).setupWifiApWithMode(anyInt(), anyString());
        } catch (RemoteException e) {
            e.printStackTrace();
        }

        SharedPreferences.Editor editor = mContext.getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 10000);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 1000);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();

        Thread t = new Thread(() -> localSwitcher.switchApMode(true, cb));
        t.start();

        sleep(300);
        t.interrupt();

        assertEquals(1, countCalls.get());
    }

    public void testUnhandledPropertiesForWaitingDrvState() throws RemoteException {
        IConnectionManagementServiceCallback cb = mock(IConnectionManagementServiceCallback.class);
        IConnectionManagementService cms = spy(IConnectionManagementService.class);
        WifiSwitcher localSwitcher = spy(new WifiSwitcher(mContext));
        String testPath = "test";
        AtomicInteger countCalls = new AtomicInteger(0);

        doAnswer(i ->  {
            countCalls.incrementAndGet();
            return false;
        }).when(localSwitcher).checkDrvWlanExists(testPath);
        doAnswer(i -> cms).when(mContext).getLocalService(IConnectionManagementService.class);
        doAnswer(i -> {
            localSwitcher.waitWlanDrvStateStarted();
            return 0;
        }).when(cms).setupWifiApWithMode(anyInt(), anyString());

        SharedPreferences.Editor editor = mContext.getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, -1000);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();

        localSwitcher.switchApMode(true, cb);

        verify(localSwitcher, never()).checkDrvWlanExists(testPath);

        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 1000);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, -100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();

        localSwitcher.switchApMode(true, cb);

        verify(localSwitcher, never()).checkDrvWlanExists(testPath);

        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, -1000);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, -100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();

        localSwitcher.switchApMode(true, cb);

        verify(localSwitcher, never()).checkDrvWlanExists(testPath);
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        WifiManager wifiManager = mock(WifiManager.class);
        mContext = spy(new CmsContext() {
            @NonNull
            @Override
            public <T> T getAndroidService(Class<T> srvClass) {
                if (WifiManager.class.equals(srvClass)) {
                    return srvClass.cast(wifiManager);
                }
                throw new IllegalArgumentException("WifiManagerComp should not use: " + srvClass);
            }
        });
        mWifiSwitcher = new WifiSwitcher(mContext);
        mContext.getEventReceiver().registerListener(mWifiSwitcher);
        IWifiManager wifiMng = mock(IWifiManager.class);
        doAnswer(i -> wifiMng).when(mContext).getLocalService(IWifiManager.class);
        SharedPreferences.Editor editor = mContext.getSharedPreferences().edit();
        editor.putInt(WLAN_DRIVER_TIMEOUT_KEY, 100);
        editor.putInt(RETRIEVE_WLAN_TIME_KEY, 100);
        editor.putString(WLAN_DRIVER_PATH_KEY, "test");
        editor.apply();
    }

    private static class MultiCallback extends CmsCallback {
        private List<Integer> mResult = new ArrayList<>(4);

        @Override
        public void onFinish(int i) throws RemoteException {
            mResult.add(i);
        }

        public List<Integer> getList() {
            return mResult;
        }
    }
}
