/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_AUDIO;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.Constants;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;

public class REF_7008_NotifyServicesWhenDeviceCapabilitiesChanged extends
        BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private IConnectionManagementServiceListener listener;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
    }

    public void testBtDeviceSetCapabilityListener() throws RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        cmsBinder.setCapabilityState(deviceId, CAP_BT_AUDIO, ACTIVE);
        Mockito.verify(listener, Mockito.timeout(100)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY),
                eq(deviceInformation));
    }

    public void testUsbDeviceSetCapabilityListener() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        cmsBinder.setCapabilityState(deviceId, CAP_CARLIFE, ACTIVE);
        Mockito.verify(listener, Mockito.timeout(100)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY),
                eq(deviceInformation));
    }

    public void testBtDeviceChangeCapabilityListener() throws RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        cmsBinder.setCapabilityState(deviceId, CAP_BT_AUDIO, ACTIVE);
        cmsBinder.changeCapability(deviceId, CAP_BT_PHONE, CAP_BT_AUDIO);

        Mockito.verify(listener, Mockito.timeout(100)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY),
                eq(deviceInformation));
    }

    public void testUsbDeviceChangeCapabilityListener() throws RemoteException, IOException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation deviceInformation = cmsBinder.getDeviceInformation(deviceId);

        cmsBinder.setCapabilityState(deviceId, CAP_CARLIFE, ACTIVE);
        cmsBinder.changeCapability(deviceId, CAP_CARPLAY, CAP_CARLIFE);

        Mockito.verify(listener, Mockito.timeout(100)).changedDeviceStatus(eq(deviceId),
                eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY),
                eq(deviceInformation));
    }

    public void testMultiDevicesSetCapabilitiesListener() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        attachDevices(cmsBinder);
        assertFalse(cmsBinder.getDevices().isEmpty());

        cmsBinder.getDevices().forEach(device -> {
            cmsBinder.setCapabilityState(device.getId(), CAP_CARLIFE, ACTIVE);
        });

        Mockito.verify(listener,
                Mockito.timeout(100).times(cmsBinder.getDevices().size())).changedDeviceStatus(
                anyInt(), eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_ACTIVE_CAPABILITY),
                any());
    }

    public void testMultiDevicesChangeCapabilitiesListener() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        attachDevices(cmsBinder);
        assertFalse(cmsBinder.getDevices().isEmpty());

        cmsBinder.getDevices().forEach(device -> {
            cmsBinder.setCapabilityState(device.getId(), CAP_CARLIFE, ACTIVE);
            cmsBinder.changeCapability(device.getId(), CAP_CARPLAY, CAP_CARLIFE);
        });

        Mockito.verify(listener,
                Mockito.timeout(100).times(cmsBinder.getDevices().size())).changedDeviceStatus(
                anyInt(), eq(Constants.ChangedStatusReason.NOTIFY_CHANGED_CAPABILITY), any());
    }

    private void waitAttachBt(ConnectionManagementServiceImpl cmsBinder,
            DefaultBluetoothDevices device) {
        BluetoothDevice bluetoothDevice = device.getBluetoothDevice();
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
    }

    private void waitAttachUsb(ConnectionManagementServiceImpl cmsBinder,
            DefaultUsbDevices usbDevice) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        HardwareRepr hardwareRepr = getHardware();
        hardwareRepr.attachUsbDevice(usbDevice.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    private void attachDevices(ConnectionManagementServiceImpl cmsBinder)
            throws IOException, RemoteException {
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE_1);
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE);
    }
}
