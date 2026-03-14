/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent.EV_START_WIFI_CARPLAY_FORCE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;

import static org.mockito.Mockito.mock;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceCallback;

public class REF_14682_GenerateFailureStatusEvent extends BaseOnAppStartIntegrationTest {

    public void testGenerateNotReadyEventProjectionRestricted() {
        MockCmsCallback cb = new MockCmsCallback();
        ConnectionManagementServiceImpl service = getCmsBinder();
        DeviceInformation device = service.createDevice();

        service.suspendWireless(mock(IConnectionManagementServiceCallback.class));

        service.requestProjection(device.getId(), EV_START_WIFI_CARPLAY_FORCE.getEvent(), cb);
        assertEquals(FAILURE_STATUS, cb.getResult());
    }
}
