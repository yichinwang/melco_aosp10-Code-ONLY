/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

public class REF_7053_NotCreateRecordForSecondDeviceAttach extends BaseOnAppStartIntegrationTest {

    private List<DefaultUsbDevices> devicesList;
    private ConnectionManagementServiceImpl cmsBinder;
    private HardwareRepr hardwareRepr;


    @Override
    protected void setUp() {
        super.setUp();
        devicesList = Arrays.asList(DefaultUsbDevices.TYPICAL_TEST_DEVICE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE,
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP);

        hardwareRepr = getHardware();
        cmsBinder = getCmsBinder();
    }

    public void testNoCreateRecordForSecondSingleUsbAttach()
            throws IOException, RemoteException {
        DefaultUsbDevices device = DefaultUsbDevices.TYPICAL_TEST_DEVICE;
        String deviceSerial = device.getDevice().getSerial();

        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsbDevice(device);
        assertFalse(cmsBinder.getDevices().isEmpty());
        int deviceId = cmsBinder.getDevices().get(0).getId();
        DeviceInformation connectedDevice = cmsBinder.getDeviceInformation(deviceId);
        assertNotNull(connectedDevice);
        assertEquals(deviceSerial, connectedDevice.getExtraData().get(USB_ID));
        assertTrue(connectedDevice.getConnected().contains(CONN_USB));

        waitDetachUsbDevice(device);
        connectedDevice = cmsBinder.getDeviceInformation(deviceId);
        assertNotNull(connectedDevice);
        assertFalse(connectedDevice.getConnected().contains(CONN_USB));

        waitAttachUsbDevice(device);
        assertFalse(cmsBinder.getDevices().isEmpty());
        assertSame(deviceId, cmsBinder.getDevices().get(0).getId());
        connectedDevice = cmsBinder.getDeviceInformation(deviceId);
        assertNotNull(connectedDevice);
        assertTrue(connectedDevice.getConnected().contains(CONN_USB));
        assertEquals(deviceSerial, connectedDevice.getExtraData().get(USB_ID));
    }

    public void testNoCreateRecordForSecondMultiUsbAttach()
            throws IOException, RemoteException {
        int DEVICE_POSITION = new Random().nextInt(devicesList.size());
        DefaultUsbDevices testDevice = devicesList.get(DEVICE_POSITION);
        String deviceSerial = testDevice.getDevice().getSerial();

        assertTrue(cmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : devicesList) {
            waitAttachUsbDevice(device);
        }
        assertSame(devicesList.size(), cmsBinder.getDevices().size());

        int deviceId = cmsBinder.getDevices().get(DEVICE_POSITION).getId();
        DeviceInformation connectedDevice = cmsBinder.getDeviceInformation(deviceId);
        assertNotNull(connectedDevice);
        assertEquals(testDevice.getDevice().getSerial(),
                connectedDevice.getExtraData().get(USB_ID));
        assertTrue(connectedDevice.getConnected().contains(CONN_USB));

        waitDetachUsbDevice(testDevice);
        assertEquals(connectedDevice, cmsBinder.getDeviceInformation(deviceId));
        assertFalse(connectedDevice.getConnected().contains(CONN_USB));

        waitAttachUsbDevice(testDevice);
        assertTrue(cmsBinder.getDevices().contains(connectedDevice));
        assertSame(DEVICE_POSITION, cmsBinder.getDevices().indexOf(connectedDevice));
        assertSame(deviceId, cmsBinder.getDevices().get(DEVICE_POSITION).getId());
        assertEquals(connectedDevice, cmsBinder.getDeviceInformation(deviceId));
        assertTrue(connectedDevice.getConnected().contains(CONN_USB));
        assertEquals(deviceSerial, connectedDevice.getExtraData().get(USB_ID));
    }

    private boolean attachUsbDevice(DefaultUsbDevices usbDevice) throws IOException {
        int prevDevicesCount = hardwareRepr.getUsbDevices().size();
        int addedDevNum = hardwareRepr.attachUsbDevice(usbDevice.getDevice());
        return addedDevNum > prevDevicesCount;
    }

    private void detachUsbDevice(DefaultUsbDevices usbDevice) {
        hardwareRepr.detachUsbDevice(usbDevice.getDevice());
    }

    private void waitAttachUsbDevice(DefaultUsbDevices usbDevice)
            throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        assertTrue(attachUsbDevice(usbDevice));
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(anyInt(), any(),
                anyBoolean(), anyInt());
    }

    private void waitDetachUsbDevice(DefaultUsbDevices usbDevice) throws RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        detachUsbDevice(usbDevice);
        Mockito.verify(listener, Mockito.timeout(100).times(1)).onUsbDeviceDetach(anyInt(), any(),
                anyBoolean(), anyInt());
    }
}
