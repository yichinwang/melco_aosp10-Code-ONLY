/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.UNKNOWN_EVENT_STATUS;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;

public class REF_14679_GenerateUnknownEventStatus extends BaseOnAppStartIntegrationTest {

    public void testGenerateUnknownEventStatus() {
        ConnectionManagementServiceImpl service = getCmsBinder();

        MockCmsCallback projectionCb = new MockCmsCallback();

        service.requestProjection(-1, -1, projectionCb);
        assertEquals(UNKNOWN_EVENT_STATUS, projectionCb.getResult());

    }
}
