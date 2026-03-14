/*
 * COPYRIGHT (C) 2021 MITSUBISHI ELECTRIC CORPORATION
 * ALL RIGHTS RESERVED
 */

package com.mitsubishielectric.ahu.appservice.epm.service.ens;

/** IEnsSubscriptionControl is an interface to control subscription to ENS */
public interface IEnsSubscriptionControl {
    /**
     * Subscribe listener to ENS events
     *
     * @return true if subscribe is successful
     */
    boolean subscribeEnsListener();

    /** Unsubscribe listener to ENS events */
    void unsubscribeEnsListener();
}
