/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.EEnsEvent;
import com.mitsubishielectric.ahu.appservice.epm.service.statemachine.IUsbInterfaceEventListener;

public final class UsbConnectionNotificationTask implements Runnable {
    private final IUsbInterfaceEventListener mUsbInterfaceEventListener;
    private final EEnsEvent mEnsEvent;

    public UsbConnectionNotificationTask(
            IUsbInterfaceEventListener usbInterfaceEventListener, EEnsEvent ensEvent) {
        mUsbInterfaceEventListener = usbInterfaceEventListener;
        mEnsEvent = ensEvent;
    }

    @Override
    public void run() {
        if (mUsbInterfaceEventListener == null) return;

        if (mEnsEvent == EEnsEvent.USB_CONNECTED) {
            mUsbInterfaceEventListener.onUsbConnected();
        } else if (mEnsEvent == EEnsEvent.USB_DISCONNECTED) {
            mUsbInterfaceEventListener.onUsbDisconnected();
        } else {
            throw new IllegalArgumentException("Wrong Ens Event");
        }
    }
}
