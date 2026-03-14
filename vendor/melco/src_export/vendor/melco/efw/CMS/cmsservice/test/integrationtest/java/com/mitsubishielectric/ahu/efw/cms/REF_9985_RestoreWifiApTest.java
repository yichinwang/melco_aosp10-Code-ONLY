package com.mitsubishielectric.ahu.efw.cms;

import static android.net.wifi.WifiManager.WIFI_AP_STATE_DISABLED;
import static android.net.wifi.WifiManager.WIFI_AP_STATE_ENABLED;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.SUSPEND_AP_STATE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.List;

public class REF_9985_RestoreWifiApTest extends BaseOnAppStartIntegrationTest {

    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testRestoreEnabledWifiApSuccess() {
        // arrange
        DeviceInformation dev = getCmsBinder().createDevice();
        dev.setCapability(DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY);
        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putBoolean(SUSPEND_AP_STATE_KEY + 1, true)
                .putInt("suspend_number_key", 1).apply();

        TestCmsCallback cb = new TestCmsCallback(2);
        // act
        getCmsBinder().restoreWireless(cb);
        // assert
        String wifiApAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);
        int s = getWifiManagerRepr().getWifiApState();
        System.out.println(s);

        assertEquals(WIFI_AP_STATE_ENABLED, s);
        assertEquals("true", wifiApAllowed);
        assertFalse(prefs.contains(SUSPEND_AP_STATE_KEY + 1));
        assertTrue(results.contains(WIFI_AP_ENABLED));
    }

    public void testRestoreEnabledWifiApRejectedByAlexa() {
        // arrange
        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putBoolean(SUSPEND_AP_STATE_KEY + 1, true)
                .putInt("suspend_number_key", 1).apply();

        TestCmsCallback cb = new TestCmsCallback(2);
        getCmsBinder().restoreWireless(cb);

        String wifiApAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);
        int s = getWifiManagerRepr().getWifiApState();
        System.out.println(s);

        assertEquals(WIFI_AP_STATE_DISABLED, s);
        assertFalse(Boolean.getBoolean(wifiApAllowed));
        assertFalse(prefs.contains(SUSPEND_AP_STATE_KEY + 1));
    }

    /**
     * Restore does nothing on disabled WifiAp
     */
    public void testRestoreDisabledWifiAp() {
        // arrange
        suspendWifiAp();

        TestCmsCallback cb = new TestCmsCallback(2);
        // act
        getCmsBinder().restoreWireless(cb);
        // assert
        String wifiApAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        List<Integer> results = cb.getResults(500);
        System.out.println(results);

        assertEquals(WIFI_AP_STATE_DISABLED, getWifiManagerRepr().getWifiApState());
        assertEquals("false", wifiApAllowed);
        assertFalse(prefs.contains(SUSPEND_AP_STATE_KEY + 1));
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

    private void suspendWifiAp() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().suspendWireless(cb);

        List<Integer> resultsEnable = cb.getResults(1000);
        System.out.println(resultsEnable);
        assertTrue(resultsEnable.contains(WIFI_AP_DISABLED));
        assertTrue(prefs.contains(SUSPEND_AP_STATE_KEY + 1));
    }

}
