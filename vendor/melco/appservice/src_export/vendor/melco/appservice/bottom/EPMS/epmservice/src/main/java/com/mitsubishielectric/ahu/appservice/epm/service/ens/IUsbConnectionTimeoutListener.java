/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

/** Defines interfaces for notification about usb connection timeout event. */
public interface IUsbConnectionTimeoutListener {
    /** Notify a usb connection timeout event. */
    void onUsbConnectionTimeout();
}
