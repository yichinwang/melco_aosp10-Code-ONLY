/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_BT_PHONE;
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

public class REF_7006_GetDevicesByLastCapability extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
    }

    public void testGetBtDeviceByCapability() {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        assertSame(deviceId, cmsBinder.getLastUsedDeviceId(CAP_INVALID));
        cmsBinder.setCapabilityState(deviceId, CAP_BT_PHONE, ACTIVE);
        assertSame(deviceId, cmsBinder.getLastUsedDeviceId(CAP_BT_PHONE));
    }

    public void testGetUsbDeviceByCapability() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_CARPLAY);
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = cmsBinder.getDevices().get(0).getId();
        assertSame(deviceId, cmsBinder.getLastUsedDeviceId(CAP_INVALID));
        cmsBinder.setCapabilityState(deviceId, CAP_CARPLAY, ACTIVE);
        assertSame(deviceId, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
    }

    public void testGetBtDeviceWithNoCapability() {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        assertSame(-1, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
        assertSame(cmsBinder.getDevices().get(0).getId(),
                cmsBinder.getLastUsedDeviceId(CAP_INVALID));
    }

    public void testGetUsbDeviceWithNoCapability() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());

        assertSame(-1, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
        assertSame(cmsBinder.getDevices().get(0).getId(),
                cmsBinder.getLastUsedDeviceId(CAP_INVALID));
    }

    public void testGetMultiDevicesWithCapability() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE);
        waitAttachUsb(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP);
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE);
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE_1);
        waitAttachBt(cmsBinder, DefaultBluetoothDevices.TEST_DEVICE_HEADPHONES);
        assertFalse(cmsBinder.getDevices().isEmpty());

        assertSame(1, cmsBinder.getLastUsedDeviceId(CAP_INVALID));
        cmsBinder.setCapabilityState(1, CAP_CARPLAY, ACTIVE);
        assertSame(1, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
        cmsBinder.setCapabilityState(6, CAP_BT_PHONE, ACTIVE);
        assertNotSame(5, cmsBinder.getLastUsedDeviceId(CAP_BT_PHONE));
        assertSame(6, cmsBinder.getLastUsedDeviceId(CAP_BT_PHONE));
        cmsBinder.setCapabilityState(2, CAP_CARPLAY, ACTIVE);
        assertNotSame(1, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
        assertSame(2, cmsBinder.getLastUsedDeviceId(CAP_CARPLAY));
        cmsBinder.setCapabilityState(5, CAP_BT_PHONE, ACTIVE);
        assertSame(5, cmsBinder.getLastUsedDeviceId(CAP_BT_PHONE));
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
}
