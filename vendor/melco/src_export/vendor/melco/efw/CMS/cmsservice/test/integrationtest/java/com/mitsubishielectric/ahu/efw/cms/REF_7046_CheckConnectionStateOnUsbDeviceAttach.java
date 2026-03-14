/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.DEVICE_NULL;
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

public class REF_7046_CheckConnectionStateOnUsbDeviceAttach extends BaseOnAppStartIntegrationTest {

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

    public void testSingleUsbDeviceActtach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation attachedDevice = mCmsBinder.getDevices()
                .stream()
                .findFirst()
                .orElse(null);
        assertNotNull(attachedDevice);

        checkAttachedUsbDevice(TYPICAL_TEST_DEVICE, attachedDevice);

        assertTrue(attachedDevice.getConnected().contains(CONN_USB));
    }

    public void testMultiUsbDevicesAttach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
        }

        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        int counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkAttachedUsbDevice(mDevicesList.get(counter), device);
            assertTrue(device.getConnected().contains(CONN_USB));
            counter++;
        }
    }

    public void testNullUsbDeviceAttach() throws IOException, RemoteException {
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        int counter = 0;
        for (DeviceInformation device : mCmsBinder.getDevices()) {
            checkAttachedUsbDevice(mDevicesList.get(counter), device);
            assertTrue(device.getConnected().contains(CONN_USB));
            counter++;
        }

        waitAttachUsb(DEVICE_NULL);
        assertNotSame(mDevicesList.size() + 1, mCmsBinder.getDevices().size());
    }

    private void waitAttachUsb(DefaultUsbDevices device) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);

        attachUsb(device);

        int times = 1;
        if (device.getDevice().getSerial() == null) {
            times = 0;
        }

        verify(listener, timeout(100).times(times)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(),
                anyInt());
    }

    private void attachUsb(DefaultUsbDevices device) throws IOException {
        mHardwareRepr.attachUsbDevice(device.getDevice());
    }

    private void checkAttachedUsbDevice(DefaultUsbDevices basicDevice,
            DeviceInformation attachedDevice) {
        assertEquals(basicDevice.getDevice().getSerial(), attachedDevice.getName());
        assertEquals(String.valueOf(basicDevice.getDevice().getIdProduct()),
                attachedDevice.getExtraData().get(USB_IDPRODUCT));
        assertEquals(String.valueOf(basicDevice.getDevice().getIdVendor()),
                attachedDevice.getExtraData().get(USB_IDVENDOR));
    }
}
