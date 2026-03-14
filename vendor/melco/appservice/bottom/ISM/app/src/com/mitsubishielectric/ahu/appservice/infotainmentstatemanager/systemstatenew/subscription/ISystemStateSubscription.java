/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systemstatenew.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ESystemState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

public interface ISystemStateSubscription {
    /**
     * Performs subscription of a listener to changes in System state and notifies current System
     * state to the listener
     *
     * @param listener: callback which should be provided by client. Will be called whenever System
     *     state changes.
     */
    void subscribeSystemState(ISystemStateListener listener);

    /**
     * Performs subscription of a listener to changes in System state without notifying current
     * System state
     *
     * @param listener: callback which should be provided by client. Will be called whenever System
     *     state changes.
     */
    void subscribeSystemStateWoNotification(ISystemStateListener listener);

    /**
     * Cancels subscriptions of a listener to System state changes updates.
     *
     * @param listener: callback to be unsubscribed.
     */
    void unsubscribeSystemState(ISystemStateListener listener);

    /**
     * returns current System state
     *
     * @return ESystemState
     */
    ESystemState getSystemState();
}
