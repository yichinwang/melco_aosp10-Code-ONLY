package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_START_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_STOP_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.PERSIST_VENDOR_BT_ALLOWED;
import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.SUSPEND_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.IGNORE_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ACTION_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.REJECT_DUE_TO_OFF_MODE;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.btmanager.BluetoothState;
import com.mitsubishielectric.ahu.efw.cms.btmanager.BtAdapterWrapper;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;

import java.util.List;

public class REF_9965_RestoreBluetoothTest extends BaseOnAppStartIntegrationTest {
    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_AP_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_WIFI_STA_KEY, IGNORE_VALUE + "," + IGNORE_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_START_MODE_BT_KEY, ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_BT_KEY, DENIED_VALUE + ","+ DISABLED_VALUE);
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_STOP_MODE_BT_KEY, DENIED_VALUE + ","+ DISABLED_VALUE);
    }

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testRestoreEnabledBtSuccess() {
        // arrange
        suspendBt();

        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().restoreWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        List<Integer> results = cb.getResults(500);
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();

        assertEquals(BluetoothState.ENABLED, state);
        assertEquals("true", btAllowed);
        assertFalse(prefs.contains(SUSPEND_BT_KEY + 1));
        assertTrue(results.contains(BT_ADAPTER_ENABLED));
    }

    public void testRestoreEnabledBtError() {
        // arrange
        suspendBt();
        getBluetoothAdapterRepr().setFailureToNotify(true);
        TestCmsCallback cb = new TestCmsCallback(3);
        // act
        getCmsBinder().restoreWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        List<Integer> results = cb.getResults(500);
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();

        assertEquals(BluetoothState.ERROR, state);
        assertEquals("true", btAllowed);
        assertFalse(prefs.contains(SUSPEND_BT_KEY + 1));
        assertTrue(results.contains(BT_ACTION_ERROR));
    }

    /**
     * Restore does nothing on disabled Bluetooth
     */
    public void testRestoreDisabledBt() {
        // arrange
        turnOffBt();
        suspendBt();

        TestCmsCallback cb = new TestCmsCallback(1);
        // act
        getCmsBinder().restoreWireless(cb);

        // assert
        String btAllowed = getCmsContext().getSystemProperty(PERSIST_VENDOR_BT_ALLOWED);
        List<Integer> results = cb.getResults(500);
        BluetoothState state = ((BtAdapterWrapper) getCmsContext()
                .getSystemService(ConnectionManagementService.BT_ADAPTER_WRAPPER)).getState();

        System.out.println(results);

        assertEquals(BluetoothState.DISABLED, state);
        assertEquals("false", btAllowed);
        assertFalse(prefs.contains(SUSPEND_BT_KEY + 1));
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

    private void turnOffBt() {
        getCmsContext().setWirelessConfig(
                CMS_WIRELESS_TURN_OFF_MODE_BT_KEY, DENIED_VALUE + "," + DISABLED_VALUE);

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOffWireless(cb);

        List<Integer> resultsCbEn = cb.getResults(500);
        assertTrue(resultsCbEn.contains(BT_ADAPTER_DISABLED));
    }

    private void suspendBt() {
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().suspendWireless(cb);

        List<Integer> resultsEnable = cb.getResults(500);
        assertTrue(resultsEnable.contains(BT_ADAPTER_DISABLED));
        assertTrue(prefs.contains(SUSPEND_BT_KEY + 1));
    }
}