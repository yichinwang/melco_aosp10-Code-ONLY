/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_CLASS;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_ID;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDPRODUCT;
import static com.mitsubishielectric.ahu.efw.lib.cms.Constants.DeviceInfoKey.USB_IDVENDOR;

import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import android.hardware.usb.UsbDevice;
import android.support.annotation.NonNull;

import com.mitsubishielectric.ahu.efw.cms.BaseLogCompareTest;
import com.mitsubishielectric.ahu.efw.lib.cms.DeviceInformation;
import com.mitsubishielectric.ahu.efw.cms.service.VehicleLine;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.MediaHubDescriptor;

import java.util.ArrayList;
import java.util.List;

public class UsbUtilsTest extends BaseLogCompareTest {
    public void testIsSameDescriptor() {
        MediaHubDescriptor mhd = new MediaHubDescriptor(null,
                MediaHubDescriptor.Usb.UNKNOWN,
                MediaHubDescriptor.Location.UNKNOWN,
                MediaHubDescriptor.GroupMode.UNKNOWN,
                156,
                157,
                1);

        InternalMHDescriptor descriptor = new InternalMHDescriptor(VehicleLine.FIAT_TORO,
                "3-1",
                mhd);

        DeviceInformation info = new DeviceInformation();
        info.setExtraData(USB_IDVENDOR, "156");
        info.setExtraData(USB_IDPRODUCT, "157");
        assertTrue(UsbUtils.isSame(info, descriptor));

        info.setExtraData(USB_IDVENDOR, "156");
        info.setExtraData(USB_IDPRODUCT, "156");
        assertFalse(UsbUtils.isSame(info, descriptor));

        info.setExtraData(USB_IDVENDOR, "157");
        info.setExtraData(USB_IDPRODUCT, "157");
        assertFalse(UsbUtils.isSame(info, descriptor));
    }

    public void testIsSameUsbDevice() {
        String sysFs = UsbManagerImplTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        setupVehicleConfig(getContext(), (byte)98);
        MediaHubDescriptorProvider p = new MediaHubDescriptorProvider(getContext());
        List<InternalMHDescriptor> mediaHubDescriptors = p.getMediaHubDescriptors();
        InternalUsbDevice usbDevice = new InternalUsbDevice(sysFs + "/3-1", mediaHubDescriptors);

        DeviceInformation info = new DeviceInformation();
        info.setExtraData(USB_IDVENDOR, "10646");
        info.setExtraData(USB_IDPRODUCT, "279");
        assertTrue(UsbUtils.checkVidPid(info, usbDevice));

        info.setExtraData(USB_IDVENDOR, "10645");
        info.setExtraData(USB_IDPRODUCT, "279");
        assertFalse(UsbUtils.checkVidPid(info, usbDevice));

        info.setExtraData(USB_IDVENDOR, "10646");
        info.setExtraData(USB_IDPRODUCT, "278");
        assertFalse(UsbUtils.checkVidPid(info, usbDevice));
    }

    public void testIsMediaHub() {
        String sysFs = UsbManagerImplTest.class.getResource("/FakeSysBusUsbDevices").getPath();

        setupVehicleConfig(getContext(), (byte)98);
        MediaHubDescriptorProvider p = new MediaHubDescriptorProvider(getContext());
        List<InternalMHDescriptor> mediaHubDescriptors = p.getMediaHubDescriptors();
        InternalUsbDevice usbDeviceHub = new InternalUsbDevice(sysFs + "/3-1", mediaHubDescriptors);
        assertTrue(UsbUtils.isMediaHub(usbDeviceHub));

        InternalUsbDevice usbDeviceNonHub = new InternalUsbDevice(sysFs + "/3-1.1", mediaHubDescriptors);
        assertFalse(UsbUtils.isMediaHub(usbDeviceNonHub));
    }

