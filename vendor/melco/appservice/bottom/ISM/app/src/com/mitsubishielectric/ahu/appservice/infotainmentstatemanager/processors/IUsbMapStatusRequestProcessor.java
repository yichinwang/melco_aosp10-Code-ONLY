/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.processors;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;

/** Process usb map status changing request */
public interface IUsbMapStatusRequestProcessor {

    /**
     * Method to be called when usb mao status changes
     *
     * @param status - new usb map status
     */
    void onUsbMapStatusRequestNotification(EUsbMapUpdate status);
}
