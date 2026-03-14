/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.btmanager.BtManagerImpl.CMS_WIRELESS_TURN_ON_MODE_BT_KEY;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ALLOWED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DENIED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.DISABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.common.wireless.WirelessModeConfig.ENABLED_VALUE;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY;
import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_2HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.BT_ADAPTER_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_ADAPTER_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.WIFI_AP_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_BT;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_STA;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_ENABLED;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

import java.util.List;

public class MRL_62640_LoadShedModeBehavior extends BaseOnAppStartIntegrationTest {

    @Override
    protected void configApp() {
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_STA_KEY,
                DENIED_VALUE + "," + DISABLED_VALUE);
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_WIFI_AP_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
        getCmsContext().setWirelessConfig(CMS_WIRELESS_TURN_ON_MODE_BT_KEY,
                ALLOWED_VALUE + "," + ENABLED_VALUE);
    }

    public void testLoadShedModeSequenceForceWirelessEnableBeforeTurnOnWireless() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);
        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);
        List<Integer> results = cb.getResults(1000);
        assertFalse(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));
        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        assertTrue(results.contains(WIFI_AP_ENABLED));
        assertTrue(results.contains(WIFI_ADAPTER_DISABLED));

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());

        cb = new TestCmsCallback(1);
        getCmsBinder().turnOffWireless(cb);
        results = cb.getResults(500);
        assertTrue(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_DISABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_BT));
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_STA));

        cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);
        results = cb.getResults(500);
        assertFalse(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));
        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        assertTrue(results.contains(WIFI_AP_ENABLED));
        assertTrue(results.contains(WIFI_ADAPTER_DISABLED));
    }

    public void testLoadShedModeSequence() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);

        TestCmsCallback cb = new TestCmsCallback(3);
        getCmsBinder().turnOnWireless(cb);
        List<Integer> results = cb.getResults(1000);
        assertFalse(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));
        assertTrue(results.contains(BT_ADAPTER_ENABLED));
        assertTrue(results.contains(WIFI_AP_ENABLED));
        assertTrue(results.contains(WIFI_ADAPTER_DISABLED));

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());

        cb = new TestCmsCallback(1);
        getCmsBinder().turnOffWireless(cb);
        results = cb.getResults(500);
        assertTrue(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        cb = new TestCmsCallback(1);
        getCmsBinder().turnOnWireless(cb);
        results = cb.getResults(500);
        assertTrue(results.contains(STATUS_ONHOLD_DUE_TO_OFF_MODE));

        offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_DISABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_BT));
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
        assertEquals(ADAPTER_STATE_DISABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_STA));
    }

    public void testSetupWifiApWithModeInLoadShedModeSequence() {
        getCmsBinder().createDevice().setCapability(DeviceCapability.CAP_WIFI_CARPLAY);

        TestOffModeCallback offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessDisable(offModeCallback);
        OffModeResult offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_ENABLED, offModeResult.getOffModeState());

        int res = getCmsBinder().setupWifiApWithMode(WIFI_2HGZ_BAND, CAP_WIFI_CARPLAY);
        assertEquals(STATUS_ONHOLD_DUE_TO_OFF_MODE, res);

        offModeCallback = new TestOffModeCallback();
        getCmsBinder().forceWirelessEnable(offModeCallback);
        offModeResult = offModeCallback.getResult();
        assertNotNull(offModeResult);
        assertEquals(OFF_MODE_DISABLED, offModeResult.getOffModeState());
        assertEquals(ADAPTER_STATE_ENABLED, offModeResult.getAdapterState(ADAPTER_ID_WIFI_AP));
    }

}
