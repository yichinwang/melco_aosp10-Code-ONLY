/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager;

import android.hardware.usb.UsbDevice;
import android.support.annotation.Nullable;
import com.mitsubishielectric.ahu.efw.lib.cms.CmsUsbDevice;

public class UsbDescriptor {

    private int mDeviceId;
    private UsbDevice mUsbDevice;
    private int mHubPort = CmsUsbDevice.INVALID_VAL;

    public UsbDescriptor(int devId) {
        mDeviceId = devId;
    }

    public int getDeviceId() {
        return mDeviceId;
    }

    @Nullable
    public UsbDevice getUsbDevice() {
        return mUsbDevice;
    }

    public void setUsbDevice(@Nullable UsbDevice usbDevice) {
        mUsbDevice = usbDevice;
    }

    public int getHubPort() {
        return mHubPort;
    }

    public void setHubPort(int hubPort) {
        mHubPort = hubPort;
    }
}
