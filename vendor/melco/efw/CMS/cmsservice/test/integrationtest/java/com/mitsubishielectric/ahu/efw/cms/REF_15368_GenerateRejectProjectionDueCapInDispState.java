/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.wifimanager.WifiManagerImpl.PERSIST_VENDOR_AP_ALLOWED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.Events.EV_START_WIFI_ANDROID_AUTO_AUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_WIFI_ANDROIDAUTO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.DISPOSING;

import com.mitsubishielectric.ahu.efw.cms.mocks.MockCmsCallback;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionState;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

public class REF_15368_GenerateRejectProjectionDueCapInDispState extends
        BaseOnAppStartIntegrationTest {

    @Override
    protected void setUp() {
        super.setUp();
    }

    public void testProjectionAndroidAutoWithDisposingCapability() throws InterruptedException {
        ConnectionManagementServiceImpl service = getCmsBinder();

        getCmsContext().setSystemProperty(PERSIST_VENDOR_AP_ALLOWED, "true");

        DeviceInformation device = service.createDevice();
        device.setCapability(CAP_WIFI_ANDROIDAUTO);
        device.setCapabilityState(CAP_WIFI_ANDROIDAUTO, DISPOSING);
        device.setState(TransitionState.DISCONNECTED_ALL.toString());

        MockCmsCallback projectionCb = new MockCmsCallback();

        Thread thread = new Thread(() -> service.requestProjection(device.getId(),
                EV_START_WIFI_ANDROID_AUTO_AUTO,
                projectionCb));

        thread.start();
        thread.join();

        assertEquals(Constants.REJECT_PROJECTION_DUE_TO_CAP_IN_DISPOSING_STATE,
                projectionCb.getResult());
    }
}
