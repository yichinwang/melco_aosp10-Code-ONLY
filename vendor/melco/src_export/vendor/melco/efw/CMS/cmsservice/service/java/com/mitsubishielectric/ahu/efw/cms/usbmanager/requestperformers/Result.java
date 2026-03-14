package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import android.hardware.usb.UsbDevice;
import android.support.annotation.Nullable;

public class Result {
    private final int mResult;
    private final UsbDevice mDevice;
    private final String mUsbPath;

    public Result(int result) {
        this(result, null, null);
    }

    public Result(int result, @Nullable UsbDevice device) {
        this(result, device, null);
    }

    public Result(int result, @Nullable UsbDevice device, @Nullable String usbPath) {
        mResult = result;
        mDevice = device;
        mUsbPath = usbPath;
    }

    public int getStatus() {
        return mResult;
    }

    @Nullable
    public UsbDevice getDevice() {
        return mDevice;
    }

    @Nullable
    public String getUsbPath() {
        return mUsbPath;
    }
}
