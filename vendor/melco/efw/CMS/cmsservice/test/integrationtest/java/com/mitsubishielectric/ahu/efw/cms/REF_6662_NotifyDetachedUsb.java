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

public class REF_6662_NotifyDetachedUsb extends BaseOnAppStartIntegrationTest {

    private List<DefaultUsbDevices> devicesList;
    private ConnectionManagementServiceImpl cmsBinder;
    private IConnectionManagementServiceListener listener;
    private HardwareRepr hardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE);
        cmsBinder = getCmsBinder();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        hardwareRepr = getHardware();
    }

    public void testNotifyUsbDeviceDetach() throws IOException, RemoteException {
        waitAttachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        Mockito.verify(listener, Mockito.timeout(1000).times(1))
                        .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());
        assertFalse(cmsBinder.getDevices().isEmpty());

        detachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceDetach(anyInt(),
                any(), anyBoolean(), anyInt());
    }

    public void testNotifyUsbMultiDevicesDetach() throws RemoteException {
        attachDevices();
        assertFalse(cmsBinder.getDevices().isEmpty());

        detachDevices();
        Mockito.verify(listener, Mockito.timeout(1000).times(devicesList.size()))
                .onUsbDeviceDetach(anyInt(), any(), anyBoolean(), anyInt());
    }

    private void waitAttachUsb(DefaultUsbDevices usbDevice) throws IOException, RemoteException {
        hardwareRepr.attachUsbDevice(usbDevice.getDevice());
    }

    private void detachUsb(DefaultUsbDevices usbDevice) throws RemoteException {
        hardwareRepr.detachUsbDevice(usbDevice.getDevice());
    }

    private void attachDevices() throws RemoteException {
        devicesList.forEach(device -> {
            try {
                waitAttachUsb(device);
            } catch (IOException | RemoteException e) {
                e.printStackTrace();
            }
        });
        Mockito.verify(listener, Mockito.timeout(1000).times(devicesList.size()))
                .onUsbDeviceAttach(anyInt(), any(), anyBoolean(), anyInt());
    }

    private void detachDevices() {
        devicesList.forEach(device -> {
            try {
                detachUsb(device);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });
    }
}
