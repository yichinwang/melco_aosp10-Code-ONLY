/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.usbmap.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EUsbMapUpdate;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IUsbMapUpdateListener;

/** This interface describe external subscriptions for usb map status updates */
public interface IUsbMapUpdateStatusSubscription {

    /**
     * Return current usb maps status
     *
     * @return EUsbMapUpdate
     */
    EUsbMapUpdate getUsbMapStatus();

    /**
     * Subscribe listener for updates usb map status and notifies current usb map status to the
     * listener
     */
    void subscribeUsbMapUpdateStatus(IUsbMapUpdateListener listener);

    /** Subscribe listener for updates usb map status without notifying current usb map status */
    void subscribeUsbMapUpdateStatusWoNotification(IUsbMapUpdateListener listener);

    /** Unsubscribe listener from updates usb map status */
    void unsubscribeUsbMapUpdateStatus(IUsbMapUpdateListener listener);
}
