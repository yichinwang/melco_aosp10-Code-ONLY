/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_ACTIVATED;
import static com.mitsubishielectric.ahu.appservice.smartprojection.common.DeviceMirrorConst.DeviceMirrorStatus.LINK_STATUS_DEACTIVATED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_START;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.PROJECTION_STOP;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.FAILURE_STATUS;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import com.mitsubishielectric.ahu.appservice.smartprojection.common.data.DeviceMirrorDevice;
import com.mitsubishielectric.ahu.efw.cms.statemachine.TransitionEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;

import org.mockito.Mockito;

public class REF_23629_CancelProjectionActivation extends BaseLogCompareTest {

    private ConnectionManagementServiceImpl mService;
    private DeviceInformation mDevice;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        mService = getService();
        LockableCmsCallback cb = spy(new LockableCmsCallback() {
            @Override
            public void onFinish(int i) {
                assertEquals(FAILURE_STATUS, i);
            }
        });

        Mockito.doReturn(true).when(getDeviceMirrorManager())
                .connect(any(DeviceMirrorDevice.class), any(int.class));
        mDevice = mService.createDevice();

        mDevice.setCapabilityState(DeviceInformation.DeviceCapability.CAP_CARPLAY, ACTIVE);
        mDevice.setExtraData(PROJECTION_START, "PROJECTION_START");
        mDevice.setExtraData(PROJECTION_STOP, null);
        mService.requestProjectionInternal(mDevice.getId(),
                TransitionEvent.EV_START_CARPLAY_FORCE.getEvent(), cb);
    }

    public void testCancelActivatingProjectionWithDisconnect() {

        mService.cancelActivatingProjection();

        DeviceMirrorDevice mirrorDevice = new DeviceMirrorDevice();
        mirrorDevice.setDeviceId(mDevice.getId());
        mService.getDeviceMirrorListenerImpl().onStatusChanged(mirrorDevice,
                LINK_STATUS_ACTIVATED.ordinal(), 0);
        verify(getDeviceMirrorManager()).disconnect(any(DeviceMirrorDevice.class));
    }

    public void testCancelActivatingProjectionNoDisconnect() {

        mService.cancelActivatingProjection();

        DeviceMirrorDevice mirrorDevice = new DeviceMirrorDevice();
        mirrorDevice.setDeviceId(mDevice.getId());
        mService.getDeviceMirrorListenerImpl().onStatusChanged(mirrorDevice,
                LINK_STATUS_DEACTIVATED.ordinal(), 0);
        verify(getDeviceMirrorManager(), times(0)).disconnect(any(DeviceMirrorDevice.class));
    }

}
