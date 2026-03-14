/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ERROR;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_REJECTED;

import android.content.SharedPreferences;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class REF_20122_ForceWirelessEnable extends BaseOnAppStartIntegrationTest {

    static final String OFF_MODE_STATE_PREF = ".cms.off_mode";
    static final String OFF_MODE_STATE_VALUE_ENABLED = "enabled";

    static final String OFF_MODE_ADAPTER_WIFI_AP = ".cms.off_mode.ap.state";
    static final String OFF_MODE_ADAPTER_WIFI_STA = ".cms.off_mode.sta.state";
    static final String OFF_MODE_ADAPTER_BT = ".cms.off_mode.bt.state";

    static final String OFF_MODE_ADAPTER_STATE_ENABLED = "enabled";
    static final String OFF_MODE_ADAPTER_STATE_DISABLED = "disabled";

    @Override
    protected void setUp() {
        super.setUp();
        SharedPreferences prefs = getCmsContext().getSharedPreferences();
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        prefs.edit().putString(OFF_MODE_ADAPTER_WIFI_AP, OFF_MODE_ADAPTER_STATE_ENABLED).apply();
        prefs.edit().putString(OFF_MODE_ADAPTER_WIFI_STA, OFF_MODE_ADAPTER_STATE_DISABLED).apply();
        prefs.edit().putString(OFF_MODE_ADAPTER_BT, OFF_MODE_ADAPTER_STATE_ENABLED).apply();
    }

    public void testForceWirelessEnable() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        TestOffModeCallback cb = new TestOffModeCallback();
        getCmsBinder().forceWirelessEnable(cb);

        OffModeResult result = cb.getResult();
        assertEquals(ADAPTER_STATE_ENABLED, result.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, result.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_ENABLED, result.getAdapterState(ADAPTER_ID_BT));
        assertEquals(OFF_MODE_DISABLED, result.getOffModeState());
    }

    public void testForceWirelessEnableRejected() {
        TestOffModeCallback cb = new TestOffModeCallback();
        getCmsBinder().forceWirelessEnable(cb);
        getCmsBinder().forceWirelessEnable(cb);

        OffModeResult result = cb.getResult();
        assertEquals(OFF_MODE_REJECTED, result.getOffModeState());
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_WIFI_STA));
        assertEquals(ADAPTER_STATE_ERROR, result.getAdapterState(ADAPTER_ID_BT));
    }

}
