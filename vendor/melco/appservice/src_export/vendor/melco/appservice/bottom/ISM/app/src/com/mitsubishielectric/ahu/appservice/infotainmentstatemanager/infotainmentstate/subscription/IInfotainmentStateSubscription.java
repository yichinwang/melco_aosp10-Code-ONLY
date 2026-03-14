/*
 * COPYRIGHT (C) 2018 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.infotainmentstate.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EISState;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ISStateChangeListener;

public interface IInfotainmentStateSubscription {
    /**
     * Performs subscription of a listener to changes in Infotainment state and notifies current
     * infotainment state to the listener
     *
     * @param listener: callback which should be provided by client. Will be called whenever
     *     Infotainment state changes.
     */
    void subscribeISState(ISStateChangeListener listener);

    /**
     * Performs subscription of a listener to changes in Infotainment state without notifying
     * current infotainment state to the listener
     *
     * @param listener: callback which should be provided by client. Will be called whenever
     *     Infotainment state changes.
     */
    void subscribeISStateWoNotification(ISStateChangeListener listener);

    /**
     * Cancels subscriptions of a listener to Infotainment state changes updates.
     *
     * @param listener: callback to be unsubscribed.
     */
    void unsubscribeISState(ISStateChangeListener listener);

    /**
     * returns current Infotainment State
     *
     * @return EISState
     */
    EISState getInfotainmentState();
}
