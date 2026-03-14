/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_MERGED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ChangedStatusReason.DEVICE_REMOVED;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.clearInvocations;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.BluetoothDevice;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultBluetoothDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceEvent;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceQuery;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import java.io.IOException;
import java.util.List;

public class REF_7016_NotifyMergedInformation extends BaseOnAppStartIntegrationTest {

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

    public void testNotifyMergedDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        clearInvocations(mListener);
        assertTrue(mCmsBinder.mergeDevices(attachedBtDevice.getExtraData().get(BT_ADDR_KEY),
                attachedUsbDevice.getId()));

        DeviceEvent deviceEvent = new DeviceEvent(attachedBtDevice.getId(),
                DEVICE_MERGED | DEVICE_REMOVED, attachedBtDevice);

        ArgumentCaptor<DeviceEvent> captor = ArgumentCaptor.forClass(DeviceEvent.class);
        verify(mListener, timeout(100)).changedDeviceList(captor.capture());
        List<DeviceEvent> capturedResults = captor.getAllValues();
        assertEquals(1, capturedResults.size());
        checkEventEq(deviceEvent, capturedResults.get(0));
    }

    public void testNotifyMergedDevicesWithDeviceInfo() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        clearInvocations(mListener);
        assertTrue(mCmsBinder.mergeDevices(attachedBtDevice.getExtraData().get(BT_ADDR_KEY),
                attachedUsbDevice.getId()));

        DeviceEvent deviceEvent = new DeviceEvent(attachedBtDevice.getId(),
                DEVICE_MERGED | DEVICE_REMOVED, attachedBtDevice);

        ArgumentCaptor<DeviceEvent> captor = ArgumentCaptor.forClass(DeviceEvent.class);
        verify(mListener, timeout(100)).changedDeviceList(captor.capture());
        List<DeviceEvent> capturedResults = captor.getAllValues();
        assertEquals(1, capturedResults.size());
        checkEventEq(deviceEvent, capturedResults.get(0));
    }

    public void testNotifyMergedDevicesWithWrongDeviceInfo() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevicesByQuery(new DeviceQuery()).isEmpty());

        UsbDeviceProto usbDevice = DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice();
        BluetoothDevice bluetoothDevice = DefaultBluetoothDevices.TEST_DEVICE.getBluetoothDevice();
        attachUsbDevice(usbDevice);
        attachBtDevice(bluetoothDevice);
        DeviceInformation attachedUsbDevice = getAttachedUsbDevice(usbDevice);
        DeviceInformation attachedBtDevice = getAttachedBtDevice(bluetoothDevice);

        clearInvocations(mListener);
        assertTrue(mCmsBinder.mergeDevices(attachedBtDevice.getExtraData().get(BT_ADDR_KEY),
                attachedUsbDevice.getId()));

        DeviceEvent deviceEvent = new DeviceEvent(attachedBtDevice.getId(),
                DEVICE_MERGED | DEVICE_REMOVED, new DeviceInformation());

        ArgumentCaptor<DeviceEvent> captor = ArgumentCaptor.forClass(DeviceEvent.class);
        verify(mListener, timeout(100)).changedDeviceList(captor.capture());

        List<DeviceEvent> capturedResults = captor.getAllValues();
        assertEquals(1, capturedResults.size());
        assertEquals(deviceEvent.getDeviceId(), capturedResults.get(0).getDeviceId());
        assertEquals(deviceEvent.getReason(), capturedResults.get(0).getReason());
        assertNotEquals(deviceEvent.getDeviceInformation(),
                capturedResults.get(0).getDeviceInformation());
    }

    public void attachUsbDevice(UsbDeviceProto usbDeviceProto) throws IOException, RemoteException {
        mHardwareRepr.attachUsbDevice(usbDeviceProto);
        verify(mListener, Mockito.timeout(100).times(1)).onUsbDeviceAttach(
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

    private void checkEventEq(DeviceEvent expected, DeviceEvent actual) {
        assertEquals(expected.getDeviceId(), actual.getDeviceId());
        assertEquals(expected.getReason(), actual.getReason());
        assertEquals(expected.getDeviceInformation(), actual.getDeviceInformation());
    }

}
