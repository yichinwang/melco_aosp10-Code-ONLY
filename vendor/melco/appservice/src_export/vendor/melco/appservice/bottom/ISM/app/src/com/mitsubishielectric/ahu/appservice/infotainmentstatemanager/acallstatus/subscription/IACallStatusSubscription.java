/*
 * COPYRIGHT (C) 2019 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.acallstatus.subscription;

import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.EACallStatus;
import com.mitsubishielectric.ahu.appservice.infotainmentstatemanager.IACallStatusListener;

public interface IACallStatusSubscription {

    /**
     * Returns current A-Call status
     *
     * @return EACallStatus
     */
    EACallStatus getACallStatus();

    /**
     * Subscribes listener for A-Call status changes and notifies current A-Call status to listener
     *
     * @param eCallStatusListener listener
     */
    void subscribeACallStatus(IACallStatusListener eCallStatusListener);

    /**
     * Subscribes listener for A-Call status changes without notifying current A-Call status
     *
     * @param eCallStatusListener listener
     */
    void subscribeACallStatusWoNotification(IACallStatusListener eCallStatusListener);

    /**
     * Unsubscribes listener for A-Call status changes
     *
     * @param eCallStatusListener listener
     */
    void unsubscribeACallStatus(IACallStatusListener eCallStatusListener);
}
