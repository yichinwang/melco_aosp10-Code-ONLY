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
import java.util.Map;
import java.util.Set;

public class REF_7005_AddRemoveModifyDeviceExtraData extends BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl cmsBinder;
    private IConnectionManagementServiceListener listener;
    private HardwareRepr hardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        listener = Mockito.mock(IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);
        hardwareRepr = getHardware();
    }

    public void testModifyUsbDeviceExtraData() throws IOException, RemoteException {
        int USB_DEVICES_COUNT = 1;
        String TEST_VALUE = "test";

        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsbDevice(USB_DEVICES_COUNT, generateUsbDevice());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertNotSame(TEST_VALUE, entry.getValue());
        }

        Set<String> extraDataKeys = cmsBinder.getDevices().get(0).getExtraData().keySet();
        extraDataKeys.forEach(
                key -> cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), key,
                        TEST_VALUE)
        );

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertSame(TEST_VALUE, entry.getValue());
        }
    }

    public void testAddUsbDeviceExtraData() throws IOException, RemoteException {
        int USB_DEVICES_COUNT = 1;
        String TEST_KEY = "testKey";
        String TEST_VALUE = "test";

        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsbDevice(USB_DEVICES_COUNT, generateUsbDevice());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertNotSame(TEST_KEY, entry.getKey());
        }

        cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), TEST_KEY, TEST_VALUE);

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertEquals(TEST_VALUE, deviceExtraData.get(TEST_KEY));
    }

    public void testRemoveUsbDeviceExtraData() throws RemoteException, IOException {
        int USB_DEVICES_COUNT = 1;

        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsbDevice(USB_DEVICES_COUNT, generateUsbDevice());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertFalse(deviceExtraData.isEmpty());

        Set<String> extraDataKeys = cmsBinder.getDevices().get(0).getExtraData().keySet();
        extraDataKeys.forEach(
                key -> cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), key,
                        null)
        );

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertTrue(deviceExtraData.isEmpty());
    }

    public void testModifyBtDeviceExtraData() {
        String TEST_VALUE = "test";

        BluetoothDevice bluetoothDevice = createBtDevice();
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertNotSame(TEST_VALUE, entry.getValue());
        }

        Set<String> extraDataKeys = cmsBinder.getDevices().get(0).getExtraData().keySet();
        extraDataKeys.forEach(
                key -> cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), key,
                        TEST_VALUE)
        );

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertSame(TEST_VALUE, entry.getValue());
        }
    }

    public void testAddBtDeviceExtraData() {
        String TEST_KEY = "testKey";
        String TEST_VALUE = "test";

        BluetoothDevice bluetoothDevice = createBtDevice();
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertNotSame(TEST_KEY, entry.getKey());
        }

        cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), TEST_KEY, TEST_VALUE);

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertEquals(TEST_VALUE, deviceExtraData.get(TEST_KEY));
    }

    public void testRemoveBtDeviceExtraData() {
        BluetoothDevice bluetoothDevice = createBtDevice();
        assertTrue(cmsBinder.getDevices().isEmpty());
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
        assertFalse(cmsBinder.getDevices().isEmpty());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertFalse(deviceExtraData.isEmpty());

        Set<String> extraDataKeys = cmsBinder.getDevices().get(0).getExtraData().keySet();
        extraDataKeys.forEach(
                key -> cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), key,
                        null)
        );

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertTrue(deviceExtraData.isEmpty());
    }

    public void testModifyOneOfDeviceExtraData() throws IOException, RemoteException {
        int USB_DEVICES_COUNT = 1;
        String TEST_KEY = "testKey";
        String TEST_VALUE = "test";

        assertTrue(cmsBinder.getDevices().isEmpty());
        waitAttachUsbDevice(USB_DEVICES_COUNT, generateUsbDevice());

        BluetoothDevice bluetoothDevice = createBtDevice();
        cmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());

        assertSame(2, cmsBinder.getDevices().size());

        Map<String, String> deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        for (Map.Entry<String, String> entry : deviceExtraData.entrySet()) {
            assertNotSame(TEST_KEY, entry.getKey());
        }

        cmsBinder.setDeviceExtraData(cmsBinder.getDevices().get(0).getId(), TEST_KEY, TEST_VALUE);

        deviceExtraData = cmsBinder.getDevices().get(0).getExtraData();
        assertEquals(TEST_VALUE, deviceExtraData.get(TEST_KEY));
        deviceExtraData = cmsBinder.getDevices().get(1).getExtraData();
        assertNull(deviceExtraData.get(TEST_KEY));
    }

    private void waitAttachUsbDevice(int devicesCount, UsbDeviceProto usbDevice)
            throws IOException, RemoteException {
        hardwareRepr.attachUsbDevice(usbDevice);
        Mockito.verify(listener, Mockito.timeout(100).times(devicesCount)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    static private UsbDeviceProto generateUsbDevice() {
        return DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
    }

    static private BluetoothDevice createBtDevice() {
        return DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
    }
}
