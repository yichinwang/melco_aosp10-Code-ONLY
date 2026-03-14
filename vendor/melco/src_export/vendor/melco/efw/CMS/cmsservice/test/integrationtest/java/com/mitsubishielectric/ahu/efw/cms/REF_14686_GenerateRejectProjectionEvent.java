/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_ANDROID_AUTO_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.REJECT_PROJECTION_DURING_ROLE_SWITCH;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_14686_GenerateRejectProjectionEvent extends BaseOnAppStartIntegrationTest {

    public void testGenerateRejectProjectionEvent() {
        ConnectionManagementServiceImpl service = getCmsBinder();

        DeviceInformation device = service.createDevice();
        device.setConnected(CONN_USB);
        service.setSwitchModeFlag(device.getId());

        MockCmsCallback projectionCb = new MockCmsCallback();

        service.requestProjection(device.getId(), EV_START_ANDROID_AUTO_FORCE, projectionCb);
        assertEquals(REJECT_PROJECTION_DURING_ROLE_SWITCH, projectionCb.getResult());
    }
}
