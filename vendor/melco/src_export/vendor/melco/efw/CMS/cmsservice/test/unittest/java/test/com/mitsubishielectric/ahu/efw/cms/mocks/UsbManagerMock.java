package com.mitsubishielectric.ahu.efw.cms.mocks;


import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.usbmanager.UsbManagerImpl;

public class UsbManagerMock extends UsbManagerImpl {

    private final ICmsContext mContext;

    public UsbManagerMock(ICmsContext ctx) {
        super(ctx);
        mContext = ctx;
    }

    public void setDevFs(String path) {
        mContext.getProperties().setProperty(USB_HUB_DEVICE_PATH, path);
    }

    public void setSysFs(String path) {
        mContext.getProperties().setProperty(LINUX_USB_DEVICE_PATH, path);
    }
}
