/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.processor;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;

/**
 * This interface is responsible for notification internal listeners about usb map status changes
 */
public interface IUsbMapRequestStatusProcessorListener {

    /** Notify listenners about usb map status changes */
    void onUsbMapRequestStatusChanged(EUsbMapUpdate status);
}
