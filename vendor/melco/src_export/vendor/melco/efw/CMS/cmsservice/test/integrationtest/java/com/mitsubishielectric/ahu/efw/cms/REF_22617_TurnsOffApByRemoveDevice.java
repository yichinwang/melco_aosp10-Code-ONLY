/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.concurrent.atomic.AtomicBoolean;

public class REF_22617_TurnsOffApByRemoveDevice extends BaseOnAppStartIntegrationTest {

    private DeviceInformation mDevice;
    private WifiManager mWifiManager;
    private WifiManagerImpl mWifiManagerComp;

    @Override
    public void setUp() {
        super.setUp();

        mDevice = getCmsBinder().createDevice();
        getCmsBinder().setCapability(mDevice.getId(), DeviceCapability.CAP_WIFI_CARPLAY);
        assertEquals(WIFI_AP_STATE_ENABLED, getWifiManagerRepr().getWifiApState());
        mWifiManager = getCmsContext().getAndroidService(WifiManager.class);
        mWifiManagerComp = (WifiManagerImpl) getCmsContext().getLocalService(IWifiManager.class);
    }

    public void testTurnOffWirelessByUnsetWifiCarplayCapability() throws InterruptedException {
        boolean res = waitReqState(LocalHotspotSwitcherState.ENABLED, 200);
        assertTrue(res);
        getCmsBinder().unsetCapability(mDevice.getId(), DeviceCapability.CAP_WIFI_CARPLAY);
        verify(mWifiManager).stopSoftAp();
        res = waitReqState(LocalHotspotSwitcherState.DISABLED, 200);
        assertTrue(res);
        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    public void testTurnOffWirelessByRemoveDevice() {
        getCmsBinder().removeDevice(mDevice.getId());
        verify(mWifiManager, timeout(100)).stopSoftAp();
        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
    }

    private boolean waitReqState(LocalHotspotSwitcherState state, int timeout)
            throws InterruptedException {
       final int DEFAULT_PERIOD = 5;
       AtomicBoolean result = new AtomicBoolean(false);
       Thread thread = new Thread(() -> {
            while (mWifiManagerComp.getState() != state) {
                try {
                    Thread.sleep(DEFAULT_PERIOD);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
           result.set(true);
        });
       thread.start();
       thread.join(timeout);
       return result.get();
    }
}
