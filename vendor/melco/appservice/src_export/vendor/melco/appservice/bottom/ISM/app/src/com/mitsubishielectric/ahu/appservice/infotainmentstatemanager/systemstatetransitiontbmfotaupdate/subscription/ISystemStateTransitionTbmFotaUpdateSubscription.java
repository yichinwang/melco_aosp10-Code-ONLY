/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitiontbmfotaupdate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionTbmFotaUpdateListener;

/** This is an interface contains methods to subscribe and unsubscribe external listeners. */
public interface ISystemStateTransitionTbmFotaUpdateSubscription {
    /**
     * subscribe given listener for system state transition TBM FOTA updates without notifying
     * listener about pressing power button during TBM FOTA update
     *
     * @param listener listener containing callback
     */
    void subscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener);

    /**
     * unsubscribe given listener
     *
     * @param listener listener containing callback
     */
    void unsubscribeSystemStateTransitionTbmFotaUpdate(
            ISystemStateTransitionTbmFotaUpdateListener listener);
}
