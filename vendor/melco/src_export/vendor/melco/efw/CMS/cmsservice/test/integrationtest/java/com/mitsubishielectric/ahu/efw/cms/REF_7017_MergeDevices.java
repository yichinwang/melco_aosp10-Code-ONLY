/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;

import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class REF_7017_MergeDevices extends BaseOnAppStartIntegrationTest {

    private final String BT_ADDR_KEY = "BT_ADDR";
    private ConnectionManagementServiceImpl mCmsBinder;
    private IConnectionManagementServiceListener mListener;
    private HardwareRepr mHardwareRepr;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mListener = Mockito.mock(IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(mListener);
        mHardwareRepr = getHardware();
    }

    public void testMergeDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        assertNotEquals(attachedUsbDevice.getId(), attachedBtDevice.getId());
        assertEquals(2, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());
        assertNotEquals(attachedUsbDevice.getName(), attachedBtDevice.getName());

        assertTrue(mCmsBinder.mergeDevices(attachedBtDevice.getExtraData().get(BT_ADDR_KEY),
                attachedUsbDevice.getId()));

        assertEquals(1, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());

        Optional<DeviceInformation> mergedDeviceOptional = mCmsBinder
                .getDevicesByQuery(new DeviceQuery()
                        .eqBTMac(bluetoothDevice.getAddress())
                        .matchExtra(USB_ID, usbDevice.getSerial()))
                .stream().findFirst();
        assertTrue(mergedDeviceOptional.isPresent());

        mergedDeviceOptional.ifPresent(deviceInformation -> assertEquals(attachedUsbDevice.getId(),
                deviceInformation.getId()));
        mergedDeviceOptional.ifPresent(deviceInformation -> assertEquals(attachedBtDevice.getName(),
                deviceInformation.getName()));
    }

    public void testMergeDevicesWrongUsbId() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        assertNotEquals(attachedUsbDevice.getId(), attachedBtDevice.getId());
        assertEquals(2, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());
        assertNotEquals(attachedUsbDevice.getName(), attachedBtDevice.getName());

        assertFalse(mCmsBinder.mergeDevices(attachedBtDevice.getExtraData().get(BT_ADDR_KEY), 3));
    }

    public void testMergeDevicesWrongBtADDRKEY() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        assertNotEquals(attachedUsbDevice.getId(), attachedBtDevice.getId());
        assertEquals(2, mCmsBinder.getDevicesByQuery(new DeviceQuery()).size());
        assertNotEquals(attachedUsbDevice.getName(), attachedBtDevice.getName());

        assertFalse(mCmsBinder.mergeDevices(DefaultBluetoothDevices.TEST_DEVICE_1
                .getBluetoothDevice().getAddress(), attachedUsbDevice.getId()));
    }

    public void attachUsbDevice(UsbDeviceProto usbDeviceProto) throws IOException, RemoteException {
        mHardwareRepr.attachUsbDevice(usbDeviceProto);
        Mockito.verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
                anyInt(), any(), anyBoolean(), anyInt());
    }

    public void attachBtDevice(BluetoothDevice bluetoothDevice) {
        mCmsBinder.addBtDevice(bluetoothDevice.getName(), bluetoothDevice.getAddress());
    }

    public DeviceInformation getAttachedUsbDevice(UsbDeviceProto usbDevice) {
        List<DeviceInformation> devices = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().matchExtra(USB_ID, usbDevice.getSerial()));
        DeviceInformation attachedUsbDevice = new DeviceInformation();
        if (!devices.isEmpty()) {
            attachedUsbDevice = devices.get(0);
        }
        return attachedUsbDevice;
    }

    public DeviceInformation getAttachedBtDevice(BluetoothDevice bluetoothDevice) {
        List<DeviceInformation> devices = mCmsBinder.getDevicesByQuery(
                new DeviceQuery().eqBTMac(bluetoothDevice.getAddress()));
        DeviceInformation attachedBtDevice = new DeviceInformation();
        if (!devices.isEmpty()) {
            attachedBtDevice = devices.get(0);
        }
        return attachedBtDevice;
    }
}
