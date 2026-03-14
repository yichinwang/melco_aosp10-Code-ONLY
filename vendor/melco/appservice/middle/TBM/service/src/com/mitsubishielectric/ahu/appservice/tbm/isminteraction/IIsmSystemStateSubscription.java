/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.tbm.isminteraction;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemStateListener;

/**
 * This interface purpose is to encapsulate usage of ISM binder to subscribe on system state
 */
public interface IIsmSystemStateSubscription {
    /**
     * Susbscribe callback on system state update notifications
     * @param listener callback ISystemStateListener
     */
    void subscribeSystemState(ISystemStateListener listener);

    /**
     * Cancel subscription on system state update notifications
     * @param listener callback ISystmeStateListener
     */
    void unsubscribeSystemState(ISystemStateListener listener);
}
