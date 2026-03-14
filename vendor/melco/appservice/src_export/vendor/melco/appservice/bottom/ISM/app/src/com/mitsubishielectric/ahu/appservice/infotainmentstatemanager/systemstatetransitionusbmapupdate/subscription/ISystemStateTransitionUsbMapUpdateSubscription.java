/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionusbmapupdate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionUsbMapUpdateListener;

/** This is an interface contains methods to subscribe and unsubscribe external listeners. */
public interface ISystemStateTransitionUsbMapUpdateSubscription {
    /**
     * subscribe given listener for system state transition USB map updates without notifying
     * listener about pressing power button during USB map update
     *
     * @param listener listener containing callback
     */
    void subscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener);

    /**
     * unsubscribe given listener
     *
     * @param listener listener containing callback
     */
    void unsubscribeSystemStateTransitionUsbMapUpdate(
            ISystemStateTransitionUsbMapUpdateListener listener);
}
