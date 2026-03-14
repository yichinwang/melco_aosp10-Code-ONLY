package com.mitsubishielectric.ahu.appservice.smartprojection.common.data;

import android.bluetooth.BluetoothDevice;
import android.hardware.usb.UsbDevice;

public class DeviceMirrorDevice {

    private int mCurrentMode;
    private int mStatus;
    private int mLinkType;
    private BluetoothDevice mBtDevice;
    private UsbDevice mUsbDevice;
    private int mDeviceId;
    private int mConnMode;

    public void setCurrentMode(int currentMode) {
        mCurrentMode = currentMode;
    }

    public void setStatus(int status) {
        mStatus = status;
    }

    public void setLinkType(int linkType) {
        mLinkType = linkType;
    }

    public void setBluetoothDevice(BluetoothDevice btDevice) {
        mBtDevice = btDevice;
    }

    public void setUsbDevice(UsbDevice usbDevice) {
        mUsbDevice = usbDevice;
    }

    public void setDeviceId(int deviceId) {
        mDeviceId = deviceId;
    }

    public void setConnMode(int connMode) {
        mConnMode = connMode;
    }

    public int getDeviceId() {
        return mDeviceId;
    }

    public int getStatus() {
        return mStatus;
    }

    public int getCurrentMode() {
        return mCurrentMode;
    }

    public int getLinkType() {
        return mLinkType;
    }

    public int getConnMode() {
        return mConnMode;
    }

    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    public BluetoothDevice getBluetoothDevice() {
        return mBtDevice;
    }
}
