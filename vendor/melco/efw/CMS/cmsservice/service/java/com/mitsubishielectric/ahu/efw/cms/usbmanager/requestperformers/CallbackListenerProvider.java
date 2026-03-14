/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.efw.cms.usbmanager.requestperformers;

import android.support.annotation.NonNull;

public class CallbackListenerProvider implements ICallbackListenerProvider {

    @NonNull
    public IBlockingUsbAttachListener provideAttachListener() {
        return new BlockingUsbAttachListener();
    }

    @NonNull
    public IBlockingUsbDetachListener provideDetachListener() {
        return new BlockingUsbDetachListener();
    }
}
