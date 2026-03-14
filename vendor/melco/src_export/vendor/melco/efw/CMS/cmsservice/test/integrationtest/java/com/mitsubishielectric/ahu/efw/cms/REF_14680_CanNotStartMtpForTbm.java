/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_MTP_FORCE;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_14680_CanNotStartMtpForTbm extends BaseOnAppStartIntegrationTest {

    public void testGenerateRejectProjectionEvent() {
        final int TBM_VID = 0x2be9;

        DeviceInformation device = getCmsBinder().createDevice();
        getCmsBinder().setDeviceExtraData(device.getId(), USB_IDVENDOR, Integer.toString(TBM_VID));

        MockCmsCallback projectionCb = new MockCmsCallback();
        getCmsBinder().requestProjection(device.getId(), EV_START_MTP_FORCE, projectionCb);
        assertEquals(Constants.CANNOT_START_MTP_FOR_TBM, projectionCb.getResult());
    }
}
