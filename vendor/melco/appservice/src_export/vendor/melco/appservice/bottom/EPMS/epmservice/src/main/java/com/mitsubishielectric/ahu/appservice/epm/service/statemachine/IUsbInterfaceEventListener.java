/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.statemachine;

/** IUsbInterfaceEventListener an interface to notify USB network interface events */
public interface IUsbInterfaceEventListener {
    /** Notify USB connected event */
    void onUsbConnected();

    /** Notify USB disconnected event */
    void onUsbDisconnected();
}
