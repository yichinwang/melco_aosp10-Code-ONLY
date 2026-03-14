/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.ecallstatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EECallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IECallStatusListener;

public interface IECallStatusSubscription {

    /**
     * Returns current E-Call status
     *
     * @return EECallStatus
     */
    EECallStatus getECallStatus();

    /**
     * Subscribes listener for E-Call status changes and notifies current E-Call status to the
     * listener
     *
     * @param eCallStatusListener listener
     */
    void subscribeECallStatus(IECallStatusListener eCallStatusListener);

    /**
     * Subscribes listener for E-Call status changes without notifying current E-Call status
     *
     * @param eCallStatusListener listener
     */
    void subscribeECallStatusWoNotification(IECallStatusListener eCallStatusListener);

    /**
     * Unsubscribes listener for E-Call status changes
     *
     * @param eCallStatusListener listener
     */
    void unsubscribeECallStatus(IECallStatusListener eCallStatusListener);
}
