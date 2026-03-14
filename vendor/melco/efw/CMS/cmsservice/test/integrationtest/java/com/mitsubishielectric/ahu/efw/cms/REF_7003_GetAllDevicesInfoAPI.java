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
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7003_GetAllDevicesInfoAPI extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private IConnectionManagementServiceListener listener;
    private HardwareRepr hardwareRepr;

    private List<UsbDeviceProto> usbDevices;
    private List<BluetoothDevice> bluetoothDevices;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        hardwareRepr = getHardware();

        usbDevices = Arrays.asList(
                DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice(),
                DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE.getDevice()
        );

        bluetoothDevices = Arrays.asList(
                DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice(),
                DefaultBluetoothDevices.TEST_DEVICE_HEADPHONES.getBluetoothDevice()
        );
    }

    public void testGetInfoWithNoDevices() {
        assertTrue(cmsBinder.getDevices().isEmpty());
    }

    public void testGetInfoAboutSingleUSBDevice() throws IOException, RemoteException {
        int USB_DEVICES_COUNT = 1;
        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        assertTrue(cmsBinder.getDevices().isEmpty());
        hardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(listener, Mockito.timeout(100).times(USB_DEVICES_COUNT)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
        assertFalse(cmsBinder.getDevices().isEmpty());
        assertEquals(USB_DEVICES_COUNT, cmsBinder.getDevices().size());
    }

    public void testGetInfoAboutSingleBtDevice() {
        int BT_DEVICES_COUNT = 1;
        String BT_ADDR_KEY = "BT_ADDR";
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertEquals(BT_DEVICES_COUNT, cmsBinder.getDevices().size());
        assertEquals(bluetoothDevice.getName(),
                cmsBinder.getDevices().get(0).getName());
        assertEquals(bluetoothDevice.getAddress(), cmsBinder.getDevices().get(
                0).getExtraData().get(BT_ADDR_KEY));
    }

    public void testGetInfoAboutUsbAndBtDevices()
            throws IOException, RemoteException {
        int bt_devices_count = bluetoothDevices.size();
        int usb_devices_count = usbDevices.size();

        assertTrue(cmsBinder.getDevices().isEmpty());
        for (BluetoothDevice bluetoothDevice : bluetoothDevices) {
            cmsBinder.addBtDevice(bluetoothDevice.getName(),
                    bluetoothDevice.getAddress());
        }
        assertEquals(bluetoothDevices.size(), cmsBinder.getDevices().size());

        for (UsbDeviceProto usbDevice : usbDevices) {
            hardwareRepr.attachUsbDevice(usbDevice);
        }

        Mockito.verify(listener, Mockito.timeout(150).times(usb_devices_count))
                .onUsbDeviceAttach(
                        anyInt(), any(),
                        anyBoolean(), anyInt());
        assertEquals(bt_devices_count + usb_devices_count, cmsBinder.getDevices().size());
    }
}
