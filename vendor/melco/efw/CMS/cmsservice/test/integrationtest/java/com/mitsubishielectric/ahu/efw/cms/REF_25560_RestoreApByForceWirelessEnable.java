/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_2HGZ_BAND;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WirelessSwitcherEvent.STATUS_ONHOLD_DUE_TO_OFF_MODE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_ID_WIFI_AP;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.ADAPTER_STATE_ENABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_DISABLED;
import static com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult.OFF_MODE_ENABLED;

import com.mitsubishielectric.ahu.efw.cms.mocks.TestOffModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.OffModeResult;

public class REF_25560_RestoreApByForceWirelessEnable extends BaseOnAppStartIntegrationTest {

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
