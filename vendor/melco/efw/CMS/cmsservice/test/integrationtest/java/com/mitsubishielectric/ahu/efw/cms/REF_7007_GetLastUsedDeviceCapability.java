/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARLIFE;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_INVALID;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapabilityState.ACTIVE;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;

public class REF_7007_GetLastUsedDeviceCapability extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private BluetoothDevice bluetoothDevice;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
    }

    public void testGetLastUsedCapabilityForUsbDevice() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARPLAY);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        cmsBinder.setCapabilityState(deviceId, CAP_CARPLAY, ACTIVE);
        assertSame(CAP_CARPLAY, cmsBinder.getLastActivedCapability(deviceId));
    }

    public void testGetLastUsedCapabilityForBtDevice() {
        cmsBinder.addBtDevice(
                bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        cmsBinder.setCapabilityState(deviceId, CAP_BT_PHONE, ACTIVE);
        assertSame(CAP_BT_PHONE, cmsBinder.getLastActivedCapability(deviceId));
    }

    public void testGetNoLastUsedCapabilityForUsbDevice() throws IOException, RemoteException {
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        assertSame(CAP_INVALID, cmsBinder.getLastActivedCapability(deviceId));
    }

    public void testGetNoLastUsedCapabilityForBtDevice() {
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        assertSame(CAP_INVALID, cmsBinder.getLastActivedCapability(deviceId));
    }

    public void testGetLastUsedCapabilityForDevicesWithDifferentStatus()
            throws IOException, RemoteException {
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARLIFE_3_1_3);
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertSame(2, cmsBinder.getDevices().size());

        int firstDeviceId = cmsBinder.getDevices().get(0).getId();
        int secondDeviceId = cmsBinder.getDevices().get(1).getId();
        cmsBinder.setCapabilityState(secondDeviceId, CAP_BT_PHONE, ACTIVE);
        assertSame(CAP_INVALID, cmsBinder.getLastActivedCapability(firstDeviceId));
        assertSame(CAP_BT_PHONE, cmsBinder.getLastActivedCapability(secondDeviceId));
        cmsBinder.setCapabilityState(firstDeviceId, CAP_CARLIFE, ACTIVE);
        assertSame(CAP_CARLIFE, cmsBinder.getLastActivedCapability(firstDeviceId));
    }

    private void waitAttachUsb(ConnectionManagementServiceImpl cmsBinder,
            DefaultUsbDevices usbDevice) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        HardwareRepr hardwareRepr = getHardware();
        hardwareRepr.attachUsbDevice(
                usbDevice.getDevice());
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }
}
