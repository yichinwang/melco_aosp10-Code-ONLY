/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatetransitionsecondapppopuprequest.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateTransitionSecondAppPopupRequestListener;

/**
 * This is the interface that contains methods to subscribe and unsubscribe external listeners.
 * Listeners are subscribed for processing notification about Power Button press or Door opening in
 * Timed during Second App Popup Request in state Pending/Displayed.
 */
public interface ISystemStateTransitionSecondAppPopupRequestSubscription {
    /**
     * subscribe given listener for system state transition Second App Popup Request without
     * notifying listener about pressing power button or opening door in Timed during Second App
     * Popup Request (Pending || Displayed)
     *
     * @param listener listener containing callback
     */
    void subscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener);

    /**
     * unsubscribe given listener
     *
     * @param listener listener containing callback
     */
    void unsubscribeSystemStateTransitionSecondAppPopupRequest(
            ISystemStateTransitionSecondAppPopupRequestListener listener);
}
