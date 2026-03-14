/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.LocalHotspotSwitcherState.ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY;

import android.os.RemoteException;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContextIntegration;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementService;

import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

public class REF_6735_UnsetVendorElementPropTest extends BaseOnAppStartIntegrationTest {

    private static final int VENDOR_ELEMENT_NUM = 0;
    private static final String VENDOR_ELEMENTS_PROPERTY_HEAD = "vendor.cms.vendor_elements.";
    private static final String VENDOR_ELEMENTS_PROPERTY_SIZE = "vendor.cms.vendor_elements.size";
    private final CmsContextIntegration mCmsContext = getCmsContext();
    private IConnectionManagementService mCms;

    private static boolean waitEnabledState(@NonNull IWifiManager manager) {
        Objects.requireNonNull(manager);
        final int DEFAULT_PERIOD = 5;
        final Semaphore sem = new Semaphore(1);
        boolean result = false;
        try {
            sem.acquire();
            new Thread(() -> {
                while (manager.getState() != ENABLED) {
                    try {
                        Thread.sleep(DEFAULT_PERIOD);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
                sem.release();
            }).start();
            result = sem.tryAcquire(100, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            fail();
        }
        return result;
    }

    @Override
    protected void setUp() {
        super.setUp();

        getWifiManagerRepr().notifyWifiApState(WIFI_AP_STATE_ENABLED);
        getWifiManagerRepr().setWifiApState(WIFI_AP_STATE_ENABLED);
        assertTrue(waitEnabledState(mCmsContext.getLocalService(IWifiManager.class)));

        mCms = getCmsBinder();

        mCmsContext.setWirelessConfig(CMS_WIRELESS_STOP_MODE_WIFI_STA_KEY,
                DISABLED_VALUE + "," + DISABLED_VALUE);
        mCmsContext.setWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        mCmsContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE,
                Integer.toString(VENDOR_ELEMENT_NUM + 1));
        mCmsContext.setSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD +
                VENDOR_ELEMENT_NUM, "value");
    }

    public void testStopWifiAp() throws RemoteException {
        assertEquals(ENABLED, mCmsContext.getLocalService(IWifiManager.class).getState());
        mCms.stopWifiAp();

        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD + 1));
    }

    public void testStopWifiApLoadShedMode() throws RemoteException {
        mCmsContext.getSharedPreferences()
                .edit()
                .putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED)
                .apply();
        mCms.stopWifiAp();

        String size = mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE);
        String value = mCmsContext.getSystemProperty(
                VENDOR_ELEMENTS_PROPERTY_HEAD + VENDOR_ELEMENT_NUM);
        assertEquals(Integer.toString(VENDOR_ELEMENT_NUM + 1), size);
        assertEquals("value", value);
    }

    public void testApConfigDisabled() throws RemoteException {
        TestCmsCallback callback = new TestCmsCallback(3);
        mCms.turnOffWireless(callback);

        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD + 1));
    }

    public void testSuspendWireless() throws RemoteException {
        TestCmsCallback callback = new TestCmsCallback(3);
        mCms.suspendWireless(callback);

        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_SIZE));
        assertNull(mCmsContext.getSystemProperty(VENDOR_ELEMENTS_PROPERTY_HEAD + 1));
    }

}
