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
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_6563_NotifyDeviceConnectionStateUpdated extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private IConnectionManagementServiceListener listener;
    private HardwareRepr hardwareRepr;

    private List<DefaultUsbDevices> devicesList;

    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARLIFE_3_1_3);
        cmsBinder = getCmsBinder();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        hardwareRepr = getHardware();
    }

    public void testNotifyAttachSingleUsbDeviceConnectionState()
            throws RemoteException, IOException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.registerListener(listener);
        waitAttachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        Mockito.verify(listener, Mockito.timeout(100)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED),
                eq(deviceInformation));
    }

    public void testNotifyAttachMultiUsbDevicesConnectionStates() throws RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.registerListener(listener);
        attachDevices();
        assertFalse(cmsBinder.getDevices().isEmpty());

        Mockito.verify(listener,
                Mockito.timeout(100).times(devicesList.size())).changedDeviceStatus(anyInt(),
                eq(Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED), any());
    }

    public void testNotifyDetachSingleUsbDeviceConnectionState()
            throws RemoteException, IOException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        cmsBinder.registerListener(listener);
        getHardware().detachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice());

        Mockito.verify(listener, Mockito.timeout(100).times(1)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED),
                eq(deviceInformation));
    }

    public void testNotifyDetachMultiUsbDevicesConnectionStates() throws RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        attachDevices();
        assertFalse(cmsBinder.getDevices().isEmpty());

        cmsBinder.registerListener(listener);
        detachDevices();

        Mockito.verify(listener,
                Mockito.timeout(100).times(devicesList.size())).changedDeviceStatus(anyInt(),
                eq(Constants.ChangedStatusReason.NOTIFY_CONNECTION_STATUS_CHANGED), any());
    }

    private void waitAttachUsb(DefaultUsbDevices usbDevice) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        hardwareRepr.attachUsbDevice(usbDevice.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    private void waitDetachUsb(DefaultUsbDevices usbDevice) throws RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        hardwareRepr.detachUsbDevice(usbDevice.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceDetach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    private void attachDevices() {
        devicesList.forEach(device -> {
            try {
                waitAttachUsb(device);
            } catch (IOException | RemoteException e) {
                e.printStackTrace();
            }
        });
    }

    private void detachDevices() {
        devicesList.forEach(device -> {
            try {
                waitDetachUsb(device);
            } catch (RemoteException e) {
                e.printStackTrace();
            }
        });
    }
}
