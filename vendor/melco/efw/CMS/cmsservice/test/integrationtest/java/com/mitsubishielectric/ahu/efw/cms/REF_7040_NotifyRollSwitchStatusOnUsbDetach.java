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
import static org.mockito.ArgumentMatchers.eq;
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
import java.util.Random;

public class REF_7040_NotifyRollSwitchStatusOnUsbDetach extends BaseOnAppStartIntegrationTest {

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

    public void testNotifyActiveRollSwitchStatusOnDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        assertTrue(checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice));

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));
        mCmsBinder.setSwitchModeFlag(testDevice.getId());
        assertTrue(mCmsBinder.isRoleSwitch(testDevice.getId()));

        waitDetachAndCheckUsbSwitchStatus(TYPICAL_TEST_DEVICE, testDevice.getId(), true);
    }

    public void testNotifyNonActiveRollSwitchStatusOnDetach() throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        waitAttachUsb(TYPICAL_TEST_DEVICE);

        DeviceInformation testDevice = mCmsBinder.getDevices().get(0);
        assertTrue(checkUsbDevice(TYPICAL_TEST_DEVICE, testDevice));

        assertFalse(mCmsBinder.isRoleSwitch(testDevice.getId()));

        waitDetachAndCheckUsbSwitchStatus(TYPICAL_TEST_DEVICE, testDevice.getId(), false);
    }

    public void testNotifyActiveRollSwitchManyDevicesOnDetach()
            throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            checkUsbDevice(device, waitAttachUsb(device));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        for (DeviceInformation device : mCmsBinder.getDevices()) {
            mCmsBinder.setSwitchModeFlag(device.getId());
            assertTrue(mCmsBinder.isRoleSwitch(device.getId()));
        }

        for (DefaultUsbDevices device : mDevicesList) {
            int deviceId = getConnectedDeviceId(device);
            assertNotSame(-1, deviceId);
            waitDetachAndCheckUsbSwitchStatus(device, deviceId, true);
        }
    }

    public void testNotifyActiveRollSwitchOnDetachForRandomDevice()
            throws IOException, RemoteException {
        assertTrue(mCmsBinder.getDevices().isEmpty());
        for (DefaultUsbDevices device : mDevicesList) {
            checkUsbDevice(device, waitAttachUsb(device));
        }
        assertSame(mDevicesList.size(), mCmsBinder.getDevices().size());

        int randomDeviceId = new Random().nextInt(mCmsBinder.getDevices().size());
        mCmsBinder.setSwitchModeFlag(randomDeviceId);

        for (DefaultUsbDevices device : mDevicesList) {
            boolean switchFlag = false;
            int deviceId = getConnectedDeviceId(device);
            assertNotSame(-1, deviceId);
            if (deviceId == randomDeviceId) {
                switchFlag = true;
            }
            waitDetachAndCheckUsbSwitchStatus(device, deviceId, switchFlag);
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

    private void waitDetachAndCheckUsbSwitchStatus(DefaultUsbDevices device, int deviceId,
            boolean targetSwitchStatus) throws RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        mCmsBinder.registerListener(listener);

        detachUsb(device);

        verify(listener, timeout(100).times(1)).onUsbDeviceDetach(eq(deviceId), any(),
                eq(targetSwitchStatus),
                anyInt());
    }

    private void detachUsb(DefaultUsbDevices device) {
        mHardwareRepr.detachUsbDevice(device.getDevice());
    }

    static private boolean checkUsbDevice(DefaultUsbDevices basicDevice,
            DeviceInformation attachedDevice) {
        boolean isSerialsEq = basicDevice.getDevice().getSerial().equals(attachedDevice.getName());
        boolean isProdIdEq = String.valueOf(basicDevice.getDevice().getIdProduct()).equals(
                attachedDevice.getExtraData().get(USB_IDPRODUCT));
        boolean isVendorIdEq = String.valueOf(basicDevice.getDevice().getIdVendor()).equals(
                attachedDevice.getExtraData().get(USB_IDVENDOR));
        return isSerialsEq && isProdIdEq && isVendorIdEq;
    }

    private int getConnectedDeviceId(DefaultUsbDevices device) {
        int result = -1;
        for (DeviceInformation connectedDevice : mCmsBinder.getDevices()) {
            if (checkUsbDevice(device, connectedDevice)) {
                result = connectedDevice.getId();
            }
        }
        return result;
    }
}
