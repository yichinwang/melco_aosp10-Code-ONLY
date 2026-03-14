/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.representation.android;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;

import android.content.BroadcastReceiver;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.usb.UsbDevice;
import android.hardware.usb.UsbManager;

import com.mitsubishielectric.ahu.efw.cms.representation.IRepresentation;
import com.mitsubishielectric.ahu.efw.cms.representation.hardware.HardwareRepr;
import com.mitsubishielectric.ahu.efw.cms.representation.models.UsbDeviceProto;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

public class UsbManagerRepr implements IRepresentation<UsbManager> {

    private final Map<String, UsbDevice> mUsbDevices = new HashMap<>();
    private final HardwareRepr.HardwareReprListener mUsbSysfsListener = new Listener();
    private final Supplier<Map<IntentFilter, BroadcastReceiver>> mReceivers;

    public UsbManagerRepr(Supplier<Map<IntentFilter, BroadcastReceiver>> receivers) {
        mReceivers = receivers;
    }

    @Override
    public UsbManager initMock() {
        UsbManager usbManager = mock(UsbManager.class);
        doReturn(mUsbDevices).when(usbManager).getDeviceList();
        return usbManager;
    }

    public HardwareRepr.HardwareReprListener getUsbListener() {
        return mUsbSysfsListener;
    }

    private void removeUsbDevice(UsbDevice device) {
        mUsbDevices.entrySet().stream()
                .filter(e -> e.getValue().getSerialNumber().equals(device.getSerialNumber()))
                .findFirst()
                .map(Map.Entry::getKey)
                .ifPresent(mUsbDevices::remove);
        Intent intent = mock(Intent.class);
        doAnswer(i -> UsbManager.ACTION_USB_DEVICE_DETACHED).when(intent).getAction();
        doAnswer(i -> device).when(intent).getParcelableExtra(eq(UsbManager.EXTRA_DEVICE));
        mReceivers.get().entrySet().stream()
                .filter(e -> e.getKey().hasAction(UsbManager.ACTION_USB_DEVICE_DETACHED))
                .forEach(e -> e.getValue().onReceive(null, intent));
    }

    private void addUsbDevice(UsbDevice device) {
        mUsbDevices.put(device.getDeviceName(), device);

        Intent intent = mock(Intent.class);
        doAnswer(i -> UsbManager.ACTION_USB_DEVICE_ATTACHED).when(intent).getAction();
        doAnswer(i -> device).when(intent).getParcelableExtra(eq(UsbManager.EXTRA_DEVICE));

        mReceivers.get().entrySet().stream()
                .filter(e -> e.getKey().hasAction(UsbManager.ACTION_USB_DEVICE_ATTACHED))
                .forEach(e -> e.getValue().onReceive(null, intent));
    }

    private class Listener implements HardwareRepr.HardwareReprListener {

        @Override
        public void onUsbDeviceAttached(String deviceName, UsbDeviceProto proto) {
            UsbDevice device = mock(UsbDevice.class);
            doAnswer(i -> proto.getSerial()).when(device).getSerialNumber();
            doAnswer(i -> proto.getIdProduct()).when(device).getProductId();
            doAnswer(i -> proto.getIdVendor()).when(device).getVendorId();
            doAnswer(i -> deviceName).when(device).getDeviceName();

            UsbManagerRepr.this.addUsbDevice(device);
        }

        @Override
        public void onUsbDeviceDetach(UsbDeviceProto proto) {
            UsbDevice device = mock(UsbDevice.class);
            doAnswer(i -> proto.getSerial()).when(device).getSerialNumber();
            doAnswer(i -> proto.getIdProduct()).when(device).getProductId();
            doAnswer(i -> proto.getIdVendor()).when(device).getVendorId();
            UsbManagerRepr.this.removeUsbDevice(device);
        }

    }
}
