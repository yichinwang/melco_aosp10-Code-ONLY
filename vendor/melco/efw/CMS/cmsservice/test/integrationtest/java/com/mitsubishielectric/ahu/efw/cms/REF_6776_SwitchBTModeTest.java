/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_PREF;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_DISABLED;
import static com.mitsubishielectric.ahu.efw.cms.service.OffModeController.OFF_MODE_STATE_VALUE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_BT_ALL;
import static com.mitsubishielectric.ahu.efw.lib.cms.WirelessModeInfo.WirelessMode.MODE_NONE;

import android.bluetooth.BluetoothAdapter;
import android.content.SharedPreferences;

public class REF_6776_SwitchBTModeTest extends BaseOnAppStartIntegrationTest {
    private final SharedPreferences prefs = getCmsContext().getSharedPreferences();

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testSwitchBtModeEnableWithAutoTrue() {
        boolean result = getCmsBinder().switchBtMode(MODE_BT_ALL.getMask(), true);
        assertTrue(result);
        assertEquals(BluetoothAdapter.STATE_ON, getBluetoothAdapterRepr().getState());
    }

    public void testSwitchBtModeEnableWithError() {
        getBluetoothAdapterRepr().setFailureToEnable(true);
        boolean result = getCmsBinder().switchBtMode(MODE_BT_ALL.getMask(), true);
        assertFalse(result);
        assertEquals(BluetoothAdapter.STATE_OFF, getBluetoothAdapterRepr().getState());
    }

    public void testSwitchBtModeDisableWithAutoTrue() {
        boolean result = getCmsBinder().switchBtMode(MODE_NONE.getMask(), true);
        assertTrue(result);
        assertEquals(BluetoothAdapter.STATE_OFF, getBluetoothAdapterRepr().getState());
    }

    public void testSwitchBtModeEnableWithAutoFalse() {
        boolean result = getCmsBinder().switchBtMode(MODE_BT_ALL.getMask(), false);
        assertTrue(result);
        assertEquals(BluetoothAdapter.STATE_OFF, getBluetoothAdapterRepr().getState());
    }

    public void testSwitchBtAdapterInActiveOffMode() {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_ENABLED).apply();
        boolean result = getCmsBinder().switchBtMode(MODE_BT_ALL.getMask(), true);
        assertFalse(result);
        assertEquals(BluetoothAdapter.STATE_OFF, getBluetoothAdapterRepr().getState());
    }

    @Override
    protected void tearDown() throws Exception {
        prefs.edit().putString(OFF_MODE_STATE_PREF, OFF_MODE_STATE_VALUE_DISABLED).apply();
        super.tearDown();
    }
}
