/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_6664_NotifyAttachedUsb extends BaseOnAppStartIntegrationTest {

    private List<DefaultUsbDevices> devicesList;
    private IConnectionManagementServiceListener listener;

    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE);
        listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        getCmsBinder().registerListener(listener);
    }

    public void testNotifyUsbDeviceAttach()
            throws IOException, RemoteException {
        assertTrue(attachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE));
        Mockito.verify(listener, Mockito.timeout(100)).onUsbDeviceAttach(anyInt(),
                any(), anyBoolean(), anyInt());
    }

    public void testNotifyUsbMultiDevicesAttach() throws RemoteException {
        attachUsbDevices();
        Mockito.verify(listener, Mockito.timeout(100).times(devicesList.size())).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    private void attachUsbDevices() {
        devicesList.forEach(device -> {
            try {
                assertTrue(attachUsbDevice(device));
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }

    private boolean attachUsbDevice(DefaultUsbDevices usbDevice) throws IOException {
        HardwareRepr hardwareRepr = getHardware();
        int prevDevicesCount = hardwareRepr.getUsbDevices().size();
        int addedDevNum = hardwareRepr.attachUsbDevice(usbDevice.getDevice());
        return addedDevNum > prevDevicesCount;
    }
}
