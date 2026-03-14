/*
 * COPYRIGHT (C) 2022 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_HUBPORTNUM;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.CHARGE_ONLY;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.DATA_TRANSFER;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.USBPortUsageEnum.UNUSED;
import static com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation.DeviceCapability.CAP_CARPLAY;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;

import android.os.RemoteException;

import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.melco.VehicleConfigManagerRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.DefaultUsbDevices;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.lib.cms.IConnectionManagementServiceListener;
import com.mitsubishielectric.ahu.efw.lib.cms.IUsbPortChangeCallback;

import org.mockito.Mockito;

import java.io.IOException;

public class REF_21772_NotifyCallbackUspPortUsageWasChanged extends BaseOnAppStartIntegrationTest {
    private ConnectionManagementServiceImpl cmsBinder;
    private HardwareRepr mHardwareRepr;

    private static final byte[] MHD_DESCRIPTOR_BYTE_SEQUENCE = {9, 9, 0, 5, 0, 0, 0, 6, 0x32, 0x7f};

    @Override
    protected void setUp() {
        super.setUp();
        cmsBinder = getCmsBinder();
        mHardwareRepr = getHardware();
        getCmsdClientMock().setMhDescriptor(MHD_DESCRIPTOR_BYTE_SEQUENCE);
    }

    public void testNotificationOnSetCapability() throws RemoteException, IOException {
        addMediaHub();
        IUsbPortChangeCallback testCallback = mock(IUsbPortChangeCallback.class);
        cmsBinder.registerUsbPortChangeCallback(testCallback);

        DeviceInformation device = cmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, "1");

        cmsBinder.setCapability(device.getId(), CAP_CARPLAY);
        verify(testCallback, timeout(100)).onUSBPortUsageChange(anyString(), eq(DATA_TRANSFER));
    }

    public void testNotificationOnUnsetCapability() throws RemoteException, IOException {
        addMediaHub();
        IUsbPortChangeCallback testCallback = mock(IUsbPortChangeCallback.class);
        cmsBinder.registerUsbPortChangeCallback(testCallback);

        DeviceInformation device = cmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, "1");

        cmsBinder.setCapability(device.getId(), CAP_CARPLAY);
        cmsBinder.unsetCapability(device.getId(), CAP_CARPLAY);
        verify(testCallback, timeout(100)).onUSBPortUsageChange(anyString(), eq(CHARGE_ONLY));
    }

    public void testNotificationOnChangeCapability() throws RemoteException, IOException {
        addMediaHub();
        IUsbPortChangeCallback testCallback = mock(IUsbPortChangeCallback.class);
        cmsBinder.registerUsbPortChangeCallback(testCallback);

        DeviceInformation device = cmsBinder.createDevice();
        device.setExtraData(USB_HUBPORTNUM, "1");

        cmsBinder.changeCapability(device.getId(), CAP_CARPLAY, "");
        verify(testCallback, timeout(100)).onUSBPortUsageChange(anyString(),
                eq(DATA_TRANSFER));
    }

    public void testNotificationOnUsbDeviceAttach() throws IOException, RemoteException {
        addMediaHub();
        IUsbPortChangeCallback testCallback = mock(IUsbPortChangeCallback.class);
        cmsBinder.registerUsbPortChangeCallback(testCallback);

        mHardwareRepr.attachUsbDevice(DefaultUsbDevices.TYPICAL_TEST_DEVICE.getDevice());
        verify(testCallback, timeout(100)).onUSBPortUsageChange(anyString(),
                eq(CHARGE_ONLY));
    }

    public void testNotificationOnUsbDeviceDetach() throws RemoteException, IOException {
        addMediaHub();
        IUsbPortChangeCallback testCallback = mock(IUsbPortChangeCallback.class);
        cmsBinder.registerUsbPortChangeCallback(testCallback);
        waitAttachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        waitDetachUsb(DefaultUsbDevices.TYPICAL_TEST_DEVICE);
        verify(testCallback, timeout(500)).onUSBPortUsageChange(anyString(),
                eq(UNUSED));
    }

    private void addMediaHub() throws IOException, RemoteException {
        getVcsManager().setByte(VehicleConfigManagerRepr.ALT_VEHICLE_LINE, (byte) 0x1F);
        waitAttachUsb(DefaultUsbDevices.RAM_3500_HUB);
    }

    private void waitAttachUsb(DefaultUsbDevices device) throws IOException, RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);

        mHardwareRepr.attachUsbDevice(device.getDevice());

        verify(listener, timeout(100).times(1)).onUsbDeviceAttach(anyInt(), any(), anyBoolean(),
                anyInt());
    }

    private void waitDetachUsb(DefaultUsbDevices device) throws RemoteException {
        IConnectionManagementServiceListener listener = Mockito.mock(
                IConnectionManagementServiceListener.class);
        cmsBinder.registerListener(listener);

        mHardwareRepr.detachUsbDevice(device.getDevice());

        verify(listener, timeout(100).times(1)).onUsbDeviceDetach(anyInt(), any(), anyBoolean(),
                anyInt());
    }
}
