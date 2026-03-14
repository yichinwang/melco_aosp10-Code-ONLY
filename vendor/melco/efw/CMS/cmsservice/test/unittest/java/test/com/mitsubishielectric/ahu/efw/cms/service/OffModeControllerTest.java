/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.service;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_ADAPTER_BT;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_ADAPTER_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_ADAPTER_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo.FLAG_WIFI_STA;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.cms.btmanager.IBtManager;
import com.mitsubishielectric.ahu.efw.cms.mocks.CmsContext;
import com.mitsubishielectric.ahu.efw.cms.wifimanager.IWifiManager;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;
import com.mitsubishielectric.ahu.efw.lib.cms.WifiModeInfo;
import com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo;

import org.mockito.Mockito;

public class OffModeControllerTest extends BaseLogCompareTest {

    private OffModeController mController;
    protected final int AP_STA_FLAG = FLAG_WIFI_STA | FLAG_WIFI_AP;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mController = new OffModeController(getContext());
    }

    public void testCleanUp() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_STATE_VALUE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_STATE_VALUE_DISABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_STATE_VALUE_ENABLED)
                .apply();

        mController.cleanUpOnColdBoot();

        assertNull(prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, null));
        assertNull(prefs.getString(OFF_MODE_ADAPTER_WIFI_STA, null));
        assertNull(prefs.getString(OFF_MODE_ADAPTER_BT, null));
        assertEquals(prefs.getString(OFF_MODE_STATE_PREF, null), OFF_MODE_STATE_VALUE_DISABLED);
    }

    public void testForceModeEnabledAndStoredInPrefs() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();

        String offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals("", offModePref);


        OffModeResult result = mController.forceWirelessDisable();
        assertEquals(OffModeResult.OFF_MODE_ENABLED, result.getOffModeState());

        offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals(OFF_MODE_STATE_VALUE_ENABLED, offModePref);


        result = mController.forceWirelessDisable();
        assertEquals(OffModeResult.OFF_MODE_REJECTED, result.getOffModeState());

        offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals(OFF_MODE_STATE_VALUE_ENABLED, offModePref);
    }


    public void testForceModeDisabledAndStoredPrefs() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();

        String offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals("", offModePref);
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();

        OffModeResult result = mController.forceWirelessEnable();
        assertEquals(OffModeResult.OFF_MODE_DISABLED, result.getOffModeState());

        offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals(OFF_MODE_STATE_VALUE_DISABLED, offModePref);

        result = mController.forceWirelessEnable();
        assertEquals(OffModeResult.OFF_MODE_REJECTED, result.getOffModeState());

        offModePref = prefs.getString(OFF_MODE_STATE_PREF, "");
        assertEquals(OFF_MODE_STATE_VALUE_DISABLED, offModePref);
    }

    public void testUpdatingStoredStatesOnForceWirelessDisable() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, "")
                .putString(OFF_MODE_ADAPTER_WIFI_STA, "")
                .putString(OFF_MODE_ADAPTER_BT, "")
                .apply();

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(WirelessModeInfo.WirelessMode.MODE_ALL.getMask());
        IWifiManager wifiManager = getContext().getLocalService(IWifiManager.class);
        Mockito.doAnswer(i -> info)
                .when(wifiManager)
                .getWirelessMode();

        IBtManager btManager = getContext().getLocalService(IBtManager.class);
        Mockito.doAnswer(i -> info)
                .when(btManager)
                .getWirelessMode();

        mController.forceWirelessDisable();

        assertEquals(OFF_MODE_STATE_VALUE_ENABLED, prefs.getString(OFF_MODE_ADAPTER_WIFI_AP, ""));
        assertEquals(OFF_MODE_STATE_VALUE_ENABLED, prefs.getString(OFF_MODE_ADAPTER_WIFI_STA, ""));
        assertEquals(OFF_MODE_STATE_VALUE_ENABLED, prefs.getString(OFF_MODE_ADAPTER_BT, ""));
    }

    public void testGetOffModeFromPrefs() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();

        OffModeResult result = mController.getOffMode();

        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, apState);

        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, staState);

        int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, btState);

        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();

        result = mController.getOffMode();
        apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.OFF_MODE_ENABLED, apState);

        staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.OFF_MODE_ENABLED, staState);

        btState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.OFF_MODE_ENABLED, btState);
    }


    public void testGetOffModeFromAdapters() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, "")
                .putString(OFF_MODE_ADAPTER_WIFI_STA, "")
                .putString(OFF_MODE_ADAPTER_BT, "")
                .apply();

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(WirelessModeInfo.WirelessMode.MODE_NONE.getMask());
        IWifiManager wifiManager = getContext().getLocalService(IWifiManager.class);
        Mockito.doAnswer(i -> info)
                .when(wifiManager)
                .getWirelessMode();

        IBtManager btManager = getContext().getLocalService(IBtManager.class);
        Mockito.doAnswer(i -> info)
                .when(btManager)
                .getWirelessMode();

        OffModeResult result = mController.getOffMode();
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, apState);

        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, staState);

        int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, btState);


        info.setEnabled(WirelessModeInfo.WirelessMode.MODE_ALL.getMask());

        result = mController.getOffMode();
        apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);

        staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);

        btState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, btState);
    }

    public void testStopWifiAp() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();

        OffModeResult result = mController.stopWifiAp();
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);
        int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, btState);
    }

    public void testTurnOffWireless() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();

        OffModeResult result = mController.turnOffWireless();
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, staState);
        int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, btState);
    }

    public void testTurnOnWireless() {
        CmsContext ctx = getContext();
        SharedPreferences prefs = ctx.getSharedPreferences();
        prefs.edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();

        OffModeResult result = mController.turnOnWireless();
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, staState);
        int btState = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, btState);
    }

    public void testTurnOffBluetooth() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();

        OffModeResult result = mController.turnOffBluetooth();
        int state = result.getAdapterState(OffModeResult.ADAPTER_ID_BT);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, state);
    }

    public void testSetupWifiAp() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();

        OffModeResult result = mController.setupWifiAp();
        int state = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, state);
    }

    public void testSwitchWifiMode() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();

        WirelessModeInfo info = new WirelessModeInfo();
        info.setEnabled(WirelessModeInfo.WirelessMode.MODE_ALL.getMask());
        info.setPermissions(WirelessModeInfo.WirelessMode.MODE_ALL.getMask());

        OffModeResult result = mController.switchWifiMode(info);
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);
    }

    public void testRequestSwitchWifiApStaDisabled() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();

        WifiModeInfo info = new WifiModeInfo(AP_STA_FLAG, AP_STA_FLAG, AP_STA_FLAG, 0);

        OffModeResult result = mController.requestSwitchWifi(info);
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_DISABLED, staState);
    }

    public void testRequestSwitchWifiApStaEnabled() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_DISABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED)
                .apply();


        WifiModeInfo info = new WifiModeInfo(AP_STA_FLAG, AP_STA_FLAG, AP_STA_FLAG, AP_STA_FLAG);

        OffModeResult result = mController.requestSwitchWifi(info);
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);
    }

    public void testRequestSwitchWifiNoAction() {
        getContext().getSharedPreferences().edit()
                .putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED)
                .putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_ENABLED)
                .apply();


        WifiModeInfo info = new WifiModeInfo(0, 0, 0, 0);

        OffModeResult result = mController.requestSwitchWifi(info);
        int apState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_AP);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, apState);
        int staState = result.getAdapterState(OffModeResult.ADAPTER_ID_WIFI_STA);
        assertEquals(OffModeResult.ADAPTER_STATE_ENABLED, staState);
    }

}
