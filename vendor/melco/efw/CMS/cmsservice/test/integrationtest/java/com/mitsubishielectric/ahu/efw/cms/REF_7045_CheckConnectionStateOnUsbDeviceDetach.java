/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.ConnectionMethodKey.CONN_USB;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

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

public class REF_7045_CheckConnectionStateOnUsbDeviceDetach extends BaseOnAppStartIntegrationTest {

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

    public void testSingleDeviceConnectionStateAfterDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation attachedDevice = mCmsBinder.getDevices()
                .stream()
                .findFirst()
                .orElse(null);
        assertNotNull(attachedDevice);

        checkUsbDevice(TYPICAL_TEST_DEVICE, attachedDevice);
        assertTrue(attachedDevice.getConnected().contains(CONN_USB));

        waitDetachUsb(TYPICAL_TEST_DEVICE);
        attachedDevice = mCmsBinder.getDevices().stream().findFirst().orElse(null);
        assertNotNull(attachedDevice);

        checkUsbDevice(TYPICAL_TEST_DEVICE, attachedDevice);
        assertFalse(attachedDevice.getConnected().contains(CONN_USB));
    }

    public void testMultiDevicesConnectionStateAfterDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        int counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkUsbDevice(mDevicesList.get(counter), device);
            counter++;
        }
        assertTrue(isAllDevicesHaveConnUsb(mCmsBinder.getDevices()));

        for (DefaultUsbDevices device : mDevicesList) {
            waitDetachUsb(device);
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkUsbDevice(mDevicesList.get(counter), device);
            counter++;
        }
        assertTrue(isAllDevicesHaveNoConnUsb(mCmsBinder.getDevices()));
    }

    public void testRandomDeviceConnectionStateAfterDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        int counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkUsbDevice(mDevicesList.get(counter), device);
            counter++;
        }
        assertTrue(isAllDevicesHaveConnUsb(mCmsBinder.getDevices()));

        int randomDeviceId = new Random().nextInt(mCmsBinder.getDevices().size());
        DeviceInformation deviceForDetach = mCmsBinder.getDevices().get(randomDeviceId);
        waitDetachUsb(deviceForDetach);
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkUsbDevice(mDevicesList.get(counter), device);
            counter++;
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            if (device.getName().equals(deviceForDetach.getName())) {
                assertFalse(device.getConnected().contains(CONN_USB));
            } else {
                assertTrue(device.getConnected().contains(CONN_USB));
            }
        }
    }

    private void waitAttachUsb(DefaultUsbDevices device) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);

        attachUsb(device);

        verify(listener, timeout(100).times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(),
                anyInt());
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

    private void waitDetachUsb(DeviceInformation device) throws RemoteException {
        DefaultUsbDevices usbDevice = getDeviceByName(device.getName());
        assertNotNull(usbDevice);
        waitDetachUsb(usbDevice);
    }

    private boolean isAllDevicesHaveConnUsb(List<DeviceInformation> devices) {
        boolean result = true;
        for (DeviceInformation device : devices) {
            if (!device.getConnected().contains(CONN_USB)) {
                result = false;
            }
        }
        return result;
    }

    private boolean isAllDevicesHaveNoConnUsb(List<DeviceInformation> devices) {
        boolean result = true;
        for (DeviceInformation device : devices) {
            if (device.getConnected().contains(CONN_USB)) {
                result = false;
            }
        }
        return result;
    }

    private DefaultUsbDevices getDeviceByName(String name) {
        DefaultUsbDevices result = null;
        for (DefaultUsbDevices device : mDevicesList) {
            if (device.getDevice().getSerial().equals(name)) {
                result = device;
            }
        }
        return result;
    }

    private void checkUsbDevice(DefaultUsbDevices basicDevice,
            DeviceInformation attachedDevice) {
        assertEquals(basicDevice.getDevice().getSerial(), attachedDevice.getName());
        assertEquals(String.valueOf(basicDevice.getDevice().getIdProduct()),
                attachedDevice.getExtraData().get(USB_IDPRODUCT));
        assertEquals(String.valueOf(basicDevice.getDevice().getIdVendor()),
                attachedDevice.getExtraData().get(USB_IDVENDOR));
    }
}
