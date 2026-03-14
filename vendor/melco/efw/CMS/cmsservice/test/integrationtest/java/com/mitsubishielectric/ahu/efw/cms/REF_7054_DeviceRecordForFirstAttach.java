/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7054_DeviceRecordForFirstAttach extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private List<DefaultUsbDevices> devicesList;

    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP);

        cmsBinder = getCmsBinder();
    }

    public void testCreateRecordForFirstUsbAttach() throws IOException, RemoteException {
        int DEVICE_ID = 1;
        assertTrue(cmsBinder.getDevices().isEmpty());
        UsbDeviceProto deviceProto = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        waitAttachUsbDevice(cmsBinder, DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        assertFalse(cmsBinder.getDevices().isEmpty());
        DeviceInformation connectedDevice = cmsBinder.getDeviceInformation(DEVICE_ID);
        assertNotNull(connectedDevice);
        assertSame(DEVICE_ID, connectedDevice.getId());
        assertSame(deviceProto.getSerial(), connectedDevice.getName());
        assertEquals(deviceProto.getSerial(), connectedDevice.getExtraData().get(USB_ID));
    }

    public void testAttachSeveralUsbDevices() throws IOException, RemoteException {
        assertTrue(cmsBinder.getDevices().isEmpty());

        int devicesAdded = 0;
        for (DefaultUsbDevices device : devicesList) {
            waitAttachUsbDevice(cmsBinder, device);
            devicesAdded++;
            assertSame(devicesAdded, cmsBinder.getDevices().size());
        }
        assertFalse(cmsBinder.getDevices().isEmpty());

        int deviceId = 0;
        for (DeviceInformation connectedDevice : cmsBinder.getDevices()) {
            assertSame(deviceId + 1, connectedDevice.getId());
            assertSame(devicesList.get(deviceId).getDevice().getSerial(),
                    connectedDevice.getName());
            assertEquals(devicesList.get(deviceId).getDevice().getSerial(),
                    connectedDevice.getExtraData().get(USB_ID));
            deviceId++;
        }
    }

    private boolean attachUsbDevice(DefaultUsbDevices usbDevice) throws IOException {
        HardwareRepr hardwareRepr = getHardware();
        int prevDevicesCount = hardwareRepr.getUsbDevices().size();
        int addedDevNum = hardwareRepr.attachUsbDevice(usbDevice.getDevice());
        return addedDevNum > prevDevicesCount;
    }

    private void waitAttachUsbDevice(ConnectionManagementServiceImpl cmsBinder,
            DefaultUsbDevices usbDevice)
            throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        assertTrue(attachUsbDevice(usbDevice));
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(anyInt(), any(),
                anyBoolean(), anyInt());
    }
}
