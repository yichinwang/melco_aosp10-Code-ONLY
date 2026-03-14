/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent.EV_CONNECTED_A2DP_BY_PLAYER;
import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent.EV_CONNECTED_HFP_BY_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.DISABLE_A2DP_DETECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.DISABLE_HFP_DETECTION;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.EVENT_IS_FILTERED;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_14685_GenerateFilteredProjectionEvent extends BaseOnAppStartIntegrationTest {

    private final MockCmsCallback mProjectionCb = new MockCmsCallback();

    public void testGenerateRejectProjectionHfpByPhoneEvent() {
        DeviceInformation device = getCmsBinder().createDevice();
        getCmsBinder().setDeviceExtraData(device.getId(), DISABLE_HFP_DETECTION, "true");

        getCmsBinder().requestAction(device.getId(), EV_CONNECTED_HFP_BY_PHONE, mProjectionCb);
        assertEquals(EVENT_IS_FILTERED, mProjectionCb.getResult());
    }

    public void testGenerateRejectProjectionA2dpByPlayerEvent() {
        DeviceInformation device = getCmsBinder().createDevice();
        getCmsBinder().setDeviceExtraData(device.getId(), DISABLE_A2DP_DETECTION, "true");

        getCmsBinder().requestAction(device.getId(), EV_CONNECTED_A2DP_BY_PLAYER, mProjectionCb);
        assertEquals(EVENT_IS_FILTERED, mProjectionCb.getResult());
    }
}
