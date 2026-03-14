/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

/** Enumerates an ENS events */
public enum EEnsEvent {
    USB_CONNECTED, // USB interface is connected
    USB_DISCONNECTED; // USB interface is disconnected

    public static EEnsEvent fromBoolean(boolean status) {
        return status ? USB_CONNECTED : USB_DISCONNECTED;
    }

    public static boolean toBoolean(EEnsEvent eEnsEvent) {
        return eEnsEvent == EEnsEvent.USB_CONNECTED;
    }
}
