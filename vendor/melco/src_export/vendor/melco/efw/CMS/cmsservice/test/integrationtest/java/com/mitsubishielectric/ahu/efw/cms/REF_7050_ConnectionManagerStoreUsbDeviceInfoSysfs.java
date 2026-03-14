/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_BUSNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_DEVNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_PORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_SYSFS_ENT;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.cms.representation.utils.CollectionUtils;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7050_ConnectionManagerStoreUsbDeviceInfoSysfs extends
        BaseOnAppStartIntegrationTest {

    private ConnectionManagementServiceImpl mCmsBinder;
    private HardwareRepr mHardwareRepr;
    private List<DefaultUsbDevices> mDevicesList;

    @Override
    protected void setUp() {
        super.setUp();
        mCmsBinder = getCmsBinder();
        mHardwareRepr = getHardware();

        mDevicesList = Arrays.asList(TYPICAL_TEST_DEVICE, TYPICAL_TEST_DEVICE_IPHONE,
                TYPICAL_TEST_DEVICE_123_AOAP);
    }

    public void testExtraDataOfAttachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation deviceInformation = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, deviceInformation);

        assertTrue(isExtraDataFieldsExists(deviceInformation));
    }

    public void testExtraDataOfDetachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation deviceInformation = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, deviceInformation);

        waitDetachUsb(TYPICAL_TEST_DEVICE);

        assertTrue(isExtraDataFieldsExistsAfterDetachEvent(deviceInformation));
    }

    public void testExtraDataOfManyAttachedDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            checkUsbDevice(device, waitAttachUsb(device));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertTrue(isExtraDataFieldsExists(device));
        }
    }

    public void testExtraDataOfManyDetachedDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            checkUsbDevice(device, waitAttachUsb(device));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DefaultUsbDevices device : mDevicesList) {
            waitDetachUsb(device);
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertTrue(isExtraDataFieldsExistsAfterDetachEvent(device));
        }
    }

    private DeviceInformation waitAttachUsb(DefaultUsbDevices device)
            throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);

        attachUsb(device);

        verify(listener, timeout(100).times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(),
                anyInt());

        return CollectionUtils.getLastItem(mCmsBinder.getDevices());
    }

    private void attachUsb(DefaultUsbDevices device) throws IOException {
        mHardwareRepr.attachUsbDevice(device.getDevice());
    }

    private void waitDetachUsb(DefaultUsbDevices device) throws RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);

        mHardwareRepr.detachUsbDevice(device.getDevice());

        verify(listener, timeout(100).times(1)).onUsbDeviceDetach(anyInt(), any(), anyBoolean(),
                anyInt());
    }

    private void checkUsbDevice(DefaultUsbDevices basicDevice,
            DeviceInformation attachedDevice) {
        assertEquals(basicDevice.getDevice().getSerial(), attachedDevice.getName());
        assertEquals(String.valueOf(basicDevice.getDevice().getIdProduct()),
                attachedDevice.getExtraData().get(USB_IDPRODUCT));
        assertEquals(String.valueOf(basicDevice.getDevice().getIdVendor()),
                attachedDevice.getExtraData().get(USB_IDVENDOR));
    }

    private boolean isExtraDataFieldsExists(DeviceInformation device) {
        boolean devNumExists = device.getExtraData().containsKey(USB_DEVNUM);
        boolean busNumExists = device.getExtraData().containsKey(USB_BUSNUM);
        boolean usbIdExists = device.getExtraData().containsKey(USB_ID);
        boolean usbProductIdExists = device.getExtraData().containsKey(USB_IDPRODUCT);
        boolean usbVendorIdExists = device.getExtraData().containsKey(USB_IDVENDOR);
        boolean usbPortNumExists = device.getExtraData().containsKey(USB_PORTNUM);
        boolean hubPortNumExists = device.getExtraData().containsKey(USB_HUBPORTNUM);
        boolean sysfsEntryExists = device.getExtraData().containsKey(USB_SYSFS_ENT);
        return (devNumExists && busNumExists && usbIdExists && usbProductIdExists
                && usbVendorIdExists && usbPortNumExists && hubPortNumExists && sysfsEntryExists);
    }

    private boolean isExtraDataFieldsExistsAfterDetachEvent(DeviceInformation device) {
        boolean devNumExists = device.getExtraData().containsKey(USB_DEVNUM);
        boolean usbIdExists = device.getExtraData().containsKey(USB_ID);
        boolean usbProductIdExists = device.getExtraData().containsKey(USB_IDPRODUCT);
        boolean usbVendorIdExists = device.getExtraData().containsKey(USB_IDVENDOR);
        boolean sysfsEntryExists = device.getExtraData().containsKey(USB_SYSFS_ENT);
        return (devNumExists && usbIdExists && usbProductIdExists
                && usbVendorIdExists && sysfsEntryExists);
    }
}
