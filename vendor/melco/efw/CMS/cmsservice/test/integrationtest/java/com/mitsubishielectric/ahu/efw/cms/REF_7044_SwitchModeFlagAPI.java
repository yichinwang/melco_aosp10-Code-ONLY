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
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;

import org.mockito.Mockito;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;

public class REF_7044_SwitchModeFlagAPI extends BaseOnAppStartIntegrationTest {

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

    public void testSetSwitchModeForAttachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
        mCmsBinder.setSwitchModeFlag(testDevice.getId());
        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testSetUnSetSwitchModeForAttachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
        mCmsBinder.setSwitchModeFlag(testDevice.getId());
        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));

        mCmsBinder.unsetSwitchModeFlag(testDevice.getId());
        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testSetSwitchModeForManyDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
            assertFalse(mCmsBinder.getDevices().isEmpty());
            checkUsbDevice(device, mCmsBinder.getDevices().get(mCmsBinder.getDevices().size() - 1));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            mCmsBinder.setSwitchModeFlag(device.getId());
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertTrue(mCmsBinder.isRoleSwitch(device.getId()));
        }
    }

    public void testSetUnSetSwitchModeForManyDevices() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            waitAttachUsb(device);
            assertFalse(mCmsBinder.getDevices().isEmpty());
            checkUsbDevice(device, mCmsBinder.getDevices().get(mCmsBinder.getDevices().size() - 1));
        }

        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            mCmsBinder.setSwitchModeFlag(device.getId());
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertTrue(mCmsBinder.isRoleSwitch(device.getId()));
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            mCmsBinder.unsetSwitchModeFlag(device.getId());
        }

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            assertFalse(mCmsBinder.isRoleSwitch(device.getId()));
        }
    }

    public void testSwitchModeStatusDetachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        mCmsBinder.setSwitchModeFlag(testDevice.getId());

        waitDetachUsb(TYPICAL_TEST_DEVICE);

        testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testSwitchModeUnsetDetachedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        mCmsBinder.setSwitchModeFlag(testDevice.getId());

        waitDetachUsb(TYPICAL_TEST_DEVICE);

        testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));

        mCmsBinder.unsetSwitchModeFlag(testDevice.getId());
        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testSetSwitchModeAfterDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        waitDetachUsb(TYPICAL_TEST_DEVICE);

        testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        mCmsBinder.setSwitchModeFlag(testDevice.getId());
        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testUnSetSwitchModeForUnsettedDevice() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice);

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
        mCmsBinder.unsetSwitchModeFlag(testDevice.getId());
        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
    }

    public void testSetSwitchModeForNoDevice() {
        int FAKE_ID = 1;
        assertTrue(mCmsBinder.getDevices().isEmpty());
        mCmsBinder.setSwitchModeFlag(FAKE_ID);
        assertFalse(mCmsBinder.isRoleSwitch(FAKE_ID));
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
