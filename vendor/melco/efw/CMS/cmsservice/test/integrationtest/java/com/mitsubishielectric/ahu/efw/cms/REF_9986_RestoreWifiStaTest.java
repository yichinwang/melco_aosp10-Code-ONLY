package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_STA_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.SUSPEND_STA_STATE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;

import java.util.List;

public class REF_9986_RestoreWifiStaTest extends BaseOnAppStartIntegrationTest {

    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testRestoreEnabledWifiStaSuccess() {
        // arrange
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        tunrOnWifiSta();
        suspendWifiSta();

        TestCmsCallback cb = new TestCmsCallback(2);
        // act
        getCmsBinder().restoreWireless(cb);
        // assert
        String wifiStaAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);

        assertEquals(WIFI_STATE_ENABLED, getWifiManagerRepr().getWifiState());
        assertEquals("true", wifiStaAllowed);
        assertFalse(prefs.contains(SUSPEND_STA_STATE_KEY + 1));
        assertTrue(results.contains(WIFI_ADAPTER_ENABLED));
    }

    public void testRestoreEnabledWifiStaError() {
        // arrange
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        tunrOnWifiSta();
        suspendWifiSta();

        getWifiManagerRepr().setStaSequenceFail(true);
        TestCmsCallback cb = new TestCmsCallback(2);
        // act
        getCmsBinder().restoreWireless(cb);
        // assert
        String wifiStaAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);

        assertEquals(WIFI_STATE_DISABLED, getWifiManagerRepr().getWifiState());
        assertEquals("true", wifiStaAllowed);
        assertFalse(prefs.contains(SUSPEND_STA_STATE_KEY + 1));
        assertTrue(results.contains(WIFI_ACTION_ERROR));
    }

    /**
     * Restore does nothing on disabled WifiSta
     */
    public void testRestoreDisabledWifiSta() {
        // arrange
        suspendWifiSta();

        TestCmsCallback cb = new TestCmsCallback(2);
        // act
        getCmsBinder().restoreWireless(cb);
        // assert
        String wifiStaAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_STA_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);

        assertEquals(WIFI_STATE_DISABLED, getWifiManagerRepr().getWifiState());
        assertEquals("false", wifiStaAllowed);
        assertFalse(prefs.contains(SUSPEND_STA_STATE_KEY + 1));
    }

    public void testRestoreInActiveOffMode() {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        TestCmsCallback cb = new TestCmsCallback(1);
        getCmsBinder().restoreWireless(cb);
        List<Integer> results = cb.getResults(0);
        assertTrue(results.contains(REJECT_DUE_TO_OFF_MODE));
    }

    @Override
    protected void tearDown() throws Exception {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
        super.tearDown();
    }

    private void tunrOnWifiSta() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> resultsEnable = cb.getResults(500);
        assertTrue(resultsEnable.contains(WIFI_ADAPTER_ENABLED));
    }

    private void suspendWifiSta() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().suspendWireless(cb);

        List<Integer> resultsEnable = cb.getResults(500);
        assertTrue(resultsEnable.contains(WIFI_ADAPTER_DISABLED));
        assertTrue(prefs.contains(SUSPEND_STA_STATE_KEY + 1));
    }

}