    public void testFindDeviceByUsbDevice() {
        List<DeviceInformation> list = new ArrayList<>();
        DeviceInformation info1 = new DeviceInformation();
        DeviceInformation info2 = new DeviceInformation();
        InternalUsbDevice usbDevice = mock(InternalUsbDevice.class);
        doAnswer(i -> "1").when(usbDevice).getSerialNumber();
        doAnswer(i -> 1).when(usbDevice).getVendorId();
        doAnswer(i -> 1).when(usbDevice).getProductId();
        doAnswer(i -> 1).when(usbDevice).getDevClass();
        doAnswer(i -> "1-1.1").when(usbDevice).getPathEntry();

        info1.setExtraData(USB_ID, "1");
        info1.setExtraData(USB_IDVENDOR, "1");
        info1.setExtraData(USB_IDPRODUCT, "1");

        info2.setExtraData(USB_ID, "1");
        info2.setExtraData(USB_IDVENDOR, "2");
        info2.setExtraData(USB_IDPRODUCT, "1");

        list.add(info1);
        list.add(info2);

        assertEquals(info1, UsbUtils.findDeviceByUsbDevice(list, usbDevice));

        doAnswer(i -> "1").when(usbDevice).getSerialNumber();
        doAnswer(i -> 2).when(usbDevice).getVendorId();
        doAnswer(i -> 1).when(usbDevice).getProductId();
        doAnswer(i -> 1).when(usbDevice).getDevClass();
        doAnswer(i -> "1-1.1").when(usbDevice).getPathEntry();

        info1.setExtraData(USB_ID, "1");
        info1.setExtraData(USB_IDVENDOR, "1");
        info1.setExtraData(USB_IDPRODUCT, "1");

        info2.setExtraData(USB_ID, "1");
        info2.setExtraData(USB_IDVENDOR, "2");
        info2.setExtraData(USB_IDPRODUCT, "1");

        assertEquals(info2, UsbUtils.findDeviceByUsbDevice(list, usbDevice));

        doAnswer(i -> "1").when(usbDevice).getSerialNumber();
        doAnswer(i -> 3).when(usbDevice).getVendorId();
        doAnswer(i -> 1).when(usbDevice).getProductId();
        doAnswer(i -> 9).when(usbDevice).getDevClass();
        doAnswer(i -> "1-1").when(usbDevice).getPathEntry();

        info1.setExtraData(USB_ID, "1");
        info1.setExtraData(USB_IDVENDOR, "1");
        info1.setExtraData(USB_IDPRODUCT, "1");

        info2.setExtraData(USB_ID, "1");
        info2.setExtraData(USB_IDVENDOR, "2");
        info2.setExtraData(USB_IDPRODUCT, "1");

        assertNull(UsbUtils.findDeviceByUsbDevice(list, usbDevice));

        doAnswer(i -> "1").when(usbDevice).getSerialNumber();
        doAnswer(i -> 1).when(usbDevice).getVendorId();
        doAnswer(i -> 2).when(usbDevice).getProductId();
        doAnswer(i -> 1).when(usbDevice).getDevClass();
        doAnswer(i -> "1-1.1").when(usbDevice).getPathEntry();

        info1.setExtraData(USB_ID, "1");
        info1.setExtraData(USB_IDVENDOR, "1");
        info1.setExtraData(USB_IDPRODUCT, "1");
        info1.setExtraData(USB_CLASS, "9");

        list.clear();
        list.add(info1);

        assertNull(UsbUtils.findDeviceByUsbDevice(list, usbDevice));

        doAnswer(i -> "1").when(usbDevice).getSerialNumber();
        doAnswer(i -> 1).when(usbDevice).getVendorId();
        doAnswer(i -> 2).when(usbDevice).getProductId();
        doAnswer(i -> 1).when(usbDevice).getDevClass();
        doAnswer(i -> "1-1.1").when(usbDevice).getPathEntry();

        info1.setExtraData(USB_ID, "1");
        info1.setExtraData(USB_IDVENDOR, "1");
        info1.setExtraData(USB_IDPRODUCT, "1");
        info1.setExtraData(USB_CLASS, "1");

        assertEquals(info1, UsbUtils.findDeviceByUsbDevice(list, usbDevice));
    }

    public void testIsSupportedVehicleLine() {
        assertTrue(UsbUtils.isNcmRoleSwitchSupported(VehicleLine.FIAT_DUCATO));
        assertTrue(UsbUtils.isNcmRoleSwitchSupported(VehicleLine.FIAT_TIPO));
        assertTrue(UsbUtils.isNcmRoleSwitchSupported(VehicleLine.FIAT_500BEV));
        assertFalse(UsbUtils.isNcmRoleSwitchSupported(VehicleLine.FIAT_TORO));
        assertTrue(UsbUtils.isNcmRoleSwitchSupported(VehicleLine.JEEP_GRAND_CHEROKEE));
    }

    public void testIsUsbName() {
        assertFalse(UsbUtils.isUsbDeviceEntry(""));
        assertFalse(UsbUtils.isUsbDeviceEntry("3"));
        assertFalse(UsbUtils.isUsbDeviceEntry("-1"));
        assertFalse(UsbUtils.isUsbDeviceEntry("3.1"));
        assertTrue(UsbUtils.isUsbDeviceEntry("3-1"));
        assertTrue(UsbUtils.isUsbDeviceEntry("3-1.1"));
        assertTrue(UsbUtils.isUsbDeviceEntry("3-1.1.2"));
        assertFalse(UsbUtils.isUsbDeviceEntry("3-1.-1.-2"));
        assertFalse(UsbUtils.isUsbDeviceEntry("A-1"));
        assertFalse(UsbUtils.isUsbDeviceEntry("A-A"));
        assertFalse(UsbUtils.isUsbDeviceEntry("1-a"));
        assertTrue(UsbUtils.isUsbDeviceEntry("1-2."));
        assertTrue(UsbUtils.isUsbDeviceEntry("1-1..."));
        assertFalse(UsbUtils.isUsbDeviceEntry("1-1.a.1"));
    }

    public void testIsUsbHub() {
        assertTrue(UsbUtils.isUsbHub("3-1"));
        assertFalse(UsbUtils.isUsbHub("A-1"));
        assertFalse(UsbUtils.isUsbHub("3.1"));
        assertFalse(UsbUtils.isUsbHub("3-A"));
    }

    public void testGetSerialNumber() {
        UsbDevice device = mock(UsbDevice.class);
        final String correctSerial = "serial";

        doReturn(correctSerial)
                .when(device).
                getSerialNumber();
        String result = UsbUtils.getSerialNumber(device);
        checkSerialNumber(correctSerial, result);

        doReturn(correctSerial + "\0\0\0\0\0\0")
                .when(device).
                getSerialNumber();
        result = UsbUtils.getSerialNumber(device);
        checkSerialNumber(correctSerial, result);

        doReturn(correctSerial + "\0\0\t\0\0\0")
                .when(device).
                getSerialNumber();
        result = UsbUtils.getSerialNumber(device);
        checkSerialNumber(correctSerial, result);

        doReturn(null)
                .when(device).
                getSerialNumber();
        assertNull(UsbUtils.getSerialNumber(device));

        doReturn("")
                .when(device).
                getSerialNumber();
        result = UsbUtils.getSerialNumber(device);
        checkSerialNumber("", result);
    }

    private void checkSerialNumber(@NonNull String correctSerial, String result) {
        assertEquals(correctSerial, result);
        assertNotNull(result);
        assertEquals(correctSerial.length(), result.length());
    }
}
