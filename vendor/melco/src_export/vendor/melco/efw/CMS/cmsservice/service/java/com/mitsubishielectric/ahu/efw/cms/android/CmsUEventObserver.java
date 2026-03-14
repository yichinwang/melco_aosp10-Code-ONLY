/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.android;

import android.support.annotation.NonNull;
import com.mitsubishielectric.ahu.efw.cms.ICmsContext;
import com.mitsubishielectric.ahu.efw.cms.UsbObserver;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdClient;
import com.mitsubishielectric.ahu.efw.cms.cmsdclient.ICmsdListener;
import java.util.Map;

public class CmsUEventObserver implements ICmsdListener {

    private UsbObserver mUsbObserver;
    private final ICmsContext mContext;

    public CmsUEventObserver(@NonNull ICmsContext context) {
        mContext = context;
    }

    public void setUsbObserver(@NonNull UsbObserver usbObserver) {
        mUsbObserver = usbObserver;
    }

    @Override
    public void handleUEvent(@NonNull Map<String, String> receivedEvent) {
        if (mUsbObserver != null) {
            mUsbObserver.onUEvent(receivedEvent);
        }
    }

    public void startObserving() {
        mContext.getLocalService(ICmsdClient.class).registerListener(this);
    }

    public void stopObserving() {
        mContext.getLocalService(ICmsdClient.class).unregisterListener(this);
    }
}
