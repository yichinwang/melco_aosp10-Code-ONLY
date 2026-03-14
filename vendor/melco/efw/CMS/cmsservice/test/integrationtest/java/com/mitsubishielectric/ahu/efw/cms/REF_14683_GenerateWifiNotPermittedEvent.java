/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.WIFI_AP_IS_NOT_PERMITTED;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_14683_GenerateWifiNotPermittedEvent extends BaseOnAppStartIntegrationTest {

    public void testGenerateWifiNotPermittedEvent() {
        ConnectionManagementServiceImpl service = getCmsBinder();

        DeviceInformation device = service.createDevice();
        getCmsContext().setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "false");

        MockCmsCallback projectionCb = new MockCmsCallback();

        service.requestProjection(device.getId(), EV_START_WIFI_ANDROID_AUTO_AUTO, projectionCb);
        assertEquals(WIFI_AP_IS_NOT_PERMITTED, projectionCb.getResult());

    }
}
