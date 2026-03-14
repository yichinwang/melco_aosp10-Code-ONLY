/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7052_NotifyNewDeviceInformation extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private HardwareRepr hardwareRepr;
    private IConnectionManagementServiceListener listener;
    private List<DefaultUsbDevices> devicesList;

    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP);

        cmsBinder = getCmsBinder();
        hardwareRepr = getHardware();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
    }

    public void testNotifySingleUsbDeviceAttach() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        hardwareRepr.attachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice());

        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
        assertSame(1, cmsBinder.getDevices().size());
    }

    public void testNotifySeveralUsbDevicesAttach() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());

        for (DefaultUsbDevices device : devicesList) {
            hardwareRepr.attachUsbDevice(device.getDevice());
        }

        Mockito.verify(listener, Mockito.timeout(100).times(3)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
        assertSame(devicesList.size(), cmsBinder.getDevices().size());
    }

    public void testNotifyCheckUsbDevicesId() throws IOException, RemoteException {
        int FIRST_DEVICE_ID = 1;
        int SECOND_DEVICE_ID = 2;

        assertTrue(cmsBinder.getDevices().isEmpty());

        hardwareRepr.attachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                eq(FIRST_DEVICE_ID), any(), anyBoolean(), anyInt());
        assertSame(1, cmsBinder.getDevices().size());
        assertSame(FIRST_DEVICE_ID, getCmsBinder().getDevices().get(0).getId());

        hardwareRepr.attachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                eq(SECOND_DEVICE_ID), any(), anyBoolean(), anyInt());
        assertSame(2, cmsBinder.getDevices().size());
        assertSame(SECOND_DEVICE_ID, getCmsBinder().getDevices().get(1).getId());
    }
}
