package com.mitsubishielectric.ahu.efw.cms.mocks;

import com.mitsubishielectric.ahu.efw.lib.cms.IUsbModeCallback;
import com.mitsubishielectric.ahu.efw.lib.cms.usbmanager.UsbModeResponse;

public class UsbModeCallback extends IUsbModeCallback.Stub {
    private UsbModeResponse mUsbModeResponse;

    @Override
    public void onFinish(UsbModeResponse usbModeResponse) {
        mUsbModeResponse = usbModeResponse;
    }

    public UsbModeResponse getUsbModeResponse() {
        return mUsbModeResponse;
    }
}
