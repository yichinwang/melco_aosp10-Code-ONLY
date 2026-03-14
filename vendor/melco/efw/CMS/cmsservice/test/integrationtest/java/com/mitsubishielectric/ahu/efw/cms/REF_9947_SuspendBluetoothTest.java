package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_STOP_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.PERSIST_VENDOR_BT_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.SUSPEND_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;

import java.util.List;

public class REF_9947_SuspendBluetoothTest extends BaseOnAppStartIntegrationTest {
    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_BT_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_BT_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_STOP_MODE_BT_KEY, DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, ALLOWED_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, ALLOWED_VALUE + "," + IGNORE_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testSuspendEnabledBtSuccess() {
        // arrange
        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        boolean btStateOn = prefs.getBoolean(SUSPEND_BT_KEY + 1, false);
        List<Integer> results = cb.getResults(500);

        assertEquals("false", btAllowed);
        assertTrue(btStateOn);
        assertTrue(results.contains(BT_ADAPTER_DISABLED));
    }

    public void testSuspendEnabledBtError() {
        // arrange
        getBluetoothAdapterRepr().setFailureToDisable(true);

        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        boolean btStateOn = prefs.getBoolean(SUSPEND_BT_KEY + 1, false);
        List<Integer> results = cb.getResults(500);

        assertEquals("false", btAllowed);
        assertTrue(btStateOn);
        assertTrue(results.contains(BT_ACTION_ERROR));
    }

    public void testSuspendEnabledBtErrorWrongConfig() {
        // arrange
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_OFF_MODE_BT_KEY, ENABLED_VALUE);
        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        boolean btStateOn = prefs.getBoolean(SUSPEND_BT_KEY + 1, false);
        List<Integer> results = cb.getResults(500);

        assertEquals("true", btAllowed);
        assertTrue(btStateOn);
        assertTrue(results.contains(BT_ACTION_ERROR));
    }

    public void testSuspendDisabledBtSuccess() {
        // arrange
        turnOffBt();

        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().suspendWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        boolean btStateOn = prefs.getBoolean(SUSPEND_BT_KEY + 1, false);
        List<Integer> results = cb.getResults(500);

        assertEquals("false", btAllowed);
        assertFalse(btStateOn);
        assertTrue(results.contains(BT_ADAPTER_DISABLED));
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

    private void turnOffBt() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_BT_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOffWireless(cb);

        List<Integer> resultsCbEn = cb.getResults(500);
        assertTrue(resultsCbEn.contains(BT_ADAPTER_DISABLED));
    }
}
