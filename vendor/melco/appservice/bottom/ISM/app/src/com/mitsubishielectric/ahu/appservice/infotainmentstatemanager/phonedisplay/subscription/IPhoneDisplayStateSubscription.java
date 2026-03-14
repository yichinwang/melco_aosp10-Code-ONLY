/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.phonedisplay.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EPhoneDisplayState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IPhoneDisplayStateListener;

public interface IPhoneDisplayStateSubscription {
    /**
     * Responsible for notify about current display state.
     *
     * @return current display state.
     */
    EPhoneDisplayState getPhoneDisplayState();

    /**
     * Performs subscription of a listener to change in display state and notifies current Phone
     * display state to the listener
     *
     * @param listener callback which should be provided by client. Will be called whenever display
     *     state changes.
     */
    void subscribePhoneDisplayState(IPhoneDisplayStateListener listener);

    /**
     * Performs subscription of a listener to change in display state without notifying current
     * Phone display state
     *
     * @param listener callback which should be provided by client. Will be called whenever display
     *     state changes.
     */
    void subscribePhoneDisplayStateWoNotification(IPhoneDisplayStateListener listener);

    /**
     * Cancels subscriptions of a listener to Display state changes updates.
     *
     * @param listener callback to be unsibscribed.
     */
    void unsubscribePhoneDisplayState(IPhoneDisplayStateListener listener);
}
