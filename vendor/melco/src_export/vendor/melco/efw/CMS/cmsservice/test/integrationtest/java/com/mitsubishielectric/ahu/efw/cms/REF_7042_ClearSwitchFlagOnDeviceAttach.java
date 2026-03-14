/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_123_AOAP;
import static com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices.TYPICAL_TEST_DEVICE_IPHONE;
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
import com.mitsubishielectric.ahu.efw.cms.representation.utils.CollectionUtils;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7042_ClearSwitchFlagOnDeviceAttach extends BaseOnAppStartIntegrationTest {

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

    public void testClearSwitchFlagOnDeviceAttach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);
        assertFalse(mCmsBinder.getDevices().isEmpty());

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
        mCmsBinder.setSwitchModeFlag(testDevice.getId());

        waitDetachUsb(TYPICAL_TEST_DEVICE);
        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));

        waitAttachUsb(TYPICAL_TEST_DEVICE);
        testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testClearSwitchFlagOnManyDevicesAttach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            checkUsbDevice(device, waitAttachUsb(device));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertFalse(mCmsBinder.isRoleSwitch(device.getId()));
            mCmsBinder.setSwitchModeFlag(device.getId());
        }

        for (DefaultUsbDevices device : mDevicesList) {
            waitDetachUsb(device);
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertTrue(mCmsBinder.isRoleSwitch(device.getId()));
        }

        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertFalse(mCmsBinder.isRoleSwitch(device.getId()));
        }
    }

    public void testClearSwitchFlagForFirstAttach() throws IOException, RemoteException {
        int DEVICE_ID = 1;
        assertTrue(mCmsBinder.getDevices().isEmpty());
        assertFalse(mCmsBinder.isRoleSwitch(DEVICE_ID));

        mCmsBinder.setSwitchModeFlag(DEVICE_ID);

        waitAttachUsb(TYPICAL_TEST_DEVICE);
        assertFalse(mCmsBinder.getDevices().isEmpty());

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);
        assertSame(DEVICE_ID, testDevice.getId());

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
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

        detachUsb(device);

        verify(listener, timeout(100).times(1)).onUsbDeviceDetach(anyInt(), any(), anyBoolean(),
                anyInt());
    }

    private void detachUsb(DefaultUsbDevices device) {
        mHardwareRepr.detachUsbDevice(device.getDevice());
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
