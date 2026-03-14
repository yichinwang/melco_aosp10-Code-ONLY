/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.taskcreator.ens;

import com.mitsubishielectric.ahu.appservice.epm.service.ens.IUsbConnectionTimeoutListener;
import java.util.Objects;

/** Asynchronously notifies IUsbConnectionTimeoutListener about usb connection timeout event. */
public class UsbConnectionTimeoutNotificationTask implements Runnable {
    private final IUsbConnectionTimeoutListener mUsbConnectionTimeoutListener;

    /**
     * Constructor
     *
     * @param usbConnectionTimeoutListener listener of a usb connection timeout event
     */
    public UsbConnectionTimeoutNotificationTask(
            IUsbConnectionTimeoutListener usbConnectionTimeoutListener) {
        mUsbConnectionTimeoutListener =
                Objects.requireNonNull(
                        usbConnectionTimeoutListener,
                        "EPMS. UsbConnectionTimeoutNotificationTask: UsbConnectionTimeoutListener "
                                + "must not be null");
    }

    @Override
    public void run() {
        mUsbConnectionTimeoutListener.onUsbConnectionTimeout();
    }
}
