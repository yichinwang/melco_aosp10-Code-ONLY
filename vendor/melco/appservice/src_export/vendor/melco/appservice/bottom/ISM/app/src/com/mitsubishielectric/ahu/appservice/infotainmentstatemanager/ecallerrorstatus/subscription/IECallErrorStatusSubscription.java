/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallerrorstatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallErrorStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallErrorStatusListener;

/** The interface for the subscription to listen and to get E-Call Error status */
public interface IECallErrorStatusSubscription {

    /**
     * Returns current E-Call Error status
     *
     * @return EECallErrorStatus
     */
    EECallErrorStatus getECallErrorStatus();

    /**
     * Subscribes listener for E-Call Error status changes and notifies current E-Call Error status
     * to the listener
     *
     * @param eCallErrorStatusListener listener
     */
    void subscribeECallErrorStatus(IECallErrorStatusListener eCallErrorStatusListener);

    /**
     * Subscribes listener for E-Call Error status changes without notifying current E-Call Error
     * status
     *
     * @param eCallErrorStatusListener listener
     */
    void subscribeECallErrorStatusWoNotification(
            IECallErrorStatusListener eCallErrorStatusListener);

    /**
     * Unsubscribes listener for E-Call Error status changes
     *
     * @param eCallErrorStatusListener listener
     */
    void unsubscribeECallErrorStatus(IECallErrorStatusListener eCallErrorStatusListener);
}
