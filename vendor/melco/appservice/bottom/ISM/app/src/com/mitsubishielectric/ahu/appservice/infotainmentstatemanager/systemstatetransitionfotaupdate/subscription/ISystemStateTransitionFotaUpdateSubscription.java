/*
 * COPYRIGHT (C) 2020 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionfotaupdate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionFotaUpdateListener;

/** This is an interface contains methods to subscribe and unsubscribe external listeners. */
public interface ISystemStateTransitionFotaUpdateSubscription {
    /**
     * subscribe given listener for system state transition FOTA updates without notifying listener
     * about pressing power button during FOTA update
     *
     * @param listener listener containing callback
     */
    void subscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener);

    /**
     * unsubscribe given listener
     *
     * @param listener listener containing callback
     */
    void unsubscribeSystemStateTransitionFotaUpdate(
            ISystemStateTransitionFotaUpdateListener listener);
}
