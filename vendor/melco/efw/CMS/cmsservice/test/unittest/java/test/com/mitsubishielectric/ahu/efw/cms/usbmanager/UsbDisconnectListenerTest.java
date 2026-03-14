/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.deviceinfomanager.IDeviceInfoManager;

import org.mockito.Mockito;

public class UsbDisconnectListenerTest extends BaseLogCompareTest {
    private UsbDisconnectListener mListener;
    private IDeviceInfoManager mDeviceInfoManager;
    private IUsbManager mUsbManager;

    @Override
    protected void setUp() throws Exception {
        super.setUp();

        mDeviceInfoManager = Mockito.mock(IDeviceInfoManager.class);
        DeviceInformation di = new DeviceInformation(1);
        Mockito.doAnswer(i -> di).when(mDeviceInfoManager).getDeviceInformation(eq(di.getId()));

        mUsbManager = Mockito.mock(IUsbManager.class);

        ICmsContext context = Mockito.mock(ICmsContext.class);
        Mockito.doAnswer(i -> mDeviceInfoManager)
                .when(context)
                .getLocalService(eq(IDeviceInfoManager.class));
        Mockito.doAnswer(i -> mUsbManager)
                .when(context)
                .getLocalService(eq(IUsbManager.class));

        mListener = new UsbDisconnectListener(context);
    }

    public void testOnUsbDeviceDetachOk() {
        DeviceInformation di = mDeviceInfoManager.getDeviceInformation(1);
        di.setCapability(DeviceCapability.CAP_CARPLAY);

        int deviceId = 1;
        boolean roleSwitch = false;

        mListener.onUsbDeviceDetach(deviceId, null, roleSwitch, 0);
        Mockito.verify(mUsbManager).resetUsbGroup(anyInt());
    }

    public void testHandleResetOk() {
        DeviceInformation di = mDeviceInfoManager.getDeviceInformation(1);

        int deviceId = di.getId();
        boolean roleSwitch = false;

        di.setCapability(DeviceCapability.CAP_CARPLAY);
        assertTrue(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        di.unsetCapability(DeviceCapability.CAP_CARPLAY);
        di.setCapability(DeviceCapability.CAP_ANDROIDAUTO);
        assertTrue(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        di.unsetCapability(DeviceCapability.CAP_ANDROIDAUTO);
        di.setCapability(DeviceCapability.CAP_CARLIFE);
        assertTrue(mListener.handleResetUsbGroup(deviceId, roleSwitch));
    }

    public void testHandleResetFailed() {
        int deviceId = 1;
        boolean roleSwitch = true;
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        deviceId = 1;
        roleSwitch = false;
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        deviceId = 0;
        roleSwitch = true;
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        deviceId = 0;
        roleSwitch = false;
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        DeviceInformation di = mDeviceInfoManager.getDeviceInformation(1);
        di.setExtraData(UsbGroupResetHandler.EXTRA_LOCAL_RESET, Boolean.TRUE.toString());

        deviceId = 1;
        roleSwitch = false;
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));

        di.setCapability(DeviceCapability.CAP_WIFI_ANDROIDAUTO);
        assertFalse(mListener.handleResetUsbGroup(deviceId, roleSwitch));
    }
}
