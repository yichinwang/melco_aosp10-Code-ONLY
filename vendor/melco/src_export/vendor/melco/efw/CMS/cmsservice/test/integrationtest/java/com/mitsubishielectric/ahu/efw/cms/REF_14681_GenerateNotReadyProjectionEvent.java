/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.CMS_IS_NOT_READY_FOR_USING;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_ANDROID_AUTO_FORCE;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_14681_GenerateNotReadyProjectionEvent extends BaseOnAppStartIntegrationTest {

    private final MockCmsCallback mCb = new MockCmsCallback();

    public void testGenerateNotReadyEventNoDevice() {
        ConnectionManagementServiceImpl service = getCmsBinder();
        service.requestProjection(service.getDevices().size(), EV_START_ANDROID_AUTO_FORCE, mCb);
        assertEquals(CMS_IS_NOT_READY_FOR_USING, mCb.getResult());
    }

    public void testGenerateNotReadyEventProjectionRestricted() {
        getCmsContext()
                .getSharedPreferences()
                .edit()
                .putInt(CmsUtils.PROJECTION_RESTRICTED_PREF, 1)
                .apply();

        ConnectionManagementServiceImpl service = getCmsBinder();
        DeviceInformation device = service.createDevice();

        service.requestProjection(device.getId(), EV_START_ANDROID_AUTO_FORCE, mCb);
        assertEquals(CMS_IS_NOT_READY_FOR_USING, mCb.getResult());
    }
}
