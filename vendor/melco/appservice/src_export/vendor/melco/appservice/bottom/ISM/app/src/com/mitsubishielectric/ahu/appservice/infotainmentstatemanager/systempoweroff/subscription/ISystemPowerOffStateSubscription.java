package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.systempoweroff.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISystemPowerOffStateListener;

/** Defines interface for subscription to and unsubscription from "SystemPowerOff" state */
public interface ISystemPowerOffStateSubscription {

    /**
     * Add listener to callback list
     *
     * @param listener
     */
    void subscribeSystemPowerOffState(ISystemPowerOffStateListener listener);

    /**
     * Add listener to callback list without notifying SystemPowerOff state
     *
     * @param listener
     */
    void subscribeSystemPowerOffStateWoNotification(ISystemPowerOffStateListener listener);

    /**
     * Remove particular listener from callback list
     *
     * @param listener
     */
    void unsubscribeSystemPowerOffState(ISystemPowerOffStateListener listener);
}
