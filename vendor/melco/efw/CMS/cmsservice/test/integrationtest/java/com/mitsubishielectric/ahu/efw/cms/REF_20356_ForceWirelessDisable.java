/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_REJECTED;

import android.bluetooth.BluetoothAdapter;
import android.net.wifi.WifiManager;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class REF_20356_ForceWirelessDisable extends BaseOnAppStartIntegrationTest {

    static final String OFF_MODE_STATE_PREF = ".cms.off_mode";
    static final String OFF_MODE_STATE_VALUE_DISABLED = "disabled";
    static final String OFF_MODE_STATE_VALUE_ENABLED = "enabled";

    static final String OFF_MODE_ADAPTER_WIFI_AP = ".cms.off_mode.ap.state";
    static final String OFF_MODE_ADAPTER_WIFI_STA = ".cms.off_mode.sta.state";
    static final String OFF_MODE_ADAPTER_BT = ".cms.off_mode.bt.state";

    static final String OFF_MODE_ADAPTER_STATE_ENABLED = "enabled";
    static final String OFF_MODE_ADAPTER_STATE_DISABLED = "disabled";

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testForceWirelessDisable() {
        getWifiManagerRepr().setWifiApState(WifiManager.WIFI_AP_STATE_ENABLED);
        getWifiManagerRepr().setWifiState(WifiManager.WIFI_STATE_ENABLED);
        getBluetoothAdapterRepr().setMbtState(BluetoothAdapter.STATE_ON);

        TestOffModeCallback cb = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(cb);

        OffModeResult result = cb.getResult();
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_BT));
        assertEquals(OFF_MODE_ENABLED, result.getOffModeState());

        assertEquals(OFF_MODE_STATE_VALUE_ENABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_STATE_PREF, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_ENABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_WIFI_AP, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_ENABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_WIFI_STA, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_ENABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_BT, ""));
    }

    public void testForceWirelessDisableRejected() {
        getWifiManagerRepr().setWifiApState(WifiManager.WIFI_AP_STATE_ENABLED);
        getWifiManagerRepr().setWifiState(WifiManager.WIFI_STATE_ENABLED);
        getBluetoothAdapterRepr().setMbtState(BluetoothAdapter.STATE_ON);

        TestOffModeCallback cb = new TestOffModeCallback();

        getCmsBinder().forceWirelessDisable(cb);
        getCmsBinder().forceWirelessDisable(cb);

        OffModeResult result = cb.getResult();
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_BT));
        assertEquals(OFF_MODE_REJECTED, result.getOffModeState());
    }

    public void testForceWirelessDisableAdapterDisabled() {
        getWifiManagerRepr().setWifiApState(WifiManager.WIFI_AP_STATE_DISABLED);
        getWifiManagerRepr().setWifiState(WifiManager.WIFI_STATE_DISABLED);
        getBluetoothAdapterRepr().setMbtState(BluetoothAdapter.STATE_OFF);

        TestOffModeCallback cb = new TestOffModeCallback();

        getCmsBinder().forceWirelessDisable(cb);

        OffModeResult result = cb.getResult();
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_BT));
        assertEquals(OFF_MODE_ENABLED, result.getOffModeState());

        assertEquals(OFF_MODE_STATE_VALUE_ENABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_STATE_PREF, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_DISABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_WIFI_AP, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_DISABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_WIFI_STA, ""));
        assertEquals(OFF_MODE_ADAPTER_STATE_DISABLED,
                getCmsContext().getSharedPreferences().getString(OFF_MODE_ADAPTER_BT, ""));
    }

}
