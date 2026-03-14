/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.amm;

/** IAmmSubscriptionControl is an interface to control subscription to AMM */
public interface IAmmSubscriptionControl {
    /**
     * Subscribe listener to AMM requests
     *
     * @return true if subscribe is successful
     */
    boolean subscribeAmmListener();

    /** Unsubscribe listener to AMM events */
    void unsubscribeAmmListener();
}
