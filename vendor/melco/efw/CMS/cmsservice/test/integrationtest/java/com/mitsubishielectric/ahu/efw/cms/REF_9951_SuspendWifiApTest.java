package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.SUSPEND_AP_STATE_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import java.util.List;

public class REF_9951_SuspendWifiApTest extends BaseOnAppStartIntegrationTest {
    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY,
                IGNORE_VALUE + "," + IGNORE_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testSuspendDisabledWifiApSuccess() {
        // arrange
        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);
        // assert
        String wifiApAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        boolean wifiApStateOn = prefs.getBoolean(SUSPEND_AP_STATE_KEY + 1, false);
        List<Integer> results = cb.getResults(500);

        assertEquals("false", wifiApAllowed);
        assertFalse(wifiApStateOn);
        assertTrue(results.contains(WIFI_AP_DISABLED));
    }

    public void testSuspendEnabledWifiApSuccess() {
        // arrange
        DeviceInformation dev = getCmsBinder().createDevice();
        dev.setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        turnOnWifiAp();

        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);
        // assert
        String wifiApAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_AP_ALLOWED);
        boolean wifiApStateOn = prefs.getBoolean(SUSPEND_AP_STATE_KEY + 1, false);
        List<Integer> results = cb.getResults(700);
        System.out.println(results);

        assertEquals("false", wifiApAllowed);
        assertTrue(wifiApStateOn);
    }

    public void testSuspendInActiveOffMode() {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        TestCmsCallback cb = new TestCmsCallback(1);
        getCmsBinder().suspendWireless(cb);
        List<Integer> results = cb.getResults(0);
        assertTrue(results.contains(REJECT_DUE_TO_OFF_MODE));
    }

    @Override
    protected void tearDown() throws Exception {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
        super.tearDown();
    }

    private void turnOnWifiAp() {
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                ALLOWED_VALUE + "," + DISABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);

        List<Integer> resultsEnable = cb.getResults(500);
        assertTrue(resultsEnable.contains(WIFI_AP_ENABLED));
    }
}
